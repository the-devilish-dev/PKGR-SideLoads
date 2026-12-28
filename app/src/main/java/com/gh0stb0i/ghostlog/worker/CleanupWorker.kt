package com.gh0stb0i.ghostlog.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.textguard.data.TextDatabase

/**
 * WorkManager worker that periodically purges snapshots older than 24 hours
 * from the database.  Running this cleanup as a background task avoids
 * performing database operations on the main thread and keeps the app
 * responsive.
 */
class CleanupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val dao = TextDatabase.getInstance(applicationContext).textSnapshotDao()
            val cutoff = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
            dao.deleteOlderThan(cutoff)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}