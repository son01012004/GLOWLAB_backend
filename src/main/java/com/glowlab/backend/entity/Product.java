package com.glowlab.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false)
    private String name;

    private String brand;
    private BigDecimal price;
    
    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "rating_avg")
    private Double ratingAvg;

    @Column(name = "is_active")
    private Boolean isActive;
    
    @Column(name = "image_url") // Giả sử có 1 ảnh đại diện chính
    private String imageUrl;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "skin_type")
    private String skinType;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isActive == null) isActive = true;
    }
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "product_ingredients", // 👈 Khớp với tên bảng trung gian của bạn
        joinColumns = @JoinColumn(name = "product_id"),
        inverseJoinColumns = @JoinColumn(name = "ingredient_id")
    )
    private java.util.Set<Ingredient> ingredients = new java.util.HashSet<>();
}