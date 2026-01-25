package com.glowlab.backend.repository;

import com.glowlab.backend.entity.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, UUID> {
    // Tìm xem chất này đã có trong từ điển chưa
    boolean existsByName(String name);
}