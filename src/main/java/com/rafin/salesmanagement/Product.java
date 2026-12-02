package com.rafin.salesmanagement;

import java.math.BigDecimal;

public class Product {
    private final int id;
    private final String name;
    private final String category;
    private final BigDecimal price;
    private final int quantity;

    public Product(int id, String name, String category, BigDecimal price, int quantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public int getQuantity() { return quantity; }
}
