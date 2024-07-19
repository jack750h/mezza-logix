package com.example.mezzalogix

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.mezzalogix.databinding.FragmentProductionBinding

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

        return view
    }
}