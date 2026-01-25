package com.glowlab.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "ingredient_dictionary") // 👈 Khớp với ảnh của bạn
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ingredient {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String name;

    private String description;
    
    @Column(name = "function_tag") // 👈 Map với cột function_tag trong ảnh
    private String functionTag;
    
    @Column(name = "risk_level")   // 👈 Map với cột risk_level trong ảnh
    private String riskLevel;
}