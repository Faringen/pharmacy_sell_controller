package com.pharmacy.pharmacy_sell_server.controller;

import com.pharmacy.pharmacy_sell_server.model.Medicine;
import com.pharmacy.pharmacy_sell_server.service.MedicineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
public class MedicineController {
    private final MedicineService medicineService;

    @GetMapping
    public List<Medicine> search(@RequestParam(required = false) String q,
                                 @RequestParam(required = false) Long categoryId,
                                 @RequestParam(required = false) Boolean inStock){
        return medicineService.search(q, categoryId, inStock);
    }

    @GetMapping("/{id}")
    public Medicine get(@PathVariable Long id){
        return medicineService.get(id);
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Medicine create(@Valid @RequestBody Medicine medicine){
        return medicineService.create(medicine);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Medicine update(@PathVariable Long id, @Valid @RequestBody Medicine medicine){
        return medicineService.update(id, medicine);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id){
        medicineService.deleteOrArchive(id);
    }
}
