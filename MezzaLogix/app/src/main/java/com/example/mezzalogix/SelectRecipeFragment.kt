package com.example.mezzalogix

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import com.example.mezzalogix.databinding.FragmentSelectRecipeBinding
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SelectRecipeFragment : Fragment() {
    private var _binding: FragmentSelectRecipeBinding? = null
    private val binding get() = _binding!!
    private lateinit var batchNumber: String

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
            val recipes = withContext(Dispatchers.IO) {
                recipeDao.getRecipes()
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
                        // Handle the selected recipeID as needed
                        val selectedRecipe = recipes[position]
                        val selectedRecipeID = selectedRecipe.recipeID
                        binding.txtBaseQuantity.text = "Which typically makes: ${selectedRecipe.baseQuantity}"
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        // Handle the case where no item is selected, if necessary
                    }
                }
            }
        }

        binding.btnSubmit.setOnClickListener {
            //get the batch number (already have it)
            //get the selected recipeID, otherwise error that they need to select a recipe
            //get the quantity to produce from txtProductionQuantity, validate it's a valid number, error if empty or 0 or negative
        }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}