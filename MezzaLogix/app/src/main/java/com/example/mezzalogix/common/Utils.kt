package com.example.mezzalogix.common

import android.content.Context
import android.graphics.Color
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.example.mezzalogix.R
import com.example.mezzalogix.api.ApiService
import com.example.mezzalogix.batchTrackingDao
import com.example.mezzalogix.consumptionDao
import com.example.mezzalogix.database.AppDatabase
import com.example.mezzalogix.entity.UploadInitRequest
import com.example.mezzalogix.orderDao
import com.example.mezzalogix.orderItemDao
import com.example.mezzalogix.palletLocationDao
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.FileWriter
import java.net.InetAddress
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlin.math.round

object Utils {
    enum class UserChoice {
        CONTINUE, ABORT
    }

    private const val LOG_DIRECTORY_NAME = "app_logs"
    private const val LOG_FILE_NAME_FORMAT = "yyyyMMdd'.txt'"
    private const val MAX_LOG_FILE_AGE_MONTHS = 2

    fun writeLogToFile(context: Context, logData: String) {
        try {
            val logDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), LOG_DIRECTORY_NAME)
            if (!logDir.exists()) {
                logDir.mkdirs()
            }

            val logFileName = SimpleDateFormat(LOG_FILE_NAME_FORMAT, Locale.getDefault()).format(Date())
            val file = File(logDir, logFileName)

            FileWriter(file, true).use { writer ->
                writer.append(logData)
                writer.append("\n")
            }

            deleteOldLogFiles(logDir)

            Log.d("CommonUtils", "Log data written to internal storage: ${file.absolutePath}")
        } catch (e: Exception) {
            Log.e("CommonUtils", "Error writing log file", e)
        }
    }

    private fun deleteOldLogFiles(logDir: File) {
        val twoMonthsAgo = Calendar.getInstance().apply {
            add(Calendar.MONTH, -MAX_LOG_FILE_AGE_MONTHS)
        }.timeInMillis

        logDir.listFiles()?.forEach { file ->
            if (file.lastModified() < twoMonthsAgo) {
                if (file.delete()) {
                    Log.d("CommonUtils", "Deleted old log file: ${file.name}")
                } else {
                    Log.w("CommonUtils", "Failed to delete old log file: ${file.name}")
                }
            }
        }
    }

    suspend fun showUploadIncompleteDialog(context: Context, remainingRecords: Int): UserChoice =
        suspendCoroutine { continuation ->
            AlertDialog.Builder(context)
                .setTitle("Upload Incomplete")
                .setMessage("$remainingRecords records were not uploaded. Do you want to continue uploading(try again), or abort?")
                .setPositiveButton("Try Again") { dialog, _ ->
                    dialog.dismiss()
                    continuation.resume(UserChoice.CONTINUE)
                }
                .setNegativeButton("Abort") { dialog, _ ->
                    dialog.dismiss()
                    continuation.resume(UserChoice.ABORT)
                }
                .setCancelable(false)
                .show()
        }

    suspend fun syncOrders(context: Context, appDatabase: AppDatabase) {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://mezzainsight.azurewebsites.net/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        withContext(Dispatchers.IO) {
            try {
                var currentTime = LocalTime.now()
                var formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
                var timeString = currentTime.format(formatter)

                writeLogToFile(context, "DATA UPLOAD STARTED - $timeString")

                val orderHeaderRecords = orderDao.getAllForExport()
                val orderItemRecords = orderItemDao.getAllForExport()
                val recordCount = orderHeaderRecords.size + orderItemRecords.size

                // 2. Send Upload Count Record to DB
                val deviceId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
                val uploadId = withContext(Dispatchers.IO) {
                    val request = UploadInitRequest(recordCount, deviceId)
                    apiService.initializeUpload(request).execute().body()
                }

                if (uploadId == null) {
                    writeLogToFile(context, "Failed to initialize upload")
                    return@withContext
                }

                // 3. Send all data with assigned upload ID
                var uploadedCount = 0

                // Order header
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Uploading order headers...", Toast.LENGTH_SHORT).show()
                }
                for (info in orderHeaderRecords) {
                    try {
                        val response = withContext(Dispatchers.IO) {
                            apiService.insertOrderHeader(info).execute()
                        }

                        if (response.isSuccessful) {
                            orderDao.updateSentStatus(info.orderID)
                            uploadedCount++
                        } else {
                            when (response.code()) {
                                409 -> {
                                    orderDao.updateSentStatus(info.orderID)
                                    uploadedCount++
                                    writeLogToFile(context, "CONFLICT UPLOAD: $info")
                                }
                                else -> {
                                    writeLogToFile(context, "FAILED UPLOAD: $info")
                                }
                            }
                        }
                    } catch (e: Exception) {
                        writeLogToFile(context, "CAUGHT FAILED UPLOAD: $info")
                    }
                }

                // Order item
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Uploading order items...", Toast.LENGTH_SHORT).show()
                }
                for (info in orderItemRecords) {
                    try {
                        val response = withContext(Dispatchers.IO) {
                            apiService.insertOrderItem(info).execute()
                        }

                        if (response.isSuccessful) {
                            orderItemDao.updateSentStatus(info.orderItemID)
                            uploadedCount++
                        } else {
                            when (response.code()) {
                                409 -> {
                                    orderItemDao.updateSentStatus(info.orderItemID)
                                    uploadedCount++
                                    writeLogToFile(context, "CONFLICT UPLOAD: $info")
                                }
                                else -> {
                                    writeLogToFile(context, "FAILED UPLOAD: $info")
                                }
                            }
                        }
                    } catch (e: Exception) {
                        writeLogToFile(context, "CAUGHT FAILED UPLOAD: $info")
                    }
                }

                // 4. Validate total count of records for upload ID
                val validationResponse = withContext(Dispatchers.IO) {
                    apiService.validateUpload(uploadId, uploadedCount).execute()
                }

                if (!validationResponse.isSuccessful) {
                    // 5. If no good, inform user to continue upload or abort
                    val remainingRecords = recordCount - uploadedCount
                    val userChoice = showUploadIncompleteDialog(context, remainingRecords)

                    if (userChoice == UserChoice.CONTINUE) {
                        // a. If continue, try again with same upload id (recursively call this function)
                        syncData(context, appDatabase)
                        return@withContext
                    } else {
                        // b. If abort mark upload id as incomplete
                        withContext(Dispatchers.IO) {
                            apiService.markUploadIncomplete(uploadId).execute()
                        }

                        currentTime = LocalTime.now()
                        formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
                        timeString = currentTime.format(formatter)

                        writeLogToFile(context, "DATA UPLOAD ABORTED - $timeString")

                        return@withContext
                    }
                } else {
                    // 6. If good, mark upload id as complete
                    withContext(Dispatchers.IO) {
                        apiService.markUploadComplete(uploadId).execute()
                    }

                    currentTime = LocalTime.now()
                    formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
                    timeString = currentTime.format(formatter)

                    writeLogToFile(context, "DATA UPLOAD FINISHED - $timeString")

                    return@withContext
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Sync failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    suspend fun syncData(context: Context, appDatabase: AppDatabase) {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://mezzainsight.azurewebsites.net/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        withContext(Dispatchers.IO) {
            try {
                var currentTime = LocalTime.now()
                var formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
                var timeString = currentTime.format(formatter)

                writeLogToFile(context, "DATA UPLOAD STARTED - $timeString")

                val consumptionRecords = consumptionDao.getAllForExport()
                val palletLocationRecords = palletLocationDao.getAllForExport()
                val batchTrackingRecords = batchTrackingDao.getAllForExport()
                val orderHeaderRecords = orderDao.getAllForExport()
                val orderItemRecords = orderItemDao.getAllForExport()
                val recordCount = consumptionRecords.size + palletLocationRecords.size + batchTrackingRecords.size + orderHeaderRecords.size + orderItemRecords.size

                // 2. Send Upload Count Record to DB
                val deviceId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
                val uploadId = withContext(Dispatchers.IO) {
                    val request = UploadInitRequest(recordCount, deviceId)
                    apiService.initializeUpload(request).execute().body()
                }

                if (uploadId == null) {
                    writeLogToFile(context, "Failed to initialize upload")
                    return@withContext
                }

                // 3. Send all data with assigned upload ID
                var uploadedCount = 0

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

                // Clients
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Downloading clients...", Toast.LENGTH_SHORT).show()
                }
                appDatabase.clientDao().deleteAll()
                val clientResponse = apiService.getClients()
                if (clientResponse.isSuccessful) {
                    val clientList = clientResponse.body()
                    clientList?.forEach { client ->
                        appDatabase.clientDao().insertClient(client)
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
                for (info in palletLocationRecords) {
                    try {
                        val response = withContext(Dispatchers.IO) {
                            apiService.insertPalletLocation(info).execute()
                        }

                        if (response.isSuccessful) {
                            palletLocationDao.updateSentStatus(info.palletLocationID)
                            uploadedCount++
                        } else {
                            when (response.code()) {
                                409 -> {
                                    palletLocationDao.updateSentStatus(info.palletLocationID)
                                    uploadedCount++
                                    writeLogToFile(context, "CONFLICT UPLOAD: $info")
                                }
                                else -> {
                                    writeLogToFile(context, "FAILED UPLOAD: $info")
                                }
                            }
                        }
                    } catch (e: Exception) {
                        writeLogToFile(context, "CAUGHT FAILED UPLOAD: $info")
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
                for (info in batchTrackingRecords) {
                    try {
                        val response = withContext(Dispatchers.IO) {
                            apiService.insertBatchTracking(info).execute()
                        }

                        if (response.isSuccessful) {
                            batchTrackingDao.updateSentStatus(info.batchNumber)
                            uploadedCount++
                        } else {
                            when (response.code()) {
                                409 -> {
                                    batchTrackingDao.updateSentStatus(info.batchNumber)
                                    uploadedCount++
                                    writeLogToFile(context, "CONFLICT UPLOAD: $info")
                                }
                                else -> {
                                    writeLogToFile(context, "FAILED UPLOAD: $info")
                                }
                            }
                        }
                    } catch (e: Exception) {
                        writeLogToFile(context, "CAUGHT FAILED UPLOAD: $info")
                    }
                }

                // Consumption
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Uploading consumption...", Toast.LENGTH_SHORT).show()
                }
                for (info in consumptionRecords) {
                    try {
                        val response = withContext(Dispatchers.IO) {
                            apiService.insertConsumption(info).execute()
                        }

                        if (response.isSuccessful) {
                            consumptionDao.updateSentStatus(info.consumptionID)
                            uploadedCount++
                        } else {
                            when (response.code()) {
                                409 -> {
                                    consumptionDao.updateSentStatus(info.consumptionID)
                                    uploadedCount++
                                    writeLogToFile(context, "CONFLICT UPLOAD: $info")
                                }
                                else -> {
                                    writeLogToFile(context, "FAILED UPLOAD: $info")
                                }
                            }
                        }
                    } catch (e: Exception) {
                        writeLogToFile(context, "CAUGHT FAILED UPLOAD: $info")
                    }
                }

                // Consumption
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Uploading order headers...", Toast.LENGTH_SHORT).show()
                }
                for (info in orderHeaderRecords) {
                    try {
                        val response = withContext(Dispatchers.IO) {
                            apiService.insertOrderHeader(info).execute()
                        }

                        if (response.isSuccessful) {
                            orderDao.updateSentStatus(info.orderID)
                            uploadedCount++
                        } else {
                            when (response.code()) {
                                409 -> {
                                    orderDao.updateSentStatus(info.orderID)
                                    uploadedCount++
                                    writeLogToFile(context, "CONFLICT UPLOAD: $info")
                                }
                                else -> {
                                    writeLogToFile(context, "FAILED UPLOAD: $info")
                                }
                            }
                        }
                    } catch (e: Exception) {
                        writeLogToFile(context, "CAUGHT FAILED UPLOAD: $info")
                    }
                }

                // Consumption
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Uploading order items...", Toast.LENGTH_SHORT).show()
                }
                for (info in orderItemRecords) {
                    try {
                        val response = withContext(Dispatchers.IO) {
                            apiService.insertOrderItem(info).execute()
                        }

                        if (response.isSuccessful) {
                            orderItemDao.updateSentStatus(info.orderItemID)
                            uploadedCount++
                        } else {
                            when (response.code()) {
                                409 -> {
                                    orderItemDao.updateSentStatus(info.orderItemID)
                                    uploadedCount++
                                    writeLogToFile(context, "CONFLICT UPLOAD: $info")
                                }
                                else -> {
                                    writeLogToFile(context, "FAILED UPLOAD: $info")
                                }
                            }
                        }
                    } catch (e: Exception) {
                        writeLogToFile(context, "CAUGHT FAILED UPLOAD: $info")
                    }
                }

                // 4. Validate total count of records for upload ID
                val validationResponse = withContext(Dispatchers.IO) {
                    apiService.validateUpload(uploadId, uploadedCount).execute()
                }

                if (!validationResponse.isSuccessful) {
                    // 5. If no good, inform user to continue upload or abort
                    val remainingRecords = recordCount - uploadedCount
                    val userChoice = showUploadIncompleteDialog(context, remainingRecords)

                    if (userChoice == UserChoice.CONTINUE) {
                        // a. If continue, try again with same upload id (recursively call this function)
                        syncData(context, appDatabase)
                        return@withContext
                    } else {
                        // b. If abort mark upload id as incomplete
                        withContext(Dispatchers.IO) {
                            apiService.markUploadIncomplete(uploadId).execute()
                        }

                        currentTime = LocalTime.now()
                        formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
                        timeString = currentTime.format(formatter)

                        writeLogToFile(context, "DATA UPLOAD ABORTED - $timeString")

                        return@withContext
                    }
                } else {
                    // 6. If good, mark upload id as complete
                    withContext(Dispatchers.IO) {
                        apiService.markUploadComplete(uploadId).execute()
                    }

                    currentTime = LocalTime.now()
                    formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
                    timeString = currentTime.format(formatter)

                    writeLogToFile(context, "DATA UPLOAD FINISHED - $timeString")

                    return@withContext
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Sync failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun isConnectedToInternet(): Boolean {
        return try {
            val ipAddress = InetAddress.getByName("google.ca")
            !ipAddress.isLoopbackAddress
        } catch (e: Exception) {
            false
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