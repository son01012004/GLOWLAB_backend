package com.glowlab.backend.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
public class SkinProfileResponse {
    private UUID id;
    private String skinType;    // Oily, Dry...
    private String sensitivity; // High, Low
    private String concern;     // Acne, Aging...
}