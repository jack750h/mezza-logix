package com.example.mezzalogix

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.mezzalogix.databinding.ActivityBatchProductionBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class BatchProduction : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityBatchProductionBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        // Generate batch number
        val batchNumber = generateBatchNumber()

        val selectRecipeFragment = SelectRecipeFragment.newInstance(batchNumber)

        setCurrentFragment(selectRecipeFragment)

        binding.btnBack.setOnClickListener {
            showExitConfirmationDialog()
        }
    }

    private fun generateBatchNumber(): String {
        val currentDate = LocalDate.now()
        val julianDay = currentDate.format(DateTimeFormatter.ofPattern("DDD"))
        val timeMillis = System.currentTimeMillis()
        val uniquePart = timeMillis % 1000000 // Last 6 digits of current time in milliseconds

        return "${julianDay}${uniquePart.toString().padStart(6, '0')}"
    }

    private fun setCurrentFragment(fragment: Fragment) =
        supportFragmentManager.beginTransaction().apply {
            replace(R.id.flFragment, fragment)
            commit()
        }

    private fun showExitConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Exit Production")
            .setMessage("Are you sure you want to exit production?")
            .setPositiveButton("Yes") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }
}