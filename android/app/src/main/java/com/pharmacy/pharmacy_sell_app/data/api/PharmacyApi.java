package com.pharmacy.pharmacy_sell_app.data.api;

import com.pharmacy.pharmacy_sell_app.data.model.LoginRequest;
import com.pharmacy.pharmacy_sell_app.data.model.LoginResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface PharmacyApi {
    @POST("api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest body);
}
