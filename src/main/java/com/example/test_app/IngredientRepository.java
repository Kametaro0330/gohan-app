package com.example.test_app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    // 食材名で既存データを検索する
    Optional<Ingredient> findByName(String name);
}