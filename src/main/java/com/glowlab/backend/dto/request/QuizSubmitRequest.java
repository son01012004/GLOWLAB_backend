package com.glowlab.backend.dto.request;

import lombok.Data;
import java.util.List;
import java.util.UUID;

@Data
public class QuizSubmitRequest {
    // List các Answer ID mà User đã chọn
    private List<UUID> answerIds;
}