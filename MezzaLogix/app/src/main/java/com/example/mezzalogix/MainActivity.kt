package com.example.mezzalogix

import HomeFragment
import InventoryFragment
import ShippingFragment
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.mezzalogix.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        val inventoryFragment = InventoryFragment()
        val homeFragment = HomeFragment()
        val shippingFragment = ShippingFragment()

        setCurrentFragment(homeFragment)
        binding.navBottomView.selectedItemId = R.id.home // Set the selected item

        binding.navBottomView.setOnNavigationItemSelectedListener {
            when (it.itemId) {
                R.id.home -> setCurrentFragment(homeFragment)
                R.id.inventory -> setCurrentFragment(inventoryFragment)
                R.id.shipping -> setCurrentFragment(shippingFragment)
            }
            true
        }
    }

    private fun setCurrentFragment(fragment: Fragment) =
        supportFragmentManager.beginTransaction().apply {
            replace(R.id.flFragment, fragment)
            commit()
        }
}