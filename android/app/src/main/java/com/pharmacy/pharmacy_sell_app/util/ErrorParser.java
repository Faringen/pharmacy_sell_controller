package com.pharmacy.pharmacy_sell_app.util;

import android.util.JsonReader;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;

import retrofit2.Response;

public class ErrorParser {
    public static String message(Response<?> r) {
        try {
            String body = r.errorBody().string();
            JsonObject o = new JsonParser().parse(body).getAsJsonObject();
            if (o.has("message")) return o.get("message").getAsString();
        } catch (Exception ignored) { }
        return "Ошибка " + r.code();
    }
}