package com.pharmacy.pharmacy_sell_app.data.api;

import com.pharmacy.pharmacy_sell_app.data.model.Batch;
import com.pharmacy.pharmacy_sell_app.data.model.LoginRequest;
import com.pharmacy.pharmacy_sell_app.data.model.LoginResponse;
import com.pharmacy.pharmacy_sell_app.data.model.Medicine;
import com.pharmacy.pharmacy_sell_app.data.model.StockItem;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface PharmacyApi {
    @POST("api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest body);

    @GET("api/stock")
    Call<List<StockItem>> stock();

    @GET("api/stock/low")
    Call<List<StockItem>> stockLow();

    @GET("api/medicines/{id}")
    Call<Medicine> medicine(@Path("id") long id);

    @GET("api/stock/medicines/{id}/batches")
    Call<List<Batch>> batches(@Path("id") long id);
}
