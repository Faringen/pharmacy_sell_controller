package com.pharmacy.pharmacy_sell_server.controller;

import com.pharmacy.pharmacy_sell_server.dto.request.ReceiptRequest;
import com.pharmacy.pharmacy_sell_server.dto.response.ReceiptResponse;
import com.pharmacy.pharmacy_sell_server.model.User;
import com.pharmacy.pharmacy_sell_server.service.ReceiptService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/receipts")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ReceiptController {

    private final ReceiptService receiptService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReceiptResponse create(@Valid @RequestBody ReceiptRequest req,
                                  @AuthenticationPrincipal User user){
        return receiptService.create(req, user);
    }

    @GetMapping
    public List<ReceiptResponse> list(){
        return receiptService.findAll();
    }
}
