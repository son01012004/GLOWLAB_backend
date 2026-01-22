package com.glowlab.backend.repository;

import com.glowlab.backend.entity.SkinProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SkinProfileRepository extends JpaRepository<SkinProfile, UUID> {
    Optional<SkinProfile> findByUserId(UUID userId);
}