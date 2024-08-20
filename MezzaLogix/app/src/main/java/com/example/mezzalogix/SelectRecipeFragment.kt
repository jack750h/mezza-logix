package com.example.mezzalogix

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.mezzalogix.databinding.FragmentSelectRecipeBinding
import androidx.lifecycle.lifecycleScope
import com.example.mezzalogix.entity.BatchTracking
import com.example.mezzalogix.entity.RecipeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SelectRecipeFragment : Fragment() {
    private var _binding: FragmentSelectRecipeBinding? = null
    private val binding get() = _binding!!
    private lateinit var batchNumber: String
    private lateinit var recipes: List<RecipeEntity>

    companion object {
        private const val ARG_BATCH_NUMBER = "batch_number"

        fun newInstance(batchNumber: String): SelectRecipeFragment {
            val fragment = SelectRecipeFragment()
            val args = Bundle()
            args.putString(ARG_BATCH_NUMBER, batchNumber)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            batchNumber = it.getString(ARG_BATCH_NUMBER) ?: throw IllegalArgumentException("Batch number is required")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSelectRecipeBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.txtBatchNumber.text = "Batch: $batchNumber"

        viewLifecycleOwner.lifecycleScope.launch {
            recipes = withContext(Dispatchers.IO) {
                recipeDao.getRecipes()
            }

            if (recipes.isEmpty()) {
                withContext(Dispatchers.Main) {
                    // Create and show a non-cancelable dialog
                    AlertDialog.Builder(requireContext())
                        .setTitle("No Recipes Found")
                        .setMessage("There are no recipes on the device.")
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
            }

            withContext(Dispatchers.Main) {
                val recipeNames = recipes.map { it.productName }.toTypedArray()

                val recipesAdapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    recipeNames
                )
                recipesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spnRecipes.adapter = recipesAdapter

                binding.spnRecipes.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        val selectedRecipe = recipes[position]
                        val selectedProductID = selectedRecipe.productID
                        binding.txtBaseQuantity.text = "Which typically makes: ${selectedRecipe.baseQuantity}"
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        // Handle the case where no item is selected, if necessary
                    }
                }
            }
        }

        binding.btnSubmit.setOnClickListener {
            val selectedPosition = binding.spnRecipes.selectedItemPosition
            if (selectedPosition == AdapterView.INVALID_POSITION) {
                showError("Please select a recipe")
                return@setOnClickListener
            }

            val selectedRecipe = recipes[selectedPosition]
            val selectedProductID = selectedRecipe.productID
            val selectedRecipeID = selectedRecipe.recipeID

            val quantityText = binding.txtProductionQuantity.text.toString()
            val quantity = quantityText.toIntOrNull()
            if (quantity == null || quantity <= 0) {
                showError("Please enter a valid production quantity (greater than 0)")
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    val currentDateTime = getCurrentDateTime()
                    val batchTracking = BatchTracking(
                        batchNumber = batchNumber,
                        productID = selectedProductID,
                        productionQty = quantity,
                        recipeID = selectedRecipeID,
                        finishedScanning = false,
                        finishedPackaging = false,
                        startDateTime = currentDateTime,
                        endDateTime = "",
                        sent = false
                    )

                    val result = batchTrackingDao.insertBatch(batchTracking)
                    if (result == -1L) {
                        withContext(Dispatchers.Main) {
                            showError("Failed to create batch. Batch number may already exist.")
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            val consumptionFragment = ConsumptionFragment.newInstance(batchNumber, quantity, selectedRecipeID)
                            parentFragmentManager.beginTransaction()
                                .replace(R.id.flFragment, consumptionFragment)
                                .addToBackStack(null)
                                .commit()
                        }
                    }
                }
            }
        }

        return view
    }

    // Helper functions (unchanged)
    private fun getCurrentDateTime(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun showSuccess(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        // You might want to navigate to the next screen here
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}