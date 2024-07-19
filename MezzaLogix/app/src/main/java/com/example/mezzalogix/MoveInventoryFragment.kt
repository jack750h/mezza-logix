import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.mezzalogix.common.Utils.showError
import com.example.mezzalogix.common.Utils.showSuccess
import com.example.mezzalogix.databinding.FragmentMoveInventoryBinding
import com.example.mezzalogix.palletLocationDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MoveInventoryFragment : Fragment() {
    private var _binding: FragmentMoveInventoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoveInventoryBinding.inflate(inflater, container, false)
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
                binding.root.showError(requireContext(), "New Location is required!")
                return@setOnClickListener
            }

            try {
                val locationID = locationIDString.toInt()
                if (locationID <= 0) {
                    binding.root.showError(requireContext(), "New Location must be a positive integer!")
                    return@setOnClickListener
                }

                CoroutineScope(Dispatchers.Main).launch {
                    val currentDateTime = LocalDateTime.now()
                    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    val formattedDateTime = currentDateTime.format(formatter)

                    val palletExists = palletLocationDao.palletExists(palletNumber)
                    if (palletExists > 0) {
                        palletLocationDao.updatePalletLocationForMove(palletNumber, locationID, formattedDateTime)
                        binding.root.showSuccess(requireContext(), "Pallet #$palletNumber successfully moved to Location #$locationID")
                    } else {
                        palletLocationDao.insertPalletLocation(palletNumber, locationID, formattedDateTime)
                        binding.root.showSuccess(requireContext(), "Pallet #$palletNumber added and moved to Location #$locationID")
                    }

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
