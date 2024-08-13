package com.example.mezzalogix

import android.content.Intent
import android.os.Bundle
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
import com.example.mezzalogix.common.Utils.round
import com.example.mezzalogix.databinding.FragmentConsumptionBinding
import com.example.mezzalogix.entity.ConsumptionEntity
import com.example.mezzalogix.entity.RecipeIngredientEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConsumptionBinding.inflate(inflater, container, false)
        val view = binding.root

        //the following three are for testing to ensure they come through okay
        binding.txtBatchNumber.text = "Batch: $batchNumber"
        binding.txtProductionQuantity.text = "Quantity to Product: $productionQuantity"
        binding.txtRecipeID.text = "Recipe ID: $recipeID"

        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                val recipeIngredients = recipeIngredientDao.getRecipeIngredients(recipeID)
                val baseQuantity = recipeDao.getRecipeBaseQuantity(recipeID)

                val scalingFactor = productionQuantity.toDouble() / baseQuantity.toDouble()

                //generate pick list
                //somehow find pallet numbers of matching product id for each line to generate a "pick list"
                //First In First Out rules must apply
                //tell them -PalletNumber and -PalletLocation for what pallet to pick from and where it is

                //then save the items as ConsumptionEntities
                //save the scaled ingredients as a ConsumptionEntity into the database for this batchNumber, then get them and display them
                //this is to save all the consumption required for one batch
                val scaledIngredients = recipeIngredients.map { ingredient ->
                    val scaledQuantity = (ingredient.quantity * scalingFactor).round(2)
                    ingredient.copy(quantity = scaledQuantity)
                }

                withContext(Dispatchers.Main) {
                    displayIngredients(scaledIngredients)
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

    private fun displayIngredients(ingredients: List<RecipeIngredientEntity>) {
        val ingredientsList = ingredients.map { ingredient ->
            val unitType = getUnitType(ingredient.unitID)
            "${ingredient.quantity} $unitType of Product: ${ingredient.productName}"
        }

        binding.txtIngredients.text = ingredientsList.joinToString("\n")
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