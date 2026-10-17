package com.example.leao.network;

import com.example.leao.model.DeviceInfo;
import com.example.leao.model.LocationData;
import com.example.leao.model.SmsData;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {
    @POST("ingest/sms")
    Call<Void> sms(@Body SmsData smsData);

    @POST("ingest/location")
    Call<Void> location(@Body LocationData locationData);

    @POST("ingest/device")
    Call<Void> registerDevice(@Body DeviceInfo info);
}
