package com.example.leao.receiver;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;

import androidx.core.content.ContextCompat;

import com.example.leao.service.LocationService;

public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "BOOT_RECEIVER";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;

        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action) ||
                Intent.ACTION_MY_PACKAGE_REPLACED.equals(action) ||
                "android.intent.action.QUICKBOOT_POWERON".equals(action)) {

            Log.d(TAG, "Boot/Reboot detectado. Verificando permissões para iniciar LocationService...");

            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

                Intent serviceIntent = new Intent(context, LocationService.class);
                ContextCompat.startForegroundService(context, serviceIntent);
                Log.d(TAG, "LocationService iniciado via BootReceiver");
            } else {
                Log.w(TAG, "Permissões de localização não concedidas. Não foi possível iniciar o serviço no boot.");
            }
        }
    }
}
