package com.example.mezzalogix

import android.os.Bundle
import android.text.Html
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.text.HtmlCompat
import androidx.lifecycle.lifecycleScope
import com.example.mezzalogix.ConsumptionFragment.PickListItem
import com.example.mezzalogix.common.Utils
import com.example.mezzalogix.common.Utils.showError
import com.example.mezzalogix.database.AppDatabase
import com.example.mezzalogix.databinding.FragmentShipmentScanBinding
import com.example.mezzalogix.entity.OrderItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class ShipmentScanFragment : Fragment() {
    private var _binding: FragmentShipmentScanBinding? = null
    private val binding get() = _binding!!

    private var orderID: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShipmentScanBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.txtPalletNumber.requestFocus()

        binding.btnBack.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        orderID = arguments?.getInt("orderID", -1) ?: -1

        if (orderID == -1) {
            binding.root.showError(requireContext(), "Order ID is required!")
            requireActivity().supportFragmentManager.popBackStack()
        } else {
            refreshOrderItems()
        }

        binding.btnSubmit.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                orderDao.markOrderComplete(orderID)

                if (Utils.isConnectedToInternet()) {
                    val appDatabase = AppDatabase.getDatabase(requireContext())
                    withContext(Dispatchers.Main) {
                        Utils.syncOrders(requireContext(), appDatabase)
                    }
                }
            }
        }

        binding.btnAddPallet.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                val palletNumber = binding.txtPalletNumber.text.toString().trim()
                if (palletNumber.isNotEmpty()) {
                    val palletNumberCount = withContext(Dispatchers.IO) {
                        orderItemDao.doesPalletExist(palletNumber)
                    }
                    if (palletNumberCount == 0) {
                        val currentDateTime = LocalDateTime.now()
                        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                        val formattedDateTime = currentDateTime.format(formatter)

                        val newOrderItem = OrderItemEntity(
                            orderItemID = 0,
                            orderID = orderID,
                            palletNumber = palletNumber,
                            recDateTime = formattedDateTime,
                            sent = false
                        )

                        withContext(Dispatchers.IO) {
                            orderItemDao.insertOrderItem(newOrderItem)
                        }

                        refreshOrderItems()
                        binding.txtPalletNumber.text.clear()
                        binding.txtPalletNumber.requestFocus()

                    } else {
                        binding.root.showError(
                            requireContext(),
                            "Pallet Number has already been scanned!"
                        )
                        return@launch
                    }
                } else {
                    binding.root.showError(requireContext(), "Pallet Number is required!")
                    return@launch
                }
            }
        }

        return view
    }

    private fun refreshOrderItems() {
        viewLifecycleOwner.lifecycleScope.launch {
            val orderItems = withContext(Dispatchers.IO) {
                orderItemDao.getOrderItems(orderID)
            }
            displayOrderItems(orderItems)
        }
    }

    private fun displayOrderItems(orderItems: List<OrderItemEntity>) {
        val formattedList = StringBuilder()

        orderItems.forEach {
            formattedList.append(it.palletNumber)
            formattedList.append("<br>")
        }

        binding.txtOrderItems.text = HtmlCompat.fromHtml(formattedList.toString().trim(), HtmlCompat.FROM_HTML_MODE_LEGACY)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}