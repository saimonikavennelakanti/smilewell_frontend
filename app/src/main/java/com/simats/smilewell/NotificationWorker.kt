package com.simats.smilewell

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.simats.smilewell.api.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NotificationWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val sessionManager = UserSessionManager(applicationContext)
        val userId = sessionManager.getUserId()

        if (userId == -1) {
            return@withContext Result.success()
        }

        try {
            val response = RetrofitClient.instance.checkAndNotify(mapOf("user_id" to userId)).execute()
            if (response.isSuccessful) {
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
