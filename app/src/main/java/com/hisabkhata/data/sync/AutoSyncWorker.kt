package com.hisabkhata.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.EntryPointAccessors

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AutoSyncEntryPoint {
    fun sync(): SyncCoordinator
    fun preferences(): com.hisabkhata.data.settings.AppPreferences
    fun session(): com.hisabkhata.data.cloud.CloudSession
}

class AutoSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val entry = EntryPointAccessors.fromApplication(applicationContext, AutoSyncEntryPoint::class.java)
        val sync = entry.sync()
        val preferences = entry.preferences()
        val session = entry.session()
        if (preferences.appMode.value != com.hisabkhata.data.settings.AppMode.FULL) return Result.success()
        if (session.currentUserId() == null) {
            if (!preferences.rememberMe.value) return Result.success()
            val token = preferences.savedRefreshToken() ?: return Result.success()
            if (!session.restoreSession(token)) return Result.retry()
            preferences.setSavedRefreshToken(session.currentRefreshToken())
        }
        val pass = sync.pushNow()
        return if (sync.state.value.status == SyncStatus.WAITING ||
            (pass == null && sync.state.value.detail != null)) Result.retry() else Result.success()
    }
}
