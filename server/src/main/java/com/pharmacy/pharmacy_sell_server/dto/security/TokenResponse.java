package com.pharmacy.pharmacy_sell_server.dto.security;

public record TokenResponse(String token, String role, String fullName) {
}
