package com.pharmacy.pharmacy_sell_server.repository;

import com.pharmacy.pharmacy_sell_server.model.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BatchRepository extends JpaRepository<Batch, Long> {
    interface StockRow{
        Long getMedicineId();
        Long getTotal();
    }
    boolean existsByMedicineId(Long medicineId);

    @Query("""
           SELECT b FROM Batch b
           WHERE b.medicine.id = :medicineId AND b.qtyLeft > 0 AND b.expiryDate >= :today
           ORDER BY b.expiryDate ASC
           """)
    List<Batch> findAvailable(@Param("medicineId") Long medicineId, @Param("today") LocalDate today);

    @Query("""
            SELECT b FROM Batch b
            WHERE b.medicine.id = :id
            AND b.qtyLeft > 0
            ORDER BY b.expiryDate
            """)
    List<Batch> findInStock(@Param("id") Long id);

    @Query("SELECT b FROM Batch b WHERE b.qtyLeft > 0 AND b.expiryDate < :today ORDER BY b.expiryDate")
    List<Batch> findExpired(@Param("today") LocalDate today);

    @Query("""
           SELECT b FROM Batch b
           WHERE b.qtyLeft > 0 AND b.expiryDate >= :from AND b.expiryDate <= :to
           ORDER BY b.expiryDate
           """)
    List<Batch> findExpiringBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("""
           SELECT b.medicine.id AS medicineId, COALESCE(SUM(b.qtyLeft), 0) AS total
           FROM Batch b GROUP BY b.medicine.id
           """)
    List<StockRow> stockByMedicine();
}