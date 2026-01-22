package com.glowlab.backend.controller;

import com.glowlab.backend.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/routines")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/recommendation")
    public ResponseEntity<?> getRoutineRecommendation() {
        return ResponseEntity.ok(recommendationService.generateRoutine());
    }
}