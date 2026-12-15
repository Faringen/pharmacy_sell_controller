package com.pharmacy.pharmacy_sell_server.dto.request;

import com.pharmacy.pharmacy_sell_server.model.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(@NotBlank String login,
                                @NotBlank @Size(min = 8, message = "Пароль не короче 8 символов") String password,
                                @NotBlank String fullName,
                                @NotNull Role role) {}