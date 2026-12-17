package com.pharmacy.pharmacy_sell_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.ViewKt;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavHostController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.pharmacy.pharmacy_sell_app.data.local.TokenStorage;
import com.pharmacy.pharmacy_sell_app.ui.login.LoginActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TokenStorage storage = new TokenStorage(this);
        if(storage.getToken() == null){
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insert) ->{
            Insets bars = insert.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return insert;
        });


        BottomNavigationView nav = findViewById(R.id.bottomNav);
        NavHostFragment host = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.navHost);
        NavController controller = host.getNavController();
        NavigationUI.setupWithNavController(nav, controller);

        boolean admin = "ADMIN".equals(storage.getRole());
        nav.getMenu().findItem(R.id.reportsFragment).setVisible(admin);
        nav.getMenu().findItem(R.id.usersFragment).setVisible(admin);
    }
}