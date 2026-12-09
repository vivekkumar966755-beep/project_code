package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Persistent JPA entity representing a four-option multiple-choice question.
 */
@Entity
@Table(name = "questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {

    /** Auto-generated primary key identifier. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Prompt text presented to the participant. */
    @Column(nullable = false, length = 1000)
    private String questionText;

    /** Choice A text. */
    @Column(nullable = false)
    private String optionA;

    /** Choice B text. */
    @Column(nullable = false)
    private String optionB;

    /** Choice C text. */
    @Column(nullable = false)
    private String optionC;

    /** Choice D text. */
    @Column(nullable = false)
    private String optionD;

    /** Correct option letter ("A", "B", "C", or "D"). */
    @Column(nullable = false)
    private String correctoption;

    /** Parent quiz to which this question belongs. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;
}
