package com.glowlab.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // Ai đánh giá?

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product; // Đánh giá sản phẩm nào?

    private int rating; // 1 đến 5 sao

    @Column(length = 2000)
    private String comment; // Nội dung

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}