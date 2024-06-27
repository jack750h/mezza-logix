import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.mezzalogix.common.Utils.showError
import com.example.mezzalogix.common.Utils.showSuccess
import com.example.mezzalogix.databinding.FragmentAddInventoryBinding
import com.example.mezzalogix.palletLocationDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class AddInventoryFragment : Fragment() {
    private var _binding: FragmentAddInventoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddInventoryBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.txtPalletNumber.requestFocus()

        binding.btnBack.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        binding.btnSubmit.setOnClickListener {
            val palletNumber = binding.txtPalletNumber.text.toString()
            if (palletNumber.isBlank()) {
                binding.root.showError(requireContext(), "Pallet Number is required!")
                return@setOnClickListener
            }

            val locationIDString = binding.txtLocationID.text.toString()
            if (locationIDString.isBlank()) {
                binding.root.showError(requireContext(), "Location is required!")
                return@setOnClickListener
            }

            try {
                val locationID = locationIDString.toInt()
                if (locationID <= 0) {
                    binding.root.showError(requireContext(), "Location must be a positive integer!")
                    return@setOnClickListener
                }

                CoroutineScope(Dispatchers.Main).launch {
                    // Check if pallet already exists
                    val palletCount = palletLocationDao.doesPalletExist(palletNumber)
                    if (palletCount > 0) {
                        binding.root.showError(requireContext(), "Pallet #$palletNumber already exists!")
                        binding.txtPalletNumber.text.clear()
                        binding.txtLocationID.text.clear()
                        binding.txtPalletNumber.requestFocus()
                        return@launch
                    }

                    val currentDateTime = LocalDateTime.now()
                    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

                    palletLocationDao.insertPalletLocation(palletNumber, locationID, currentDateTime.format(formatter))

                    binding.root.showSuccess(requireContext(), "Pallet #$palletNumber successfully saved in Location #$locationID")

                    binding.txtPalletNumber.text.clear()
                    binding.txtLocationID.text.clear()
                    binding.txtPalletNumber.requestFocus()
                }
            } catch (e: NumberFormatException) {
                binding.root.showError(requireContext(), "Invalid Location!")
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
