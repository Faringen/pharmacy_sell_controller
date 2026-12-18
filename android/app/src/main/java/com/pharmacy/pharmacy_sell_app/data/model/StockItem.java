package com.pharmacy.pharmacy_sell_app.data.model;

public class StockItem {
    public long id;
    public String tradeName;
    public int stock;
    public int minStock;

    public boolean isLow() { return stock < minStock; }
}
