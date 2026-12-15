package com.pharmacy.pharmacy_sell_server.service;

import com.pharmacy.pharmacy_sell_server.dto.response.SalesReportResponse;
import com.pharmacy.pharmacy_sell_server.exception.BusinessException;
import com.pharmacy.pharmacy_sell_server.model.Sale;
import com.pharmacy.pharmacy_sell_server.model.enums.PaymentType;
import com.pharmacy.pharmacy_sell_server.repository.SaleRepository;
import com.pharmacy.pharmacy_sell_server.repository.SaleReturnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ReportService {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final SaleRepository saleRepo;
    private final SaleReturnRepository returnRepo;

    @Transactional(readOnly = true)
    public SalesReportResponse salesReport(LocalDate from, LocalDate to) {
        checkPeriod(from, to);
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay();

        List<Sale> sales = saleRepo.findBetween(start, end);

        BigDecimal revenue = sumTotals(sales.stream());
        BigDecimal cash = sumTotals(sales.stream().filter(s -> s.getPaymentType() == PaymentType.CASH));
        BigDecimal card = sumTotals(sales.stream().filter(s -> s.getPaymentType() == PaymentType.CARD));
        BigDecimal average = sales.isEmpty()
                ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(sales.size()), 2, RoundingMode.HALF_UP);

        BigDecimal returns = returnRepo.findBetween(start, end).stream()
                .map(r -> r.getSaleItem().getPrice().multiply(BigDecimal.valueOf(r.getQuantity()))).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<SalesReportResponse.DayRow> days = sales.stream()
                .collect(Collectors.groupingBy(s -> s.getSaleDateTime().toLocalDate(), TreeMap::new, Collectors.toList())).entrySet().stream()
                .map(e -> new SalesReportResponse.DayRow(e.getKey(), e.getValue().size(), sumTotals(e.getValue().stream()))).toList();

        return new SalesReportResponse(from, to, sales.size(), revenue, average,
                cash, card, returns, revenue.subtract(returns), days);
    }

    @Transactional(readOnly = true)
    public String salesCsv(LocalDate from, LocalDate to) {
        checkPeriod(from, to);
        StringBuilder sb = new StringBuilder("№ чека;Дата и время;Сотрудник;Оплата;Сумма\n");
        for (Sale s : saleRepo.findBetween(from.atStartOfDay(), to.plusDays(1).atStartOfDay())) {
            sb.append(s.getId()).append(';')
                    .append(s.getSaleDateTime().format(DT)).append(';')
                    .append(csv(s.getUser().getFullName())).append(';')
                    .append(s.getPaymentType() == PaymentType.CASH ? "Наличные" : "Карта").append(';')
                    .append(s.getTotal().toPlainString().replace('.', ',')).append('\n');
        }
        return sb.toString();
    }

    private void checkPeriod(LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw BusinessException.badRequest("Дата «по» раньше даты «с»");
        }
    }

    private BigDecimal sumTotals(Stream<Sale> sales) {
        return sales.map(Sale::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}