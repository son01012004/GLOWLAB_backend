package com.glowlab.backend.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class CartResponse {
    private UUID id;
    private BigDecimal totalEstimatedPrice; // Tổng tiền tạm tính
    private List<CartItemDTO> items;

    @Data
    @Builder
    public static class CartItemDTO {
        private UUID productId;
        private String productName;
        private String productImageUrl;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subTotal; // Thành tiền (Gia * SL)
    }
}