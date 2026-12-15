package com.pharmacy.pharmacy_sell_server.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordRequest(@NotBlank @Size(min = 8, message = "Пароль не короче 8 символов") String password) {}