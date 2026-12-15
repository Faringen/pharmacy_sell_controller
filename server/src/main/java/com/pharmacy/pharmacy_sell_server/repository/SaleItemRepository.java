package com.pharmacy.pharmacy_sell_server.repository;

import com.pharmacy.pharmacy_sell_server.model.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {
}