package com.pharmacy.pharmacy_sell_app.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.ViewKt;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.pharmacy.pharmacy_sell_app.MainActivity;
import com.pharmacy.pharmacy_sell_app.R;
import com.pharmacy.pharmacy_sell_app.data.api.ApiClient;
import com.pharmacy.pharmacy_sell_app.data.local.TokenStorage;
import com.pharmacy.pharmacy_sell_app.data.model.LoginRequest;
import com.pharmacy.pharmacy_sell_app.data.model.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etLogin, etPassword;
    private TextView tvError;
    private ProgressBar progress;
    private MaterialButton btnLogin;
    private TokenStorage storage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        storage = new TokenStorage(this);

        if (storage.getToken() != null) {
            openMain();
            return;
        }

        setContentView(R.layout.activity_login);
        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insert) ->{
            Insets bars = insert.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(20, 0, 20, bars.bottom);
            return insert;
        });
        etLogin = findViewById(R.id.etLogin);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        progress = findViewById(R.id.progress);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> doLogin());
    }

    private void doLogin() {
        String login = String.valueOf(etLogin.getText()).trim();
        String password = String.valueOf(etPassword.getText());

        if (login.isEmpty() || password.isEmpty()) {
            showError("Введите логин и пароль");
            return;
        }

        setLoading(true);
        ApiClient.get(this).login(new LoginRequest(login, password))
                .enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> r) {
                        Log.d("Login", "code = " + r.code() + " token = " + (r.body() != null ? r.body().token : "null body"));
                        setLoading(false);
                        if (r.isSuccessful() && r.body() != null) {
                            storage.save(r.body());
                            openMain();
                        } else {
                            showError("Неверный логин или пароль");
                        }
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        setLoading(false);
                        showError("Нет связи с сервером");
                    }});
    }

    private void setLoading(boolean on) {
        progress.setVisibility(on ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!on);
        if (on) tvError.setVisibility(View.GONE);
    }

    private void showError(String msg) {
        tvError.setText(msg);
        tvError.setVisibility(View.VISIBLE);
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
