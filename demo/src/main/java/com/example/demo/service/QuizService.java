package com.example.demo.service;

import com.example.demo.entity.Question;
import com.example.demo.entity.Quiz;
import com.example.demo.entity.Result;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.QuestionRepository;
import com.example.demo.repository.QuizRepository;
import com.example.demo.repository.ResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Core business service governing quiz authoring, moderation workflows,
 * question management, and participant exam grading.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final ResultRepository resultRepository;
    private final QuizAnalyticsService quizAnalyticsService;

    /**
     * Creates a new quiz in {@link Quiz.Status#PENDING} moderation status.
     *
     * @param quiz    transient quiz entity
     * @param creator authoring user
     * @return persisted quiz
     */
    @Transactional
    public Quiz createQuiz(Quiz quiz, User creator) {
        quiz.setCreator(creator);
        quiz.setStatus(Quiz.Status.PENDING);
        if (quiz.getDuration() < 1) {
            quiz.setDuration(15);
        }
        return quizRepository.save(quiz);
    }

    /**
     * Appends a multiple-choice question to an existing quiz.
     *
     * @param quizId   parent quiz identifier
     * @param question transient question entity
     * @return persisted question
     */
    @Transactional
    public Question addQuestion(Long quizId, Question question) {
        Quiz quiz = getQuizByIdOrThrow(quizId);
        question.setQuiz(quiz);
        return questionRepository.save(question);
    }

    /**
     * Retrieves all quizzes authored by a specific creator.
     *
     * @param creator authoring user
     * @return list of authored quizzes
     */
    public List<Quiz> getQuizzesByCreator(User creator) {
        return quizRepository.findByCreator(creator);
    }

    /**
     * Lists all published ({@link Quiz.Status#APPROVED}) quizzes for the Exam Hall.
     *
     * @return list of approved quizzes
     */
    public List<Quiz> getApprovedQuizzes() {
        return quizRepository.findByStatus(Quiz.Status.APPROVED);
    }

    /**
     * Lists every quiz across all creators and moderation statuses.
     *
     * @return full quiz catalog
     */
    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }

    /**
     * Finds a quiz by primary key.
     *
     * @param id quiz identifier
     * @return optional quiz
     */
    public Optional<Quiz> getQuizById(Long id) {
        return quizRepository.findById(id);
    }

    /**
     * Loads a quiz by ID or throws {@link ResourceNotFoundException}.
     *
     * @param id quiz identifier
     * @return resolved quiz entity
     */
    public Quiz getQuizByIdOrThrow(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with ID: " + id));
    }

    /**
     * Loads a quiz and enforces that the actor is either its creator or an administrator.
     *
     * @param quizId target quiz identifier
     * @param actor  authenticated user requesting access
     * @return authorized quiz entity
     */
    public Quiz getAuthorizedQuizForCreator(Long quizId, User actor) {
        Quiz quiz = getQuizByIdOrThrow(quizId);
        if (actor.getRole() != Role.ADMIN && !quiz.getCreator().getId().equals(actor.getId())) {
            throw new AccessDeniedException("You do not have permission to modify this quiz.");
        }
        return quiz;
    }

    /**
     * Approves and publishes a quiz for participant attempts.
     *
     * @param id target quiz identifier
     */
    @Transactional
    public void approveQuiz(Long id) {
        Quiz quiz = getQuizByIdOrThrow(id);
        quiz.setStatus(Quiz.Status.APPROVED);
        quizRepository.save(quiz);
    }

    /**
     * Rejects a submitted quiz, preventing publication in the Exam Hall.
     *
     * @param id target quiz identifier
     */
    @Transactional
    public void rejectQuiz(Long id) {
        Quiz quiz = getQuizByIdOrThrow(id);
        quiz.setStatus(Quiz.Status.REJECTED);
        quizRepository.save(quiz);
    }

    /**
     * Grades a participant's submitted answers, persists the {@link Result},
     * and dispatches asynchronous analytics computation.
     *
     * @param quiz        quiz being attempted
     * @param participant submitting participant
     * @param answers     ordered list of selected option letters matching {@code quiz.getQuestions()}
     * @return persisted graded result
     */
    @Transactional
    public Result submitQuiz(Quiz quiz, User participant, List<String> answers) {
        List<Question> questions = quiz.getQuestions();
        int score = 0;

        for (int i = 0; i < questions.size(); i++) {
            if (i < answers.size() && answers.get(i) != null) {
                if (answers.get(i).equalsIgnoreCase(questions.get(i).getCorrectoption())) {
                    score++;
                }
            }
        }

        Result result = Result.builder()
                .participant(participant)
                .quiz(quiz)
                .score(score)
                .totalQuestions(questions.size())
                .build();

        Result savedResult = resultRepository.save(result);

        // Dispatch background analytics calculation without blocking the HTTP response
        quizAnalyticsService.recordAttemptAnalytics(quiz.getId(), participant.getId(), score, questions.size());

        return savedResult;
    }

    /**
     * Retrieves a participant's exam attempt history ordered newest-first.
     *
     * @param participant participant user entity
     * @return ordered list of attempt results
     */
    public List<Result> getResultsByParticipant(User participant) {
        return resultRepository.findByParticipantOrderByTakenAtDesc(participant);
    }

    /**
     * Counts quizzes matching the given moderation status.
     *
     * @param status moderation status
     * @return count of quizzes
     */
    public long countQuizzesByStatus(Quiz.Status status) {
        return quizRepository.countByStatus(status);
    }

    /**
     * Returns total number of submitted exam attempts across the platform.
     *
     * @return total result count
     */
    public long countResults() {
        return resultRepository.count();
    }
}
