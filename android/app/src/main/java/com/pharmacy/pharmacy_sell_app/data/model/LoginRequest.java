package com.pharmacy.pharmacy_sell_app.data.model;

public class LoginRequest {
    public String login, password;

    public LoginRequest(String login, String password) {
        this.login = login;
        this.password = password;
    }
}
