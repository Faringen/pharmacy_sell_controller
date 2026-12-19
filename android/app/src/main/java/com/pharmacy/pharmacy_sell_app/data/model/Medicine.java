package com.pharmacy.pharmacy_sell_app.data.model;

import java.math.BigDecimal;

public class Medicine {
    public long id;
    public String tradeName, innName, dosageForm, dosage, manufacturer, barcode;
    public Category category;
    public BigDecimal price;
    public boolean prescription;
    public int minStock;
}