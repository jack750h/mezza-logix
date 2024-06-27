import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.mezzalogix.R
import com.example.mezzalogix.databinding.FragmentInventoryBinding

class InventoryFragment : Fragment() {
    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.btnAddInventory.setOnClickListener {
            replaceFragment(AddInventoryFragment())
        }

        binding.btnMoveInventory.setOnClickListener {
            replaceFragment(MoveInventoryFragment())
        }

        binding.btnRemoveInventory.setOnClickListener {
            replaceFragment(RemoveInventoryFragment())
        }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun replaceFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction().apply {
            replace(R.id.flFragment, fragment)
            addToBackStack(null) // Add to back stack to allow back navigation
            commit()
        }
    }
}
