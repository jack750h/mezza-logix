package com.example.mezzalogix

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import com.example.mezzalogix.databinding.FragmentShipmentBinding
import com.example.mezzalogix.entity.OrderEntity
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import androidx.lifecycle.lifecycleScope
import com.example.mezzalogix.common.Utils
import com.example.mezzalogix.common.Utils.showError
import com.example.mezzalogix.entity.ClientEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShipmentFragment : Fragment() {
    private var _binding: FragmentShipmentBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShipmentBinding.inflate(inflater, container, false)
        val view = binding.root

        // Initialize DAOs (you'll need to inject these or get them from your database)
        // clientDao = YourDatabase.getInstance(requireContext()).clientDao()
        // orderDao = YourDatabase.getInstance(requireContext()).orderDao()

        binding.btnBack.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val clients = withContext(Dispatchers.IO) {
                clientDao.getClients()
            }

            if (clients.isEmpty()) {
                showNoClientsDialog()
            } else {
                setupClientSpinner(clients)

                val orderID = withContext(Dispatchers.IO) {
                    generateUniqueOrderID()
                }
                binding.txtOrderID.text = "Order: $orderID"

                binding.btnSubmit.setOnClickListener {
                    handleSubmitButtonClick(clients, orderID)
                }
            }
        }

        return view
    }

    private fun showNoClientsDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("No Clients Found")
            .setMessage("There are no clients on the device.")
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ ->
                requireActivity().supportFragmentManager.popBackStack()
            }
            .show()
    }

    private fun setupClientSpinner(clients: List<ClientEntity>) {
        val clientAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            clients.map { it.clientName }
        )
        clientAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnClients.adapter = clientAdapter
    }

    private fun handleSubmitButtonClick(clients: List<ClientEntity>, orderID: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            val selectedClientPosition = binding.spnClients.selectedItemPosition
            val selectedClient = clients[selectedClientPosition]
            val trailerNumber = binding.txtTrailerNumber.text.toString()

            if (trailerNumber.isNotEmpty()) {
                val currentDateTime = LocalDateTime.now()
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                val formattedDateTime = currentDateTime.format(formatter)

                val newOrder = OrderEntity(
                    orderID = orderID,
                    clientID = selectedClient.clientID,
                    trailerNumber = trailerNumber,
                    recDateTime = formattedDateTime,
                    complete = false,
                    sent = false
                )

                withContext(Dispatchers.IO) {
                    orderDao.insertOrder(newOrder)
                }

                // Navigate to ShipmentScanFragment
                val shipmentScanFragment = ShipmentScanFragment().apply {
                    arguments = Bundle().apply {
                        putInt("orderID", orderID)
                    }
                }
                replaceFragment(shipmentScanFragment)
            } else {
                binding.root.showError(requireContext(), "Trailer Number is required!")
            }
        }
    }

    private suspend fun generateUniqueOrderID(): Int {
        var orderID: Int
        do {
            orderID = (1..Int.MAX_VALUE).random()
        } while (orderDao.doesOrderIDExist(orderID) > 0)
        return orderID
    }

    private fun replaceFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction().apply {
            replace(com.example.mezzalogix.R.id.flFragment, fragment)
            addToBackStack(null)
            commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}