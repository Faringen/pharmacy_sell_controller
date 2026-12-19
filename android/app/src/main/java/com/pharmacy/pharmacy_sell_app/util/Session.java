package com.pharmacy.pharmacy_sell_app.util;

import android.app.Activity;
import android.content.Intent;

import com.pharmacy.pharmacy_sell_app.data.local.TokenStorage;
import com.pharmacy.pharmacy_sell_app.ui.login.LoginActivity;

public class Session {
    public static void logout(Activity activity){
        new TokenStorage(activity).clear();
        activity.startActivity(new Intent(activity, LoginActivity.class));
        activity.finish();
    }
}
