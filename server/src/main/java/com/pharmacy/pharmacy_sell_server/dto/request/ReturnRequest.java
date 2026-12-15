package com.pharmacy.pharmacy_sell_server.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReturnRequest(@NotNull Long saleItemId, @Positive int quantity) {
}
