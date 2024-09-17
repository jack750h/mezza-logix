import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mezzalogix.R
import com.example.mezzalogix.ShipmentFragment
import com.example.mezzalogix.ShipmentScanFragment
import com.example.mezzalogix.clientDao
import com.example.mezzalogix.databinding.FragmentShippingBinding
import com.example.mezzalogix.orderDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShippingFragment : Fragment() {
    private var _binding: FragmentShippingBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShippingBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.btnStartShipment.setOnClickListener {
            replaceFragment(ShipmentFragment())
        }

        binding.btnContinueShipment.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                showIncompleteOrdersDialog()
            }
        }

        return view
    }

    private suspend fun showIncompleteOrdersDialog() {
        val incompleteOrders = withContext(Dispatchers.IO) {
            orderDao.getIncompleteOrders()
        }

        if (incompleteOrders.isEmpty()) {
            withContext(Dispatchers.Main) {
                AlertDialog.Builder(requireContext())
                    .setTitle("No Incomplete Orders")
                    .setMessage("There are no incomplete orders to continue.")
                    .setPositiveButton("OK", null)
                    .show()
            }
            return
        }

        val orderItems = withContext(Dispatchers.IO) {
            incompleteOrders.map { order ->
                "${order.orderID} - ${clientDao.getClientName(order.clientID)}"
            }
        }

        withContext(Dispatchers.Main) {
            val orderSpinner = Spinner(requireContext())
            val orderAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                orderItems
            )
            orderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            orderSpinner.adapter = orderAdapter

            AlertDialog.Builder(requireContext())
                .setTitle("Select Incomplete Order")
                .setView(orderSpinner)
                .setPositiveButton("Continue") { _, _ ->
                    val selectedOrder = incompleteOrders[orderSpinner.selectedItemPosition]
                    continueOrder(selectedOrder.orderID)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun continueOrder(orderID: Int) {
        val shipmentScanFragment = ShipmentScanFragment().apply {
            arguments = Bundle().apply {
                putInt("orderID", orderID)
            }
        }
        replaceFragment(shipmentScanFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun replaceFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction().apply {
            replace(R.id.flFragment, fragment)
            addToBackStack(null)
            commit()
        }
    }
}