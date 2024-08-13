package com.example.mezzalogix

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mezzalogix.databinding.FragmentProductionBinding
import com.example.mezzalogix.entity.BatchTracking
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductionFragment : Fragment() {
    private var _binding: FragmentProductionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductionBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.btnStartBatch.setOnClickListener {
            val intent = Intent(activity, BatchProduction::class.java)
            startActivity(intent)
        }

        binding.btnContinueBatch.setOnClickListener {
            showUnfinishedBatchesDialog()
        }

        return view
    }

    private fun showUnfinishedBatchesDialog() {
        viewLifecycleOwner.lifecycleScope.launch {
            val unfinishedBatches = withContext(Dispatchers.IO) {
                batchTrackingDao.getUnfinished()
            }

            if (unfinishedBatches.isEmpty()) {
                AlertDialog.Builder(requireContext())
                    .setTitle("No Unfinished Batches")
                    .setMessage("There are no unfinished batches to continue.")
                    .setPositiveButton("OK", null)
                    .show()
            } else {
                val batchItems = unfinishedBatches.map { "${it.batchNumber} - ${it.startDateTime}" }.toTypedArray()

                AlertDialog.Builder(requireContext())
                    .setTitle("Select Batch to Continue")
                    .setItems(batchItems) { _, which ->
                        val selectedBatch = unfinishedBatches[which]
                        navigateToConsumptionFragment(selectedBatch)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }

    private fun navigateToConsumptionFragment(batch: BatchTracking) {
        val fragment = ConsumptionFragment.newInstance(
            batch.batchNumber,
            batch.productionQty,
            batch.recipeID
        )

        parentFragmentManager.beginTransaction()
            .replace(R.id.flFragment, fragment)
            .addToBackStack(null)
            .commit()
    }
}