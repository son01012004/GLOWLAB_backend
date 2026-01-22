package com.glowlab.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "product_skin_scores")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductSkinScore {

    @EmbeddedId
    private ProductSkinScoreId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("productId") // Map với field productId trong Key
    @JoinColumn(name = "product_id")
    private Product product;

    // Field skinType nằm trong Key composite rồi, nhưng để dễ query ta dùng insertable=false
    @Column(name = "skin_type", insertable = false, updatable = false)
    private String skinType;

    private Double score;

    // Lớp định nghĩa khóa chính phức hợp
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductSkinScoreId implements Serializable {
        @Column(name = "product_id")
        private UUID productId;

        @Column(name = "skin_type")
        private String skinType; // Oily, Dry...
    }
}