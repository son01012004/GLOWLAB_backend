package com.glowlab.backend.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class UserResponse {
    private UUID id;
    private String email;
    private String role;
    private LocalDateTime createdAt;
    // Có thể thêm skinType của user nếu muốn soi
}