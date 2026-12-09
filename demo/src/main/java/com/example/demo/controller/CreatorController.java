package com.example.demo.controller;

import com.example.demo.entity.Question;
import com.example.demo.entity.Quiz;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.service.QuizService;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * Creator Studio controller managing assessment authoring, creator library listings,
 * and question bank construction under {@code /creator/**}.
 */
@Controller
@RequestMapping("/creator")
@RequiredArgsConstructor
public class CreatorController {

    private final QuizService quizService;
    private final UserService userService;

    /**
     * Displays the Creator Studio dashboard with counts of authored quizzes.
     *
     * @param model     MVC view model
     * @param principal authenticated user principal
     * @return Thymeleaf view name {@code creator/dashboard}
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        User creator = resolveCurrentUser(principal);
        List<Quiz> quizzes = quizService.getQuizzesByCreator(creator);

        model.addAttribute("quizCount", quizzes.size());
        model.addAttribute("pendingCount", quizzes.stream().filter(q -> q.getStatus() == Quiz.Status.PENDING).count());
        model.addAttribute("approvedCount", quizzes.stream().filter(q -> q.getStatus() == Quiz.Status.APPROVED).count());
        return "creator/dashboard";
    }

    /**
     * Displays all quizzes authored by the current creator.
     *
     * @param model     MVC view model
     * @param principal authenticated user principal
     * @return Thymeleaf view name {@code creator/my-quizzes}
     */
    @GetMapping({"/quizzes", "/my-quizzes"})
    public String myQuizzes(Model model, Principal principal) {
        User creator = resolveCurrentUser(principal);
        model.addAttribute("quizzes", quizService.getQuizzesByCreator(creator));
        return "creator/my-quizzes";
    }

    /**
     * Renders the new assessment authoring form.
     *
     * @param model MVC view model
     * @return Thymeleaf view name {@code creator/create-quiz}
     */
    @GetMapping("/quizzes/create")
    public String createQuizForm(Model model) {
        model.addAttribute("quiz", new Quiz());
        return "creator/create-quiz";
    }

    /**
     * Saves a newly authored quiz in {@code PENDING} status and navigates to question authoring.
     *
     * @param quiz      submitted quiz metadata
     * @param principal authenticated user principal
     * @return redirect to the question builder for the newly created quiz
     */
    @PostMapping("/quizzes/create")
    public String createQuiz(@ModelAttribute("quiz") Quiz quiz, Principal principal) {
        User creator = resolveCurrentUser(principal);
        Quiz savedQuiz = quizService.createQuiz(quiz, creator);
        return "redirect:/creator/quizzes/" + savedQuiz.getId() + "/add-questions";
    }

    /**
     * Renders the question bank builder for an authored quiz after verifying ownership.
     *
     * @param quizId    target quiz identifier
     * @param model     MVC view model
     * @param principal authenticated user principal
     * @return Thymeleaf view name {@code creator/add-question}
     */
    @GetMapping("/quizzes/{quizId}/add-questions")
    public String addQuestionForm(@PathVariable Long quizId, Model model, Principal principal) {
        User actor = resolveCurrentUser(principal);
        Quiz quiz = quizService.getAuthorizedQuizForCreator(quizId, actor);

        model.addAttribute("quiz", quiz);
        model.addAttribute("question", new Question());
        model.addAttribute("questions", quiz.getQuestions());
        return "creator/add-question";
    }

    /**
     * Appends a multiple-choice question to an authored quiz after verifying ownership.
     *
     * @param quizId    target quiz identifier
     * @param question  submitted question entity
     * @param principal authenticated user principal
     * @return redirect back to the quiz's question builder
     */
    @PostMapping("/quizzes/{quizId}/add-questions")
    public String addQuestion(@PathVariable Long quizId,
                              @ModelAttribute("question") Question question,
                              Principal principal) {
        User actor = resolveCurrentUser(principal);
        quizService.getAuthorizedQuizForCreator(quizId, actor);
        quizService.addQuestion(quizId, question);
        return "redirect:/creator/quizzes/" + quizId + "/add-questions";
    }

    private User resolveCurrentUser(Principal principal) {
        return userService.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found: " + principal.getName()));
    }
}
