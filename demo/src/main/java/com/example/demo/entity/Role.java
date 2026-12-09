package com.example.demo.entity;

/**
 * Defines platform authorization roles used by Spring Security and user accounts.
 */
public enum Role {
    /** Full system administrator with user management and quiz moderation privileges. */
    ADMIN,
    /** Assessment author allowed to create quizzes and build question banks. */
    CREATOR,
    /** Standard learner allowed to sit published quizzes and inspect score transcripts. */
    PARTICIPANT
}
