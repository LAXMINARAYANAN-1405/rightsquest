package com.rightsquest.app.data.remote.firestore.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val workManager: WorkManager by lazy {
        WorkManager.getInstance(context)
    }

    /**
     * Trigger outbound upload synchronization worker
     */
    fun scheduleUploadSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val uploadWorkRequest = OneTimeWorkRequestBuilder<FirestoreUploadWorker>()
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniqueWork(
            WORK_NAME_OUTBOUND_UPLOAD,
            ExistingWorkPolicy.REPLACE,
            uploadWorkRequest
        )
    }

    companion object {
        const val WORK_NAME_OUTBOUND_UPLOAD = "firestore_outbound_upload_work"
    }
}
