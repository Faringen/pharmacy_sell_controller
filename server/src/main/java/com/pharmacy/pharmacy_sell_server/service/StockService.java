package com.pharmacy.pharmacy_sell_server.service;

import com.pharmacy.pharmacy_sell_server.dto.response.BatchResponse;
import com.pharmacy.pharmacy_sell_server.dto.response.MedicineStockResponse;
import com.pharmacy.pharmacy_sell_server.dto.request.WriteOffRequest;
import com.pharmacy.pharmacy_sell_server.exception.BusinessException;
import com.pharmacy.pharmacy_sell_server.model.Batch;
import com.pharmacy.pharmacy_sell_server.model.User;
import com.pharmacy.pharmacy_sell_server.model.WriteOff;
import com.pharmacy.pharmacy_sell_server.repository.BatchRepository;
import com.pharmacy.pharmacy_sell_server.repository.BatchRepository.StockRow;
import com.pharmacy.pharmacy_sell_server.repository.MedicineRepository;
import com.pharmacy.pharmacy_sell_server.repository.WriteOffRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StockService {

    private final MedicineRepository medicineRepo;
    private final BatchRepository batchRepo;
    private final WriteOffRepository writeOffRepo;

    @Transactional(readOnly = true)
    public List<MedicineStockResponse> stockByMedicine() {
        Map<Long, Long> stock = batchRepo.stockByMedicine().stream()
                .collect(Collectors.toMap(StockRow::getMedicineId, StockRow::getTotal));
        return medicineRepo.findByArchivedFalseOrderByTradeName().stream()
                .map(m -> new MedicineStockResponse(m.getId(), m.getTradeName(),
                        stock.getOrDefault(m.getId(), 0L), m.getMinStock()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> batchesOf(Long medicineId) {
        return batchRepo.findInStock(medicineId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> expired() {
        return batchRepo.findExpired(LocalDate.now()).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> expiring(int days) {
        LocalDate now = LocalDate.now();
        return batchRepo.findExpiringBetween(now, now.plusDays(days)).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<MedicineStockResponse> belowMinimum() {
        return stockByMedicine().stream()
                .filter(r -> r.stock() < r.minStock())
                .toList();
    }

    @Transactional
    public void writeOff(WriteOffRequest req, User user) {
        Batch batch = batchRepo.findById(req.batchId())
                .orElseThrow(() -> BusinessException.notFound("Партия не найдена"));
        if(req.quantity() > batch.getQtyLeft()) throw BusinessException.badRequest("В партии осталось только " + batch.getQtyLeft());
        batch.setQtyLeft(batch.getQtyLeft() - req.quantity());

        WriteOff w = new WriteOff();
        w.setBatch(batch);
        w.setUser(user);
        w.setQuantity(req.quantity());
        w.setReason(req.reason());
        w.setWriteOffTime(LocalDateTime.now());
        writeOffRepo.save(w);
    }

    private BatchResponse toResponse(Batch b) {
        return new BatchResponse(b.getId(), b.getMedicine().getId(), b.getMedicine().getTradeName(),
                b.getSeries(), b.getExpiryDate(), b.getQtyLeft());
    }
}
