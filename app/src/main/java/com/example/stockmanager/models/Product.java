package com.example.stockmanager.models;

import java.util.Date;

public class Product {
    private long id;
    private String name;
    private String category;
    private int quantity;
    private double price;
    private String imagePath;
    private Date createdAt;
    private Date updatedAt;

    public Product() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    public Product(String name, String category, int quantity, double price, String imagePath) {
        this();
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.imagePath = imagePath;
    }

    // Getters
    public long getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public String getImagePath() { return imagePath; }
    public Date getCreatedAt() { return createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    // Setters
    public void setId(long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setPrice(double price) { this.price = price; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public boolean isLowStock() {
        return quantity <= 5;
    }
}
