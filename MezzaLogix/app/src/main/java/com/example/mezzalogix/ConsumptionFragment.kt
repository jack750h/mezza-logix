package com.example.mezzalogix

import android.content.Intent
import android.os.Bundle
import android.text.Html
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.example.mezzalogix.common.Utils
import com.example.mezzalogix.common.Utils.round
import com.example.mezzalogix.common.Utils.showError
import com.example.mezzalogix.databinding.FragmentConsumptionBinding
import com.example.mezzalogix.entity.ConsumptionEntity
import com.example.mezzalogix.entity.RecipeIngredientEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

class ConsumptionFragment : Fragment() {
    private var _binding: FragmentConsumptionBinding? = null
    private val binding get() = _binding!!
    private lateinit var batchNumber: String
    private var productionQuantity: Int = 0
    private var recipeID: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            batchNumber = it.getString(ARG_BATCH_NUMBER) ?: throw IllegalArgumentException("Batch number is required")
            productionQuantity = it.getInt(ARG_PRODUCTION_QUANTITY)
            recipeID = it.getInt(ARG_RECIPE_ID)
        }
    }

    data class PickListItem(
        val productID: Int,
        val productName: String,
        val palletNumber: String,
        val palletLocation: Int,
        val quantityToPick: Double,
        val unit: Int
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConsumptionBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.txtBatchNumber.text = "Batch: $batchNumber"
        binding.txtProductionQuantity.text = "Quantity to Product: $productionQuantity"
        binding.txtRecipeID.text = "Recipe ID: $recipeID"

        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                val recipeIngredients = recipeIngredientDao.getRecipeIngredients(recipeID)
                val baseQuantity = recipeDao.getRecipeBaseQuantity(recipeID)

                val scalingFactor = productionQuantity.toDouble() / baseQuantity.toDouble()

                val pickList = mutableListOf<PickListItem>()
                var hasError = false  // Track if there's an error
                var errorMsg = ""  // Track if there's an error

                if (recipeIngredients.isEmpty()) {
                    errorMsg = "Recipe has no ingredients assigned"
                    hasError = true
                }

                for (ingredient in recipeIngredients) {
                    val scaledQuantity = (ingredient.quantity * scalingFactor).round(2)

                    val pallets = palletDao.getPalletsForProduct(ingredient.productID)
                        .sortedBy { it.recordDateTime }

                    var remainingQuantity = scaledQuantity
                    for (pallet in pallets) {
                        if (remainingQuantity <= 0.99) break

                        val location = palletLocationDao.getLocationForPallet(pallet.palletNumber)

                        val quantityToPick = when {
                            ingredient.unitID in listOf(9, 10, 11) -> {
                                min(remainingQuantity, pallet.unitQuantity.toDouble())
                            }
                            ingredient.unitID in 1..8 -> {
                                val convertedPalletQuantity = convertWeight(pallet.netWeight, getUnitType(ingredient.unitID), pallet.unit)
                                min(remainingQuantity, convertedPalletQuantity)
                            }
                            else -> continue
                        }

                        pickList.add(PickListItem(
                            productID = ingredient.productID,
                            productName = ingredient.productName,
                            palletNumber = pallet.palletNumber,
                            palletLocation = location.locationID,
                            quantityToPick = quantityToPick,
                            unit = ingredient.unitID
                        ))

                        remainingQuantity -= quantityToPick.round(2)
                    }

                    // Check if there wasn't enough quantity
                    if (remainingQuantity > 0.99) {
                        errorMsg = "Insufficient product for the pick list"
                        hasError = true
                        break
                    }
                }

                if (hasError) {
                    batchTrackingDao.updateScanningStatus(batchNumber)

                    withContext(Dispatchers.Main) {
                        // Create and show a non-cancelable dialog
                        AlertDialog.Builder(requireContext())
                            .setTitle("Error")
                            .setMessage(errorMsg)
                            .setCancelable(false)  // Prevent the dialog from being canceled by the back button or outside touches
                            .setPositiveButton("OK") { dialog, _ ->
                                dialog.dismiss()

                                // Navigate back to the main activity or close the fragment
                                val intent = Intent(requireContext(), MainActivity::class.java)
                                startActivity(intent)
                                requireActivity().finish()  // Close the current activity/fragment
                            }
                            .show()
                    }
                } else {
                    for (item in pickList) {
                        val consumption = ConsumptionEntity(
                            consumptionID = 0,
                            batchNumber = batchNumber,
                            productID = item.productID,
                            productName = item.productName,
                            palletNumber = item.palletNumber,
                            unitQuantity = item.quantityToPick.round(2),
                            unit = item.unit,
                            dateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                            sent = false
                        )
                        consumptionDao.insertConsumption(consumption)
                    }

                    withContext(Dispatchers.Main) {
                        displayIngredients(pickList)
                    }
                }
            }
        }


//        binding.btnWaste.setOnClickListener {
//            val dialogView = layoutInflater.inflate(R.layout.dialog_waste_input, null)
//            val etWasteDescription = dialogView.findViewById<EditText>(R.id.etWasteDescription)
//            val etUnitQuantity = dialogView.findViewById<EditText>(R.id.etUnitQuantity)
//            val spinnerUnit = dialogView.findViewById<Spinner>(R.id.spinnerUnit)
//
//            val units = arrayOf("Grams(g)", "Kilograms(kg)", "Pounds(lb)", "Ounces(oz)", "Milliliters(ml)",
//                "Liters(l)", "Fluid Ounces(fl oz)", "Gallons(gal)", "Pieces", "Units", "Packs")
//            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, units)
//            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
//            spinnerUnit.adapter = adapter
//
//            AlertDialog.Builder(requireContext())
//                .setTitle("Mark Waste")
//                .setView(dialogView)
//                .setPositiveButton("Submit") { _, _ ->
//                    val wasteDescription = etWasteDescription.text.toString()
//                    val unitQuantity = etUnitQuantity.text.toString().toDoubleOrNull() ?: 0.0
//                    val unitPosition = spinnerUnit.selectedItemPosition + 1
//                    val selectedUnit = units[spinnerUnit.selectedItemPosition]
//
//                    // Show confirmation dialog
//                    AlertDialog.Builder(requireContext())
//                        .setTitle("Confirm Waste Marking")
//                        .setMessage("Are you sure you want to mark this waste?\n\n" +
//                                "Description: $wasteDescription\n" +
//                                "Quantity: $unitQuantity $selectedUnit")
//                        .setPositiveButton("Yes") { _, _ ->
//                            // Create and save ConsumptionEntity
//                            val consumption = ConsumptionEntity(
//                                consumptionID = 0,
//                                batchNumber = batchNumber,
//                                productID = 0,
//                                palletNumber = "",
//                                wasteDescription = wasteDescription,
//                                unitQuantity = unitQuantity,
//                                unit = unitPosition,
//                                dateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
//                            )
//
//                            // TODO: Save the consumption entity to your database
//
//                            // Optionally, show a success message
//                            Toast.makeText(requireContext(), "Waste marked successfully", Toast.LENGTH_SHORT).show()
//                        }
//                        .setNegativeButton("No", null)
//                        .show()
//                }
//                .setNegativeButton("Cancel", null)
//                .show()
//        }

        binding.btnSubmit.setOnClickListener {
            showConfirmationDialog()
        }

        return view
    }

    fun convertWeight(weight: Double, fromUnit: String, toUnit: String): Double {
        // Convert everything to grams first
        val grams = when (fromUnit) {
            "Grams(g)" -> weight
            "Kilograms(kg)" -> weight * 1000
            "Pounds(lb)" -> weight * 453.592
            "Ounces(oz)" -> weight * 28.3495
            "Milliliters(ml)" -> weight // Assuming 1g = 1ml for simplicity
            "Liters(l)" -> weight * 1000
            "Fluid Ounces(fl oz)" -> weight * 29.5735
            "Gallons(gal)" -> weight * 3785.41
            else -> throw IllegalArgumentException("Unknown unit: $fromUnit")
        }

        // Then convert kilograms to the target unit (kg or lbs)
        return when (toUnit.lowercase()) {
            "kg" -> (grams / 1000)
            "lb" -> (grams / 1000) * 2.20462
            else -> throw IllegalArgumentException("Unsupported target unit: $toUnit")
        }
    }

    private fun showConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirm Submission")
            .setMessage("Are you sure you want to submit?")
            .setPositiveButton("Yes") { dialog, _ ->
                dialog.dismiss()
                updateScanningStatusAndClose()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun updateScanningStatusAndClose() {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            batchTrackingDao.updateScanningStatus(batchNumber)

            launch(Dispatchers.Main) {
                // Close current activity and return to MainActivity
                val intent = Intent(requireContext(), MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                activity?.finish()
            }
        }
    }

    private fun displayIngredients(ingredients: List<PickListItem>) {
        val groupedIngredients = ingredients.groupBy { it.productID }
        val formattedList = StringBuilder()

        groupedIngredients.forEach { (productID, items) ->
            // Display product ID and name for the first item in each group in bold and larger
            formattedList.append("<b><font size='+1'>$productID - ${items.first().productName}</font></b><br>")

            items.forEach { ingredient ->
                formattedList.append("Pallet #${ingredient.palletNumber} - Location #${ingredient.palletLocation}<br>")
            }

            formattedList.append("<br>")
        }

        binding.txtIngredients.text = Html.fromHtml(formattedList.toString().trim(), Html.FROM_HTML_MODE_LEGACY)
    }

    private fun getUnitType(unitID: Int): String {
        return when (unitID) {
            1 -> "Grams(g)"
            2 -> "Kilograms(kg)"
            3 -> "Pounds(lb)"
            4 -> "Ounces(oz)"
            5 -> "Milliliters(ml)"
            6 -> "Liters(l)"
            7 -> "Fluid Ounces(fl oz)"
            8 -> "Gallons(gal)"
            9 -> "Pieces"
            10 -> "Units"
            11 -> "Packs"
            else -> "unknown"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_BATCH_NUMBER = "batch_number"
        private const val ARG_PRODUCTION_QUANTITY = "production_quantity"
        private const val ARG_RECIPE_ID = "recipe_id"

        fun newInstance(batchNumber: String, productionQuantity: Int, recipeID: Int): ConsumptionFragment {
            val fragment = ConsumptionFragment()
            val args = Bundle()
            args.putString(ARG_BATCH_NUMBER, batchNumber)
            args.putInt(ARG_PRODUCTION_QUANTITY, productionQuantity)
            args.putInt(ARG_RECIPE_ID, recipeID)
            fragment.arguments = args
            return fragment
        }
    }
}