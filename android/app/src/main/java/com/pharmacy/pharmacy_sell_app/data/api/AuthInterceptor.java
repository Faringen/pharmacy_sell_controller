package com.pharmacy.pharmacy_sell_app.data.api;

import com.pharmacy.pharmacy_sell_app.data.local.TokenStorage;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {
    private final TokenStorage storage;

    public AuthInterceptor(TokenStorage storage) {
        this.storage = storage;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request rq = chain.request();
        String token = storage.getToken();
        if(token != null) {
            rq = rq.newBuilder()
                    .header("Authorization", "Bearer " + token)
                    .build();
        }
        return chain.proceed(rq);
    }
}
