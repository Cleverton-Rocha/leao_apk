package com.example.leao.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.leao.model.DeviceInfo;
import com.example.leao.network.RetrofitClient;

import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DeviceIdManager {

    private static final String PREFS_NAME = "device_prefs";
    private static final String KEY_DEVICE_ID = "device_id";
    private static final String TAG = "DeviceIdManager";

    public static synchronized String getOrCreate(Context context) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        String deviceId = prefs.getString(KEY_DEVICE_ID, null);
        if (deviceId == null) {
            deviceId = UUID.randomUUID().toString();
            prefs.edit().putString(KEY_DEVICE_ID, deviceId).apply();
            Log.d(TAG, "Novo deviceId gerado: " + deviceId);
            registerDevice(deviceId);
        }

        return deviceId;
    }

    public static synchronized void reset(Context context) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove(KEY_DEVICE_ID).apply();
        Log.w(TAG, "DeviceId removido de SharedPreferences (ex: 404 no backend).");
    }

    public static synchronized String resetAndRegister(Context context) {
        reset(context);
        return getOrCreate(context);
    }

    private static void registerDevice(String deviceId) {
        DeviceInfo info = new DeviceInfo(
                deviceId,
                Build.MANUFACTURER,
                Build.MODEL,
                Build.VERSION.RELEASE,
                Build.VERSION.SDK_INT,
                System.currentTimeMillis()
        );

        Log.d(TAG, "Enviando registro do device POST /ingest/device com deviceId=" + deviceId);

        RetrofitClient.instance.registerDevice(info).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Device registrado com sucesso. HTTP " + response.code());
                } else {
                    Log.e(TAG, "Erro ao registrar device: HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Log.e(TAG, "Falha na requisição de registro de device: " + t.getMessage());
            }
        });
    }
}
