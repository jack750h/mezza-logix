package com.example.mezzalogix

import HomeFragment
import InventoryFragment
import ShippingFragment
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.mezzalogix.common.SyncWorker
import com.example.mezzalogix.dao.BatchTrackingDAO
import com.example.mezzalogix.dao.ClientDAO
import com.example.mezzalogix.dao.ConsumptionDAO
import com.example.mezzalogix.dao.OrderDAO
import com.example.mezzalogix.dao.OrderItemDAO
import com.example.mezzalogix.dao.PalletDAO
import com.example.mezzalogix.dao.PalletLocationDAO
import com.example.mezzalogix.dao.RecipeDAO
import com.example.mezzalogix.dao.RecipeIngredientDAO
import com.example.mezzalogix.database.AppDatabase
import com.example.mezzalogix.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

lateinit var palletLocationDao: PalletLocationDAO
lateinit var palletDao: PalletDAO
lateinit var recipeDao: RecipeDAO
lateinit var recipeIngredientDao: RecipeIngredientDAO
lateinit var batchTrackingDao: BatchTrackingDAO
lateinit var consumptionDao: ConsumptionDAO
lateinit var clientDao: ClientDAO
lateinit var orderDao: OrderDAO
lateinit var orderItemDao: OrderItemDAO

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build())
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "SyncData",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )

        lifecycleScope.launch {
            initDatabase()
            setupNavigation()
        }
    }

    private suspend fun initDatabase() {
        withContext(Dispatchers.IO) {
            val appDatabase = Room.databaseBuilder(
                applicationContext,
                AppDatabase::class.java,
                "app_database"
            ).fallbackToDestructiveMigration().build()

            palletLocationDao = appDatabase.palletLocationDao()
            palletDao = appDatabase.palletDao()
            recipeDao = appDatabase.recipeDao()
            recipeIngredientDao = appDatabase.recipeIngredientDao()
            batchTrackingDao = appDatabase.batchTrackingDao()
            consumptionDao = appDatabase.consumptionDao()
            clientDao = appDatabase.clientDao()
            orderDao = appDatabase.orderDao()
            orderItemDao = appDatabase.orderItemDao()
        }
    }

    private fun setupNavigation() {
        val homeFragment = HomeFragment()
        val inventoryFragment = InventoryFragment()
        val productionFragment = ProductionFragment()
        val shippingFragment = ShippingFragment()

        setCurrentFragment(homeFragment)
        binding.navBottomView.selectedItemId = R.id.home // Set the selected item

        binding.navBottomView.setOnNavigationItemSelectedListener {
            when (it.itemId) {
                R.id.home -> setCurrentFragment(homeFragment)
                R.id.inventory -> setCurrentFragment(inventoryFragment)
                R.id.production -> setCurrentFragment(productionFragment)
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