package com.pharmacy.pharmacy_sell_server.dto.response;

import java.time.LocalDate;

public record ReceiptResponse(Long id, String supplier, String docNumber,
                              LocalDate docDate, int itemsCount) {}