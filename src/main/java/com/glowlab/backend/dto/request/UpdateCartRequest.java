package com.glowlab.backend.dto.request;

import lombok.Data;
import java.util.UUID;

@Data
public class UpdateCartRequest {
    private UUID productId;
    private Integer quantity;
}