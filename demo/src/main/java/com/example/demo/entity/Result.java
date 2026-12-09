package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Persistent JPA entity capturing a participant's graded quiz attempt.
 */
@Entity
@Table(name = "results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Result {

    /** Auto-generated primary key identifier. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Participant who submitted the exam attempt. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant_id", nullable = false)
    private User participant;

    /** Quiz that was attempted. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    /** Number of correctly answered questions. */
    @Column(nullable = false)
    private int score;

    /** Total number of questions evaluated in the quiz. */
    @Column(nullable = false)
    private int totalQuestions;

    /** Timestamp recording when the submission was graded. */
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime takenAt = LocalDateTime.now();
}
