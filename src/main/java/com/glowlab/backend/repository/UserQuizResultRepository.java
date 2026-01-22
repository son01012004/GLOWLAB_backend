package com.glowlab.backend.repository;

import com.glowlab.backend.entity.UserQuizResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface UserQuizResultRepository extends JpaRepository<UserQuizResult, UUID> {
    // Xóa kết quả cũ của User khi làm lại Quiz
    void deleteByUserId(UUID userId);
}