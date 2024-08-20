package com.example.mezzalogix.common

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.mezzalogix.database.AppDatabase

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val appDatabase = AppDatabase.getDatabase(applicationContext)
        Log.d("BACKGROUND WORKER", "PRE UPLOAD")
        Utils.syncData(applicationContext, appDatabase)
        Log.d("BACKGROUND WORKER", "POST UPLOAD")
        return Result.success()
    }
}