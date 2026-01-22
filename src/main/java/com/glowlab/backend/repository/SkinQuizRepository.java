package com.glowlab.backend.repository;

import com.glowlab.backend.entity.SkinQuiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SkinQuizRepository extends JpaRepository<SkinQuiz, UUID> {
    // Lấy bài Quiz đang active để hiển thị cho User
    Optional<SkinQuiz> findByIsActiveTrue();
}