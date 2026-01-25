package com.glowlab.backend.dto.request;
import lombok.Data;
import java.util.UUID;

@Data
public class ReviewRequest {
    private UUID productId;
    private int rating; // 1-5
    private String comment;
}