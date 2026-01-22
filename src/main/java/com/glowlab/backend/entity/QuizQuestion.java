package com.glowlab.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "quiz_questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private SkinQuiz quiz;

    @Column(nullable = false)
    private String content;

    @Column(name = "question_type", nullable = false)
    private String questionType; // SINGLE_CHOICE, MULTIPLE_CHOICE

    // Quan hệ 1-N: Một câu hỏi có nhiều đáp án
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<QuizAnswer> answers;
}