package com.glowlab.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "skin_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkinProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "skin_type")
    private String skinType; // Oily, Dry, Combination, Normal

    private String sensitivity; // High, Low
    private String concern; // Acne, Aging...

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}