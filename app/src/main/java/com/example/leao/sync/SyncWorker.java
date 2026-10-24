package com.example.leao.sync;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.leao.db.AppDatabase;
import com.example.leao.db.PendingUpload;
import com.example.leao.db.PendingUploadDao;
import com.example.leao.model.LocationData;
import com.example.leao.model.SmsData;
import com.example.leao.network.RetrofitClient;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.List;

import retrofit2.Response;

public class SyncWorker extends Worker {

    private static final String TAG = "SYNC";
    private static final long SEVEN_DAYS_MS = 7L * 24L * 60L * 60L * 1000L;

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        PendingUploadDao dao = AppDatabase.getInstance(getApplicationContext()).pendingUploadDao();
        Gson gson = new Gson();

        dao.deleteOlderThan(System.currentTimeMillis() - SEVEN_DAYS_MS);

        List<PendingUpload> batch = dao.nextBatch(50);
        if (batch.isEmpty()) {
            return Result.success();
        }

        int successCount = 0;
        int failCount = 0;
        boolean retryRequired = false;

        for (PendingUpload upload : batch) {
            try {
                Response<Void> response = null;

                if ("sms".equals(upload.getType())) {
                    SmsData data = gson.fromJson(upload.getPayload(), SmsData.class);
                    response = RetrofitClient.instance.sms(data).execute();
                } else if ("location".equals(upload.getType())) {
                    LocationData data = gson.fromJson(upload.getPayload(), LocationData.class);
                    response = RetrofitClient.instance.location(data).execute();
                }

                if (response != null) {
                    if (response.isSuccessful()) {
                        dao.delete(upload);
                        successCount++;
                    } else if (response.code() >= 400 && response.code() < 500) {
                        Log.e(TAG, "Dado inválido (HTTP " + response.code() + "). Descartando ID " + upload.getId());
                        dao.delete(upload);
                        failCount++;
                    } else if (response.code() >= 500) {
                        Log.e(TAG, "Erro no servidor (HTTP " + response.code() + "). Mantendo na fila.");
                        retryRequired = true;
                    }
                }
            } catch (IOException e) {
                Log.e(TAG, "Erro de conexão: " + e.getMessage() + ". Mantendo na fila.");
                retryRequired = true;
                break; 
            } catch (Exception e) {
                Log.e(TAG, "Erro fatal ao processar ID " + upload.getId() + ": " + e.getMessage());
                dao.delete(upload);
                failCount++;
            }
        }

        Log.d(TAG, "Lote processado. Sucesso: " + successCount + ", Falhas descartadas: " + failCount);

        if (retryRequired) {
            return Result.retry();
        }

        return Result.success();
    }
}
