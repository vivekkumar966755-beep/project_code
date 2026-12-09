package com.example.demo.repository;

import com.example.demo.entity.Question;
import com.example.demo.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Question} entities.
 */
@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    /**
     * Retrieves all questions belonging to a specific quiz.
     *
     * @param quiz parent quiz entity
     * @return list of questions for the quiz
     */
    List<Question> findByQuiz(Quiz quiz);
}
