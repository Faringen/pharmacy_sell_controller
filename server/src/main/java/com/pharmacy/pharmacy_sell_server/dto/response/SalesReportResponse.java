package com.pharmacy.pharmacy_sell_server.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SalesReportResponse(LocalDate from, LocalDate to,
                                  long saleCount, BigDecimal revenue, BigDecimal averageCheck,
                                  BigDecimal cashTotal, BigDecimal cardTotal,
                                  BigDecimal returnAmount, BigDecimal newRevenue, List<DayRow> days) {
    public record DayRow(LocalDate date, long saleCount, BigDecimal revenue) {}
}
