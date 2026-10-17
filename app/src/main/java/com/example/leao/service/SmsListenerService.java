package com.example.leao.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.leao.model.SmsData;
import com.example.leao.network.RetrofitClient;
import com.example.leao.util.DeviceIdManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SmsListenerService extends BroadcastReceiver {

    private static final String TAG = "SMS";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) return;

        SmsMessage[] messages = Telephony.Sms.Intents.getMessagesFromIntent(intent);
        if (messages == null) return;

        for (SmsMessage sms : messages) {
            if (sms == null) continue;

            String sender = sms.getDisplayOriginatingAddress();
            String body = sms.getDisplayMessageBody();

            sendSmsToApi(
                    context,
                    sender != null ? sender : "Unknown",
                    body != null ? body : "",
                    System.currentTimeMillis()
            );
        }
    }

    private void sendSmsToApi(Context context, String sender, String body, long timestamp) {
        String deviceId = DeviceIdManager.getOrCreate(context);
        Log.d(TAG, "Enviando SMS com deviceId=" + deviceId);

        SmsData data = new SmsData(deviceId, sender, body, timestamp);

        RetrofitClient.instance.sms(data).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "SMS enviado com sucesso! HTTP " + response.code());
                } else {
                    Log.e(TAG, "Erro no envio de SMS: HTTP " + response.code());
                    if (response.code() == 404) {
                        Log.w(TAG, "Backend retornou 404. DeviceId não encontrado. Regerando e registrando novo device...");
                        DeviceIdManager.resetAndRegister(context);
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Log.e(TAG, "Falha ao enviar SMS: " + t.getMessage());
            }
        });
    }
}
