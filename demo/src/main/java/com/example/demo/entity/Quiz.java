package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Persistent JPA entity representing an assessment authored by a creator.
 */
@Entity
@Table(name = "quizzes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Quiz {

    /** Auto-generated primary key identifier. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Human-readable title displayed in catalogs and exam headers. */
    @Column(nullable = false)
    private String title;

    /** Time limit allowed to complete the quiz, measured in minutes. */
    @Column(nullable = false)
    private int duration;

    /** Current administrative moderation status controlling exam visibility. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Status status = Status.PENDING;

    /** Authoring user who created and owns this assessment. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    /** Ordered collection of multiple-choice questions belonging to this quiz. */
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Question> questions = new ArrayList<>();

    /** Participant submission records associated with this quiz. */
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Result> results = new ArrayList<>();

    /**
     * Moderation workflow states for a quiz.
     */
    public enum Status {
        /** Awaiting administrator review before publication. */
        PENDING,
        /** Approved and visible in the participant Exam Hall. */
        APPROVED,
        /** Declined by an administrator and hidden from participants. */
        REJECTED
    }
}
