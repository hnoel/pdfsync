// SPDX-License-Identifier: GPL-3.0-or-later
package org.example.pdfsync

import android.content.Context
import androidx.work.*
import java.text.DateFormat
import java.util.Date
import java.util.concurrent.TimeUnit

class SyncWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result = synchronized(lock) {
        val store = Store(applicationContext)
        val now = DateFormat.getDateTimeInstance().format(Date())
        try {
            store.put("stamp", Ftps.sync(store.server(), store.certs(), store.pdf, store.get("stamp")))
            store.put("status", "OK: $now")
            Result.success()
        } catch (e: Exception) {
            store.put("status", "Failed: $now: ${e.message}")
            Result.failure() // periodic work runs again at the next interval
        }
    }

    companion object {
        private val lock = Any() // manual and periodic runs must not overlap
        private val online = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

        fun schedule(context: Context, minutes: Long) {
            val request = PeriodicWorkRequestBuilder<SyncWorker>(minutes.coerceAtLeast(15), TimeUnit.MINUTES)
                .setConstraints(online).build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork("periodic", ExistingPeriodicWorkPolicy.UPDATE, request)
        }

        fun now(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork("now", ExistingWorkPolicy.KEEP,
                OneTimeWorkRequestBuilder<SyncWorker>().setConstraints(online).build())
        }
    }
}
