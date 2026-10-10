package com.example.leao.network;

import com.example.leao.model.LocationData;
import com.example.leao.model.SmsData;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {
    @POST("sms")
    Call<Void> sms(@Body SmsData smsData);

    @POST("location")
    Call<Void> location(@Body LocationData locationData);
}

