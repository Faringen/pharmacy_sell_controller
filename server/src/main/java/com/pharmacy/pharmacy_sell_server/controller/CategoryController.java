package com.pharmacy.pharmacy_sell_server.controller;

import com.pharmacy.pharmacy_sell_server.exception.BusinessException;
import com.pharmacy.pharmacy_sell_server.model.Category;
import com.pharmacy.pharmacy_sell_server.repository.CategoryRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryRepository categoryRepository;

    @GetMapping
    public List<Category> all(){
        return categoryRepository.findAll(Sort.by("name"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Category create(@Valid @RequestBody Category c){
        c.setId(null);
        return categoryRepository.save(c);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Category update(@PathVariable Long id, @Valid @RequestBody Category in){
        Category old = categoryRepository.findById(id).orElseThrow(() -> BusinessException.notFound("Категория не найдена"));
        old.setName(in.getName());
        return categoryRepository.save(old);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id){
        if(!categoryRepository.existsById(id)) throw BusinessException.notFound("Категория не найдена");
        categoryRepository.deleteById(id);
    }
}
