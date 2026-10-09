package com.example.leao.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.util.Log;

import com.example.leao.model.SmsData;
import com.example.leao.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SmsListenerService extends BroadcastReceiver {


    @Override
    public void onReceive(Context context, Intent intent) {
        if (Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                Object[] pdus = (Object[]) bundle.get("pdus");
                if (pdus != null) {
                    for (Object pdu : pdus) {
                        SmsMessage smsMessage = SmsMessage.createFromPdu((byte[]) pdu);

                        String sender = smsMessage.getDisplayOriginatingAddress();
                        if (sender == null) {
                            sender = "Unknown";
                        }

                        String messageBody = smsMessage.getDisplayMessageBody();
                        if (messageBody == null) {
                            messageBody = "";
                        }

                        Log.d("SMS", "From: " + sender + ", Body: " + messageBody);

                        Long timestamp = System.currentTimeMillis();
                        sendSmsToApi(sender, messageBody, timestamp);
                    }
                }
            }
        }
    }

    private void sendSmsToApi(String sender, String body, Long timestamp) {
        try {
            SmsData smsData = new SmsData(sender, body, timestamp);

            Call<Void> call = RetrofitClient.instance.sms(smsData);

            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Log.d("SMS_API", "SMS enviado para API com sucesso!");
                    } else {
                        Log.e("SMS_API", "Erro ao enviar SMS: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e("SMS_API", "Exceção ao enviar SMS: " + t.getMessage());
                    t.printStackTrace();
                }
            });

        } catch (Exception e) {
            Log.e("SMS_API", "Exceção ao enviar SMS: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

