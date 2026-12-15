package com.pharmacy.pharmacy_sell_server.dto.request;

import com.pharmacy.pharmacy_sell_server.model.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserUpdateRequest(@NotBlank String fullName, @NotNull Role role) {}
