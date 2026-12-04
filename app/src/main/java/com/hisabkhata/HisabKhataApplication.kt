package com.hisabkhata

import android.app.Application
import android.content.res.Configuration
import com.hisabkhata.data.drive.AutomaticDriveBackupScheduler
import com.hisabkhata.data.settings.AppLocale
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class HisabKhataApplication : Application() {
    @Inject lateinit var backupScheduler: AutomaticDriveBackupScheduler

    override fun onCreate() {
        super.onCreate()
        AppLocale.useLatinNumberFormatting()
        // Restores a missing future job after an upgrade or normal app restart.
        backupScheduler.scheduleNext()
        val syncConstraints = androidx.work.Constraints.Builder()
            .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
            .build()
        val syncRequest = androidx.work.PeriodicWorkRequestBuilder<com.hisabkhata.data.sync.AutoSyncWorker>(
            15, java.util.concurrent.TimeUnit.MINUTES
        ).setConstraints(syncConstraints).build()
        androidx.work.WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "hisab_khata_auto_sync",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // The system may reset the process format category on a language change.
        AppLocale.useLatinNumberFormatting()
    }
}
