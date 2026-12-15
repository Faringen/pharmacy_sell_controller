package com.pharmacy.pharmacy_sell_server.service;

import com.pharmacy.pharmacy_sell_server.dto.request.ReceiptItemRequest;
import com.pharmacy.pharmacy_sell_server.dto.request.ReceiptRequest;
import com.pharmacy.pharmacy_sell_server.dto.response.ReceiptResponse;
import com.pharmacy.pharmacy_sell_server.exception.BusinessException;
import com.pharmacy.pharmacy_sell_server.model.*;
import com.pharmacy.pharmacy_sell_server.repository.MedicineRepository;
import com.pharmacy.pharmacy_sell_server.repository.ReceiptRepository;
import com.pharmacy.pharmacy_sell_server.repository.SuppliersRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReceiptService {

    private final ReceiptRepository receiptRepo;
    private final SuppliersRepository suppliersRepo;
    private final MedicineRepository medicineRepo;

    @Transactional
    public ReceiptResponse create(ReceiptRequest req, User user) {
        Suppliers supplier = suppliersRepo.findById(req.supplierId()).orElseThrow(() -> BusinessException.notFound("Поставщик не найден"));

        Receipt receipt = new Receipt();
        receipt.setSupplier(supplier);
        receipt.setUser(user);
        receipt.setDocDate(req.docDate());
        receipt.setDocNumber(req.docNumber());

        for (ReceiptItemRequest item : req.items()){
            Medicine medicine = medicineRepo.findById(item.medicineId()).orElseThrow(() -> BusinessException.notFound("Препарат не найден: id" + item.medicineId()));
            if (medicine.isArchived()) throw BusinessException.badRequest("Препарат в архиве: " + medicine.getTradeName());

            Batch batch = new Batch();
            batch.setReceipt(receipt);
            batch.setMedicine(medicine);
            batch.setSeries(item.series());
            batch.setExpiryDate(item.expiryDate());
            batch.setPurchasePrice(item.purchasePrice());
            batch.setQtyReceived(item.quantity());
            batch.setQtyLeft(item.quantity());

            receipt.getBatches().add(batch);
        }
        return toResponse(receiptRepo.save(receipt));
    }

    @Transactional(readOnly = true)
    public List<ReceiptResponse> findAll() {
        return receiptRepo.findAllByOrderByDocDateDesc().stream().map(this::toResponse).toList();
    }

    private ReceiptResponse toResponse(Receipt r) {
        return new ReceiptResponse(r.getId(), r.getSupplier().getName(),r.getDocNumber(), r.getDocDate(), r.getBatches().size());
    }


}
