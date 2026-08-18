package com.example.test_app;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Double baseQuantity;
    private String unit;
    private Integer price;

    // ★追加：冷蔵庫の現在の在庫量
    private Double currentStock = 0.0;

    public Ingredient() {}

    public Ingredient(String name, Double baseQuantity, String unit, Integer price) {
        this.name = name;
        this.baseQuantity = baseQuantity;
        this.unit = unit;
        this.price = price;
        this.currentStock = 0.0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getBaseQuantity() { return baseQuantity; }
    public void setBaseQuantity(Double baseQuantity) { this.baseQuantity = baseQuantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }

    public Double getCurrentStock() { return currentStock; }
    public void setCurrentStock(Double currentStock) { this.currentStock = currentStock; }
}