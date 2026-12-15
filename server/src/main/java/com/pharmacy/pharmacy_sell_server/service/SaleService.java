package com.pharmacy.pharmacy_sell_server.service;

import com.pharmacy.pharmacy_sell_server.dto.request.ReturnRequest;
import com.pharmacy.pharmacy_sell_server.dto.request.SaleItemRequest;
import com.pharmacy.pharmacy_sell_server.dto.request.SaleRequest;
import com.pharmacy.pharmacy_sell_server.dto.response.SaleResponse;
import com.pharmacy.pharmacy_sell_server.exception.BusinessException;
import com.pharmacy.pharmacy_sell_server.model.*;
import com.pharmacy.pharmacy_sell_server.repository.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepo;
    private final SaleItemRepository saleItemRepo;
    private final SaleReturnRepository saleReturnRepo;
    private final MedicineRepository medicineRepo;
    private final BatchRepository batchRepo;

    @Transactional
    public SaleResponse create(@Valid SaleRequest rq, User user) {
        Sale sale = new Sale();
        sale.setUser(user);
        sale.setPaymentType(rq.paymentType());
        sale.setSaleDateTime(LocalDateTime.now());

        for (SaleItemRequest line: rq.items()){
            sellMedicine(sale, line);
        }
        sale.setTotal(calcTotal(sale));
        return SaleResponse.form(saleRepo.save(sale));
    }

    private BigDecimal calcTotal(Sale sale) {
        return sale.getItems().stream().map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void sellMedicine(Sale sale, SaleItemRequest line) {
        Medicine med = medicineRepo.findById(line.medicineId()).orElseThrow(() -> BusinessException.notFound("Препарат не найден"));
        if(med.isArchived()) throw BusinessException.badRequest("Препарат снят с продажи: " + med.getTradeName());
        if (med.isPrescription() && (line.rxNumber() == null || line.rxNumber().isBlank())) throw BusinessException.badRequest("Нужен номер рецепта: " + med.getTradeName());

        int left = line.quantity();
        for(Batch b : batchRepo.findAvailable(med.getId(), LocalDate.now())){
            if (left == 0) break;
            int take = Math.min(left, b.getQtyLeft());
            b.setQtyLeft(b.getQtyLeft() - take);

            SaleItem item = new SaleItem();
            item.setBatch(b);
            item.setQuantity(take);
            item.setPrice(med.getPrice());
            item.setRxNumber(line.rxNumber());

            sale.addItem(item);
            left-=take;
        }
        if(left>0)throw BusinessException.badRequest("Недостаточно препаратов на складе: " + med.getTradeName());
    }

    @Transactional(readOnly = true)
    public List<SaleResponse> findByDate(LocalDate date) {
        return saleRepo.findBetween(date.atStartOfDay(), date.plusDays(1).atStartOfDay()).stream().map(SaleResponse::form).toList();
    }

    @Transactional(readOnly = true)
    public SaleResponse get(Long id) {
        return saleRepo.findById(id).map(SaleResponse::form)
                .orElseThrow(() -> BusinessException.notFound("Чек не найден: id " + id));
    }

    @Transactional
    public void registerReturn(ReturnRequest req, User user) {
        SaleItem item = saleItemRepo.findById(req.saleItemId()).orElseThrow(() -> BusinessException.notFound("Позиция чека не найдена"));
        long available = item.getQuantity() - saleReturnRepo.sumReturned(item.getId());
        if(req.quantity() > available) throw BusinessException.badRequest("Можно вернуть на больше " + available);

        Batch batch = item.getBatch();
        batch.setQtyLeft(batch.getQtyLeft() + req.quantity());

        SaleReturn r = new SaleReturn();
        r.setSaleItem(item);
        r.setUser(user);
        r.setQuantity(req.quantity());
        r.setReturnDateTime(LocalDateTime.now());
        saleReturnRepo.save(r);
    }
}
