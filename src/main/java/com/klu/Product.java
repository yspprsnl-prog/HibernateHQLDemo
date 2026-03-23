package com.klu;

import javax.persistence.*;

@Entity
@Table(name="product")
public class Product {

    @Id
    private int productId;
    private String name;
    private String description;
    private double price;
    private int quantity;

    public Product() {}

    public Product(int productId, String name, String description, double price, int quantity) {
        this.productId = productId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
    }

    // Getters
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getDescription() { return description; }
}