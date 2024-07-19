import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import com.example.mezzalogix.R
import com.example.mezzalogix.common.Utils.showError
import com.example.mezzalogix.common.Utils.showSuccess
import com.example.mezzalogix.databinding.FragmentRemoveInventoryBinding
import com.example.mezzalogix.entity.PalletLocationEntity
import com.example.mezzalogix.palletLocationDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class RemoveInventoryFragment : Fragment() {
    private var _binding: FragmentRemoveInventoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRemoveInventoryBinding.inflate(inflater, container, false)
        val view = binding.root

        val reasonsAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.delete_reasons,
            android.R.layout.simple_spinner_item
        )
        reasonsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnDeleteReason.adapter = reasonsAdapter

        binding.btnBack.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        binding.btnSubmit.setOnClickListener {
            val palletNumber = binding.txtPalletNumber.text.toString()
            if (palletNumber.isBlank()) {
                binding.root.showError(requireContext(), "Pallet Number is required!")
                return@setOnClickListener
            }

            val deleteReason = binding.spnDeleteReason.selectedItem.toString()
            if (deleteReason.isBlank()) {
                binding.root.showError(requireContext(), "Reason is required!")
                return@setOnClickListener
            }

            try {
                CoroutineScope(Dispatchers.Main).launch {
                    val currentDateTime = LocalDateTime.now()
                    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    val formattedDateTime = currentDateTime.format(formatter)

                    val palletExists = palletLocationDao.palletExists(palletNumber)
                    if (palletExists > 0) {
                        palletLocationDao.updatePalletLocationForRemoval(palletNumber, deleteReason, formattedDateTime)
                        binding.root.showSuccess(requireContext(), "Pallet #$palletNumber successfully removed from inventory.")
                    } else {
                        palletLocationDao.insertDeletedPalletLocation(palletNumber, 0, formattedDateTime, deleteReason)
                        binding.root.showSuccess(requireContext(), "Pallet #$palletNumber added and marked as removed.")
                    }

                    binding.txtPalletNumber.text.clear()
                    binding.spnDeleteReason.setSelection(0)
                    binding.txtPalletNumber.requestFocus()
                }
            } catch (e: Exception) {
                binding.root.showError(requireContext(), "Error: ${e.message}")
                return@setOnClickListener
            }
        }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
