package com.glowlab.backend.controller;

import com.glowlab.backend.dto.request.QuizSubmitRequest;
import com.glowlab.backend.service.SkinQuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SkinQuizController {

    private final SkinQuizService skinQuizService;

    // 1. Lấy đề bài (Public hoặc Member đều được)
    @GetMapping("/skin-quiz/active")
    public ResponseEntity<?> getActiveQuiz() {
        return ResponseEntity.ok(skinQuizService.getActiveQuiz());
    }

    // 2. Nộp bài (Chỉ Member - Cần Token)
    @PostMapping("/skin-quiz/submit")
    public ResponseEntity<?> submitQuiz(@RequestBody QuizSubmitRequest request) {
        return ResponseEntity.ok(skinQuizService.submitQuiz(request));
    }

    // 3. Xem hồ sơ da (Chỉ Member - Cần Token)
    @GetMapping("/skin-profile")
    public ResponseEntity<?> getMyProfile() {
        return ResponseEntity.ok(skinQuizService.getMyProfile());
    }
}