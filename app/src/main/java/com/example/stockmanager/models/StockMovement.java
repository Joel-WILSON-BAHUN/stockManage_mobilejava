package com.example.stockmanager.models;

import java.util.Date;

public class StockMovement {
    public enum MovementType {
        ENTRY, EXIT
    }

    private long id;
    private long productId;
    private MovementType type;
    private int quantity;
    private String description;
    private Date createdAt;

    public StockMovement() {
        this.createdAt = new Date();
    }

    public StockMovement(long productId, MovementType type, int quantity, String description) {
        this();
        this.productId = productId;
        this.type = type;
        this.quantity = quantity;
        this.description = description;
    }

    // Getters
    public long getId() { return id; }
    public long getProductId() { return productId; }
    public MovementType getType() { return type; }
    public int getQuantity() { return quantity; }
    public String getDescription() { return description; }
    public Date getCreatedAt() { return createdAt; }

    // Setters
    public void setId(long id) { this.id = id; }
    public void setProductId(long productId) { this.productId = productId; }
    public void setType(MovementType type) { this.type = type; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setDescription(String description) { this.description = description; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

}
