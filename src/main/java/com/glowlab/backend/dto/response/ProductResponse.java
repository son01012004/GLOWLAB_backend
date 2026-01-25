package com.glowlab.backend.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.List;
@Data
@Builder
public class ProductResponse {
    private UUID id;
    private String name;
    private String brand;
    private BigDecimal price;
    private String description;
    private String categoryName;
    private String imageUrl;
    private Double ratingAvg;

    private List<IngredientDTO> ingredients; 

    @Data
    @Builder
    public static class IngredientDTO {
        private String name;
        private String functionTag;
        private String riskLevel;
    }
}