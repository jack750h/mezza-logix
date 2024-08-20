package com.example.mezzalogix.common

import android.content.Context
import android.graphics.Color
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.mezzalogix.R
import com.example.mezzalogix.api.ApiService
import com.example.mezzalogix.database.AppDatabase
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.math.round

object Utils {
    suspend fun syncData(context: Context, appDatabase: AppDatabase) {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://mezzainsight.azurewebsites.net/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        withContext(Dispatchers.IO) {
            try {
                // Recipes
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Downloading recipes...", Toast.LENGTH_SHORT).show()
                }
                appDatabase.recipeDao().deleteAll()
                val recipeResponse = apiService.getRecipes()
                if (recipeResponse.isSuccessful) {
                    val recipeList = recipeResponse.body()
                    recipeList?.forEach { recipe ->
                        if (appDatabase.recipeDao().recipeExists(recipe.recipeID)) {
                            appDatabase.recipeDao().updateRecipe(recipe)
                        } else {
                            appDatabase.recipeDao().insertRecipe(recipe)
                        }
                    }
                }

                // Recipe Ingredients
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Downloading recipe ingredients...", Toast.LENGTH_SHORT).show()
                }
                val recipeIngredientResponse = apiService.getRecipeIngredients()
                if (recipeIngredientResponse.isSuccessful) {
                    val recipeIngredientList = recipeIngredientResponse.body()
                    recipeIngredientList?.let { downloadedIngredients ->
                        val localIngredients = appDatabase.recipeIngredientDao().getAllRecipeIngredients()

                        val downloadedIngredientIds = downloadedIngredients.map { it.recipeIngredientID }.toSet()
                        val ingredientsToRemove = localIngredients.filter { it.recipeIngredientID !in downloadedIngredientIds }

                        ingredientsToRemove.forEach { ingredient ->
                            appDatabase.recipeIngredientDao().deleteRecipeIngredient(ingredient.recipeIngredientID)
                        }

                        downloadedIngredients.forEach { recipeIngredient ->
                            if (appDatabase.recipeIngredientDao().recipeIngredientExists(recipeIngredient.recipeID, recipeIngredient.recipeIngredientID)) {
                                appDatabase.recipeIngredientDao().updateRecipeIngredient(recipeIngredient)
                            } else {
                                appDatabase.recipeIngredientDao().insertRecipeIngredient(recipeIngredient)
                            }
                        }
                    }
                }

                // Pallets
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Downloading pallets...", Toast.LENGTH_SHORT).show()
                }
                val palletResponse = apiService.getPallets()
                if (palletResponse.isSuccessful) {
                    val palletList = palletResponse.body()
                    palletList?.forEach { pallet ->
                        if (appDatabase.palletDao().palletExists(pallet.palletNumber)) {
                            appDatabase.palletDao().updatePallet(pallet)
                        } else {
                            appDatabase.palletDao().insertPallet(pallet)
                        }
                    }
                }

                // Pallet Locations
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Uploading pallet locations...", Toast.LENGTH_SHORT).show()
                }
                val palletLocations = appDatabase.palletLocationDao().getAllForExport()
                palletLocations.forEach { palletLocation ->
                    try {
                        Log.d("SyncData", "Uploading pallet location: $palletLocation")
                        val response = apiService.insertPalletLocation(palletLocation)
                        if (response.isSuccessful) {
                            Log.d("SyncData", "Successfully uploaded pallet location")
                            withContext(Dispatchers.IO) {
                                appDatabase.palletLocationDao().updateSentStatus(palletLocation.palletLocationID)
                            }
                        } else {
                            val errorBody = response.errorBody()?.string()
                            Log.e("SyncData", "Error uploading pallet location: ${response.code()}, Error body: $errorBody")
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Error uploading pallet location: ${response.code()}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("SyncData", "Exception while uploading pallet location", e)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Error uploading pallet location: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                // Pallet Locations
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Downloading pallet locations...", Toast.LENGTH_SHORT).show()
                }
                val palletLocationResponse = apiService.getPalletLocations()
                if (palletLocationResponse.isSuccessful) {
                    val palletLocationList = palletLocationResponse.body()
                    palletLocationList?.forEach { palletLocation ->
                        appDatabase.palletLocationDao().insertAPIPalletLocation(palletLocation.palletNumber, palletLocation.locationID, palletLocation.scanDateTime)
                    }
                }

                // Batch Tracking
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Uploading batch tracking...", Toast.LENGTH_SHORT).show()
                }
                val batchTracking = appDatabase.batchTrackingDao().getAllForExport()
                batchTracking.forEach { batch ->
                    try {
                        Log.d("SyncData", "Uploading batch tracking: $batch")
                        val response = apiService.insertBatchTracking(batch)
                        if (response.isSuccessful) {
                            Log.d("SyncData", "Successfully uploaded batch tracking")
                            withContext(Dispatchers.IO) {
                                appDatabase.batchTrackingDao().updateSentStatus(batch.batchNumber)
                            }
                        } else {
                            val errorBody = response.errorBody()?.string()
                            Log.e("SyncData", "Error uploading batch tracking: ${response.code()}, Error body: $errorBody")
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Error uploading batch tracking: ${response.code()}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("SyncData", "Exception while uploading batch tracking", e)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Error uploading batch tracking: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                // Pallet Locations
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Uploading consumption...", Toast.LENGTH_SHORT).show()
                }
                val consumption = appDatabase.consumptionDao().getAllForExport()
                consumption.forEach { consumption ->
                    try {
                        Log.d("SyncData", "Uploading consumption: $consumption")
                        val response = apiService.insertConsumption(consumption)
                        if (response.isSuccessful) {
                            Log.d("SyncData", "Successfully consumption")
                            withContext(Dispatchers.IO) {
                                appDatabase.consumptionDao().updateSentStatus(consumption.consumptionID)
                            }
                        } else {
                            val errorBody = response.errorBody()?.string()
                            Log.e("SyncData", "Error uploading consumption: ${response.code()}, Error body: $errorBody")
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Error uploading consumption: ${response.code()}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("SyncData", "Exception while uploading consumption", e)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Error uploading consumption: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Sync completed", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Sync failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun Double.round(decimals: Int): Double {
        var multiplier = 1.0
        repeat(decimals) { multiplier *= 10 }
        return round(this * multiplier) / multiplier
    }

    fun View.showError(context: Context, message: String) {
        val snackbar = Snackbar.make(this, message, Snackbar.LENGTH_LONG)
        val red = ContextCompat.getColor(context, R.color.red)
        snackbar.view.setBackgroundColor(red)
        val textView = snackbar.view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
        textView.setTextColor(Color.WHITE)
        snackbar.show()
    }

    fun View.showSuccess(context: Context, message: String) {
        val snackbar = Snackbar.make(this, message, Snackbar.LENGTH_LONG)
        val green = ContextCompat.getColor(context, R.color.green)
        snackbar.view.setBackgroundColor(green)
        val textView = snackbar.view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
        textView.setTextColor(Color.WHITE)
        snackbar.show()
    }
}