package com.example.mezzalogix

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.example.mezzalogix.common.Utils.round
import com.example.mezzalogix.databinding.FragmentConsumptionBinding
import com.example.mezzalogix.entity.RecipeIngredientEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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

                val scaledIngredients = recipeIngredients.map { ingredient ->
                    val scaledQuantity = (ingredient.quantity * scalingFactor).round(2)
                    ingredient.copy(quantity = scaledQuantity)
                }

                withContext(Dispatchers.Main) {
                    displayIngredients(scaledIngredients)
                }
            }
        }

        return view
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