package com.glowlab.backend.service;

import com.glowlab.backend.dto.response.RoutineResponse;
import com.glowlab.backend.entity.ProductSkinScore;
import com.glowlab.backend.entity.SkinProfile;
import com.glowlab.backend.entity.User;
import com.glowlab.backend.repository.ProductSkinScoreRepository;
import com.glowlab.backend.repository.SkinProfileRepository;
import com.glowlab.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final UserRepository userRepository;
    private final SkinProfileRepository skinProfileRepository;
    private final ProductSkinScoreRepository productSkinScoreRepository;

    public RoutineResponse generateRoutine() {
        // 1. Lấy User & Skin Profile
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        
        SkinProfile profile = skinProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("No skin profile found. Take the quiz first!"));

        String skinType = profile.getSkinType(); // VD: Oily

        // 2. Định nghĩa các bước Routine chuẩn (Basic Routine)
        String[] routineSteps = {"Cleanser", "Toner", "Moisturizer", "Sunscreen"};
        
        List<RoutineResponse.RoutineStep> steps = new ArrayList<>();

        // 3. Tìm sản phẩm tốt nhất (Top 1 Score) cho từng bước
        for (String categoryName : routineSteps) {
            List<ProductSkinScore> topProducts = productSkinScoreRepository
                    .findTopProductBySkinTypeAndCategory(skinType, categoryName);

            if (!topProducts.isEmpty()) {
                ProductSkinScore bestMatch = topProducts.get(0); // Lấy ông điểm cao nhất

                steps.add(RoutineResponse.RoutineStep.builder()
                        .stepName(categoryName)
                        .product(RoutineResponse.ProductInfo.builder()
                                .id(bestMatch.getProduct().getId())
                                .name(bestMatch.getProduct().getName())
                                .brand(bestMatch.getProduct().getBrand())
                                .price(bestMatch.getProduct().getPrice())
                                .imageUrl(bestMatch.getProduct().getImageUrl())
                                .matchScore(bestMatch.getScore())
                                .build())
                        .build());
            }
        }

        return RoutineResponse.builder()
                .userSkinType(skinType)
                .steps(steps)
                .build();
    }
}