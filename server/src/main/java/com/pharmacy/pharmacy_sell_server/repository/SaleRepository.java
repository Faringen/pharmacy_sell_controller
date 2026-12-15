package com.pharmacy.pharmacy_sell_server.repository;

import com.pharmacy.pharmacy_sell_server.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    @Query("select s from Sale s where s.saleDateTime >= :form and s.saleDateTime < :to order by s.saleDateTime desc")
    List<Sale> findBetween(@Param("from")LocalDateTime from, @Param("to") LocalDateTime to);
}