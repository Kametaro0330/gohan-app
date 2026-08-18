package com.example.test_app;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class MenuDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Ingredient ingredient; // 使用する食材

    private Double amount; // 使用量 (例: 2)
    private String unit;   // レシピ固有の単位 (例: 大さじ, 枚, 個)

    public MenuDetail() {}

    public MenuDetail(Ingredient ingredient, Double amount, String unit) {
        this.ingredient = ingredient;
        this.amount = amount;
        this.unit = (unit != null && !unit.isEmpty()) ? unit : (ingredient != null ? ingredient.getUnit() : "");
    }

    // 小計の自動計算
    public int getSubtotal() {
        if (ingredient == null || ingredient.getBaseQuantity() == null || ingredient.getPrice() == null || amount == null || ingredient.getBaseQuantity() == 0) {
            return 0;
        }
        return (int) Math.round((amount / ingredient.getBaseQuantity()) * ingredient.getPrice());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Ingredient getIngredient() { return ingredient; }
    public void setIngredient(Ingredient ingredient) { this.ingredient = ingredient; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}