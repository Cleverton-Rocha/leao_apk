package com.example.leao.sync;

import android.content.Context;
import android.util.Log;

import androidx.work.BackoffPolicy;
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.example.leao.db.AppDatabase;
import com.example.leao.db.PendingUpload;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class UploadQueue {

    private static final String TAG = "QUEUE";
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    public static void enqueue(Context context, String type, String jsonPayload) {
        executor.execute(() -> {
            PendingUpload upload = new PendingUpload();
            upload.setType(type);
            upload.setPayload(jsonPayload);
            upload.setCreatedAt(System.currentTimeMillis());

            AppDatabase db = AppDatabase.getInstance(context);
            db.pendingUploadDao().insert(upload);

            int count = db.pendingUploadDao().count();
            Log.d(TAG, "Enfileirado: " + type + ". Tamanho atual da fila: " + count);

            scheduleSync(context);
        });
    }

    private static void scheduleSync(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .setConstraints(constraints)
                .setBackoffCriteria(
                        BackoffPolicy.EXPONENTIAL,
                        OneTimeWorkRequest.MIN_BACKOFF_MILLIS,
                        TimeUnit.MILLISECONDS)
                .addTag("sync_uploads")
                .build();

        WorkManager.getInstance(context).enqueueUniqueWork(
                "sync_uploads",
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                workRequest
        );
    }
}
