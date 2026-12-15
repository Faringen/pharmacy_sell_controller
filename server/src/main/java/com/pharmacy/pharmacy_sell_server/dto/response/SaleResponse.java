package com.pharmacy.pharmacy_sell_server.dto.response;

import com.pharmacy.pharmacy_sell_server.model.Sale;
import com.pharmacy.pharmacy_sell_server.model.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(Long id, LocalDateTime dateTime, PaymentType paymentType,
                           BigDecimal total, List<SaleItemResponse> items) {
    public static SaleResponse form(Sale s){
        return new SaleResponse(s.getId(), s.getSaleDateTime(), s.getPaymentType(), s.getTotal(),
                s.getItems().stream().map(i -> new SaleItemResponse(
                        i.getBatch().getId(),
                        i.getBatch().getMedicine().getTradeName(),
                        i.getBatch().getSeries(),
                        i.getQuantity(), i.getPrice()
                )).toList());
    }
}
