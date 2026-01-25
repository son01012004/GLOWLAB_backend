package com.glowlab.backend.repository;

import com.glowlab.backend.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {
    // Lấy tất cả review của 1 sản phẩm
    List<Review> findByProductId(UUID productId);
}