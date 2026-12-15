package com.pharmacy.pharmacy_sell_server.dto.request;


import com.pharmacy.pharmacy_sell_server.model.enums.WriteOffReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record WriteOffRequest(@NotNull Long batchId, @Positive int quantity,
                              @NotNull WriteOffReason reason){}