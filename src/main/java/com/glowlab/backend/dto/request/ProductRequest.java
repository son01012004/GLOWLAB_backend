package com.glowlab.backend.dto.request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductRequest {
    private String name;
    private String brand;
    private BigDecimal price;
    private String description;
    private String skinType; // Quan trọng: "Oily", "Dry", "Normal"
    private String imageUrl;
}