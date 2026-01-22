package com.glowlab.backend.dto.response;

import lombok.Data;
import java.util.List;
import java.util.UUID;

@Data
public class QuizQuestionResponse {
    private UUID id;
    private String content;
    private String questionType;
    private List<QuizAnswerDTO> answers;

    @Data
    public static class QuizAnswerDTO {
        private UUID id;
        private String content;
    }
}