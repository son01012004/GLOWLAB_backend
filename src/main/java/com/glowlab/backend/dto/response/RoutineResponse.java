package com.glowlab.backend.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class RoutineResponse {
    private String userSkinType;
    private List<RoutineStep> steps;

    @Data
    @Builder
    public static class RoutineStep {
        private String stepName; // Cleanser, Toner, Moisturizer
        private ProductInfo product;
    }

    @Data
    @Builder
    public static class ProductInfo {
        private UUID id;
        private String name;
        private String brand;
        private BigDecimal price;
        private Double matchScore;
        private String imageUrl;
    }
}