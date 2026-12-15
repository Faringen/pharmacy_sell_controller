package com.pharmacy.pharmacy_sell_server.repository;

import com.pharmacy.pharmacy_sell_server.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    boolean existsByBarcode(String barcode);
    boolean existsByBarcodeAndIdNot(String barcode, Long id);
    List<Medicine> findByArchivedFalseOrderByTradeName();

    @Query("""
           SELECT m FROM Medicine m
           WHERE m.archived = false
             AND (LOWER(m.tradeName) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(m.innName)   LIKE LOWER(CONCAT('%', :q, '%'))
               OR m.barcode = :q)
           ORDER BY m.tradeName
           """)
    List<Medicine> searchByText(@Param("q") String q);
}