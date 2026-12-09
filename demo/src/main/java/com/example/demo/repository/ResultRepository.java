package com.example.demo.repository;

import com.example.demo.entity.Quiz;
import com.example.demo.entity.Result;
import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Result} attempt transcripts.
 */
@Repository
public interface ResultRepository extends JpaRepository<Result, Long> {

    /**
     * Retrieves a participant's exam history ordered from newest attempt to oldest.
     *
     * @param participant participant user entity
     * @return ordered list of attempt results
     */
    List<Result> findByParticipantOrderByTakenAtDesc(User participant);

    /**
     * Retrieves all participant results recorded for a specific quiz.
     *
     * @param quiz target quiz entity
     * @return list of attempt results
     */
    List<Result> findByQuiz(Quiz quiz);
}
