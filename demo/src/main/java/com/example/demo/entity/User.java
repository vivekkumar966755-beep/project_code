package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Persistent JPA entity representing a registered user on the Apex Quiz platform.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    /** Auto-generated primary key identifier. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Display name of the user. */
    @Column(nullable = false)
    private String name;

    /** Unique email address used as the login username. */
    @Column(nullable = false, unique = true)
    private String email;

    /** BCrypt-hashed password credential. */
    @Column(nullable = false)
    private String password;

    /** Assigned authorization role governing platform permissions. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /** Quizzes authored by this user (applicable for CREATOR and ADMIN roles). */
    @OneToMany(mappedBy = "creator", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Quiz> createdQuizzes = new ArrayList<>();

    /** Historical exam results recorded for this user. */
    @OneToMany(mappedBy = "participant", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Result> results = new ArrayList<>();
}
