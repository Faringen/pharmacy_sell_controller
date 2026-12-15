package com.pharmacy.pharmacy_sell_server.repository;

import com.pharmacy.pharmacy_sell_server.model.Suppliers;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SuppliersRepository extends JpaRepository<Suppliers, Long> {
}