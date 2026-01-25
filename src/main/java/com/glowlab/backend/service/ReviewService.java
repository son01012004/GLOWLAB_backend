package com.glowlab.backend.service;

import com.glowlab.backend.dto.request.ReviewRequest;
import com.glowlab.backend.entity.*;
import com.glowlab.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // Helper lấy User hiện tại
    private User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
    }

    @Transactional
    public void addReview(ReviewRequest request) {
        User user = getCurrentUser();
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // 1. Lưu Review
        Review review = Review.builder()
                .user(user)
                .product(product)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();
        reviewRepository.save(review);

        // 2. Tính lại điểm trung bình (RatingAvg) cho sản phẩm
        List<Review> reviews = reviewRepository.findByProductId(request.getProductId());
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);

        product.setRatingAvg(avg);
        productRepository.save(product);
    }
}