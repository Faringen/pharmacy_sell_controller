package com.pharmacy.pharmacy_sell_app.data.api;

import android.content.Context;

import com.pharmacy.pharmacy_sell_app.data.local.TokenStorage;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static final String BASE_URL = "http://192.168.31.49:8080/";
    private static PharmacyApi api;
    public static PharmacyApi get(Context c) {
        if (api == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(new AuthInterceptor(new TokenStorage(c.getApplicationContext())))
                    .build();
            api = new Retrofit.Builder().baseUrl(BASE_URL).client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build().create(PharmacyApi.class);
        }
        return api;
    }
}