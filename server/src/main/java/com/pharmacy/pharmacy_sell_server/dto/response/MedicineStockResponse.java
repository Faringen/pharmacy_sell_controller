package com.pharmacy.pharmacy_sell_server.dto.response;

public record MedicineStockResponse(Long id, String tradeName, long stock, int minStock) {}