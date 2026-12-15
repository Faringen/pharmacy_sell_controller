package com.pharmacy.pharmacy_sell_server.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "medicines")
public class Medicine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String tradeName;

    private String innName;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    private String dosageForm;
    private String dosage;
    private String manufacturer;

    @Column(nullable = false, unique = true)
    private String barcode;

    @PositiveOrZero
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "is_prescription", nullable = false)
    private boolean prescription;
    
    @PositiveOrZero
    @Column(nullable = false)
    private int minStock;

    @Column(name = "is_archived", nullable = false)
    private boolean archived = false;
}
