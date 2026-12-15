package com.pharmacy.pharmacy_sell_server.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SaleItemRequest(@NotNull Long medicineId, @Positive int quantity, String rxNumber) { }

