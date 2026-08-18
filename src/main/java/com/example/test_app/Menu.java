package com.example.test_app;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Entity
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // メニュー名 (例: 餃子)

    @Column(columnDefinition = "TEXT")
    private String instructions; // 作り方（長文OK）

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MenuDetail> details = new ArrayList<>();

    public Menu() {}

    public Menu(String name) {
        this.name = name;
    }

    // 合計金額の自動計算
    public int getTotalPrice() {
        return details.stream().mapToInt(MenuDetail::getSubtotal).sum();
    }

    // Gemini共有用テキストの生成
    public String getGeminiText() {
        String ingredientsText = details.stream()
                .map(d -> d.getIngredient().getName() + " " + d.getAmount() + d.getIngredient().getUnit())
                .collect(Collectors.joining("、"));

        String text = name + "（約" + getTotalPrice() + "円）：" + ingredientsText;
        if (instructions != null && !instructions.isEmpty()) {
            text += " / 作り方: " + instructions;
        }
        return text;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public List<MenuDetail> getDetails() { return details; }
    public void setDetails(List<MenuDetail> details) { this.details = details; }
}