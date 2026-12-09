package com.example.demo.controller;

import com.example.demo.entity.Quiz;
import com.example.demo.entity.Result;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.service.QuizService;
import com.example.demo.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Participant controller handling the Exam Hall catalog, timed exam sessions,
 * answer submission grading, and historical attempt transcripts.
 */
@Controller
@RequiredArgsConstructor
public class ParticipantController {

    private static final String SESSION_ACTIVE_QUIZ_ID = "ACTIVE_QUIZ_ID";
    private static final String SESSION_QUIZ_START_TIME = "QUIZ_START_TIME";

    private final QuizService quizService;
    private final UserService userService;

    /**
     * Lists all approved quizzes currently open in the Exam Hall.
     *
     * @param model MVC view model
     * @return Thymeleaf view name {@code participant/quiz-list}
     */
    @GetMapping("/quizzes")
    public String listQuizzes(Model model) {
        model.addAttribute("quizzes", quizService.getApprovedQuizzes());
        return "participant/quiz-list";
    }

    /**
     * Opens the timed exam room for an approved quiz and records active session tracking attributes.
     *
     * @param id      quiz identifier
     * @param model   MVC view model
     * @param session active HTTP session
     * @return Thymeleaf view name {@code participant/take-quiz}, or redirect if unavailable
     */
    @GetMapping("/quizzes/{id}/take")
    public String takeQuiz(@PathVariable Long id, Model model, HttpSession session) {
        Quiz quiz = quizService.getQuizByIdOrThrow(id);
        if (quiz.getStatus() != Quiz.Status.APPROVED || quiz.getQuestions().isEmpty()) {
            return "redirect:/quizzes";
        }

        // Track active exam session state in HttpSession
        session.setAttribute(SESSION_ACTIVE_QUIZ_ID, id);
        session.setAttribute(SESSION_QUIZ_START_TIME, System.currentTimeMillis());

        model.addAttribute("quiz", quiz);
        return "participant/take-quiz";
    }

    /**
     * Evaluates submitted radio-button selections, clears session exam markers,
     * persists the graded {@link Result}, and renders the scorecard.
     *
     * @param id        quiz identifier
     * @param params    form parameter map keyed by {@code question_<id>}
     * @param principal authenticated participant principal
     * @param session   active HTTP session
     * @param model     MVC view model
     * @return Thymeleaf view name {@code participant/quiz-result}
     */
    @PostMapping("/quizzes/{id}/submit")
    public String submitQuiz(@PathVariable Long id,
                             @RequestParam Map<String, String> params,
                             Principal principal,
                             HttpSession session,
                             Model model) {
        Quiz quiz = quizService.getQuizByIdOrThrow(id);
        if (quiz.getStatus() != Quiz.Status.APPROVED) {
            return "redirect:/quizzes";
        }

        User participant = resolveCurrentUser(principal);

        // Clear active session exam markers upon submission
        session.removeAttribute(SESSION_ACTIVE_QUIZ_ID);
        session.removeAttribute(SESSION_QUIZ_START_TIME);

        List<String> answers = new ArrayList<>();
        quiz.getQuestions().forEach(q -> {
            String answer = params.get("question_" + q.getId());
            answers.add(answer != null ? answer : "");
        });

        Result result = quizService.submitQuiz(quiz, participant, answers);
        model.addAttribute("quiz", quiz);
        model.addAttribute("score", result.getScore());
        model.addAttribute("totalQuestions", result.getTotalQuestions());
        return "participant/quiz-result";
    }

    /**
     * Renders the authenticated participant's historical exam attempt transcript.
     *
     * @param model     MVC view model
     * @param principal authenticated participant principal
     * @return Thymeleaf view name {@code participant/history}
     */
    @GetMapping("/participant/history")
    public String history(Model model, Principal principal) {
        User participant = resolveCurrentUser(principal);
        model.addAttribute("results", quizService.getResultsByParticipant(participant));
        return "participant/history";
    }

    private User resolveCurrentUser(Principal principal) {
        return userService.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found: " + principal.getName()));
    }
}
