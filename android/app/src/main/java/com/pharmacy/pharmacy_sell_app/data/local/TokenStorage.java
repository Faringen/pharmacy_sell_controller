package com.pharmacy.pharmacy_sell_app.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.pharmacy.pharmacy_sell_app.data.model.LoginResponse;

public class TokenStorage {
    private final SharedPreferences prefs;

    public TokenStorage(Context c) {
        this.prefs = c.getSharedPreferences("auth", Context.MODE_PRIVATE);
    }

    public void save(LoginResponse r){
        prefs.edit().putString("token", r.token)
                .putString("role", r.role)
                .putString("name", r.fullName).apply();
    }

    public String getToken(){ return  prefs.getString("token", null);}
    public String getRole(){return  prefs.getString("role", null);}
    public void clear(){prefs.edit().clear().apply();}
}
