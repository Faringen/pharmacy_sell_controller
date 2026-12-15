package com.pharmacy.pharmacy_sell_server.repository;

import com.pharmacy.pharmacy_sell_server.model.WriteOff;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WriteOffRepository extends JpaRepository<WriteOff, Long> {
}