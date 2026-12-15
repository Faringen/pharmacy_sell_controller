package com.pharmacy.pharmacy_sell_server.controller;

import com.pharmacy.pharmacy_sell_server.dto.request.ReturnRequest;
import com.pharmacy.pharmacy_sell_server.dto.request.SaleRequest;
import com.pharmacy.pharmacy_sell_server.dto.response.SaleResponse;
import com.pharmacy.pharmacy_sell_server.model.User;
import com.pharmacy.pharmacy_sell_server.service.SaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController{
    private final SaleService saleService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse create(@Valid @RequestBody SaleRequest rq, @AuthenticationPrincipal User user){
        return saleService.create(rq, user);
    }

    @GetMapping
    public List<SaleResponse> byDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate date){
        return saleService.findByDate(date);
    }

    @GetMapping("/{id}")
    public SaleResponse get(@PathVariable Long id){
        return saleService.get(id);
    }

    @PostMapping("/returns")
    @ResponseStatus(HttpStatus.CREATED)
    public void registerReturns(@Valid @RequestBody ReturnRequest req, @AuthenticationPrincipal User user){
        saleService.registerReturn(req, user);
    }
}
