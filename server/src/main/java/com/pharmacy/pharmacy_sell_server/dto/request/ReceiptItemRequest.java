package com.pharmacy.pharmacy_sell_server.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceiptItemRequest(@NotNull Long medicineId, @NotBlank String series,
                                 @NotNull LocalDate expiryDate, @Positive int quantity,
                                 @NotNull @PositiveOrZero BigDecimal purchasePrice) {
}
