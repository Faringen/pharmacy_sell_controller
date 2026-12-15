package com.pharmacy.pharmacy_sell_server.controller;

import com.pharmacy.pharmacy_sell_server.dto.response.SaleResponse;
import com.pharmacy.pharmacy_sell_server.exception.BusinessException;
import com.pharmacy.pharmacy_sell_server.model.Category;
import com.pharmacy.pharmacy_sell_server.model.Suppliers;
import com.pharmacy.pharmacy_sell_server.repository.SuppliersRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierController {
    private final SuppliersRepository repo;

    @GetMapping
    public List<Suppliers> all(){
        return repo.findAll(Sort.by("name"));
    }


    @GetMapping("/{id}")
    public Suppliers get(@PathVariable Long id){
        return repo.findById(id).orElseThrow(() -> BusinessException.notFound("Поставщик не найден"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Suppliers create(@Valid @RequestBody Suppliers c){
        c.setId(null);
        return repo.save(c);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Suppliers update(@PathVariable Long id, @Valid @RequestBody Suppliers in){
        Suppliers s = get(id);
        s.setName(in.getName());
        s.setPhone(in.getPhone());
        s.setAddress(in.getAddress());
        s.setInn(in.getInn());

        return repo.save(s);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id){
        if(!repo.existsById(id)) throw BusinessException.notFound("Категория не найдена");
        repo.deleteById(id);
    }
}
