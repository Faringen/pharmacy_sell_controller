package com.pharmacy.pharmacy_sell_server.repository;

import com.pharmacy.pharmacy_sell_server.model.SaleReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SaleReturnRepository extends JpaRepository<SaleReturn, Long> {
    @Query("SELECT COALESCE(SUM(r.quantity), 0) FROM SaleReturn r WHERE r.saleItem.id = :itemId")
    long sumReturned(@Param("itemId") Long itemId);

    @Query("SELECT r FROM SaleReturn r WHERE r.returnDateTime >= :from AND r.returnDateTime < :to")
    List<SaleReturn> findBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}