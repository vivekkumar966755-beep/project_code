package com.example.demo.repository;

import com.example.demo.entity.Quiz;
import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Quiz} persistence and moderation queries.
 */
@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    /**
     * Retrieves all quizzes authored by a specific creator.
     *
     * @param creator authoring user entity
     * @return list of quizzes owned by the creator
     */
    List<Quiz> findByCreator(User creator);

    /**
     * Retrieves all quizzes matching a moderation status.
     *
     * @param status target moderation status
     * @return list of matching quizzes
     */
    List<Quiz> findByStatus(Quiz.Status status);

    /**
     * Counts quizzes currently in a given moderation status.
     *
     * @param status target moderation status
     * @return number of quizzes with that status
     */
    long countByStatus(Quiz.Status status);
}
