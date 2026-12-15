package com.pharmacy.pharmacy_sell_server.controller;

import com.pharmacy.pharmacy_sell_server.dto.response.BatchResponse;
import com.pharmacy.pharmacy_sell_server.dto.response.MedicineStockResponse;
import com.pharmacy.pharmacy_sell_server.dto.request.WriteOffRequest;
import com.pharmacy.pharmacy_sell_server.model.User;
import com.pharmacy.pharmacy_sell_server.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockController {
    private final StockService stockService;

    @GetMapping
    public List<MedicineStockResponse> stock(){
        return stockService.stockByMedicine();
    }

    @GetMapping("/medicines/{medicineId}/batches")
    public List<BatchResponse> batches(@PathVariable Long medicineId){
        return stockService.batchesOf(medicineId);
    }

    @GetMapping("/expired")
    public List<BatchResponse> expired(){
        return stockService.expired();
    }

    @GetMapping("/expiring")
    public List<BatchResponse> expiring(@RequestParam(defaultValue = "90") int days){
        return stockService.expiring(days);
    }

    @GetMapping("/low")
    public List<MedicineStockResponse> low(){
        return stockService.belowMinimum();
    }

    @PostMapping("/write-offs")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public void writeOff(@Valid @RequestBody WriteOffRequest req, @AuthenticationPrincipal User user){
        stockService.writeOff(req, user);
    }
}
