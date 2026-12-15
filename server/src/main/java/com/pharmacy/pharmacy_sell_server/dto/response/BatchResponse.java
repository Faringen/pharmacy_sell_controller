package com.pharmacy.pharmacy_sell_server.dto.response;

import java.time.LocalDate;

public record BatchResponse(Long id, Long medicineId, String medicine, String series,
                            LocalDate expiryDate, int qtyLeft) {}