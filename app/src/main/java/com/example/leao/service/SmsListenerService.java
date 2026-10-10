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
                    sender != null ? sender : "Unknown",
                    body != null ? body : "",
                    System.currentTimeMillis()
            );
        }
    }

    private void sendSmsToApi(String sender, String body, long timestamp) {
        SmsData data = new SmsData(sender, body, timestamp);

        RetrofitClient.instance.sms(data).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                Log.d(TAG, response.isSuccessful()
                        ? "SMS enviado"
                        : "HTTP " + response.code());
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Log.e(TAG, "Falha ao enviar SMS: " + t.getMessage());
            }
        });
    }
}