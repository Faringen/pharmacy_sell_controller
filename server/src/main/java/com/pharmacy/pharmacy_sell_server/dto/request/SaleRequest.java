package com.pharmacy.pharmacy_sell_server.dto.request;

import com.pharmacy.pharmacy_sell_server.model.enums.PaymentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SaleRequest(@NotNull PaymentType paymentType,
                          @NotEmpty List<@Valid SaleItemRequest> items){}