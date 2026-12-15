package com.pharmacy.pharmacy_sell_server.dto.response;

import java.math.BigDecimal;

public record SaleItemResponse(Long batchId, String medicine, String series, int quantity, BigDecimal price) {
}
