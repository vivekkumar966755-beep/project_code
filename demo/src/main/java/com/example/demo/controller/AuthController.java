package com.example.demo.controller;

import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Handles user login and self-registration flows.
 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private final UserService userService;

    /**
     * Renders the login page.
     *
     * @return Thymeleaf view name {@code auth/login}
     */
    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    /**
     * Renders the registration page with a blank user form model.
     *
     * @param model MVC view model
     * @return Thymeleaf view name {@code auth/register}
     */
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    /**
     * Validates and registers a new Participant or Creator account.
     * Prevents privilege escalation by restricting self-registration away from {@link Role#ADMIN}.
     *
     * @param user  submitted registration form backing object
     * @param model MVC view model
     * @return redirect to {@code /login} on success, or {@code auth/register} with validation error
     */
    @PostMapping("/register")
    public String register(@ModelAttribute("user") User user, Model model) {
        if (user.getName() == null || user.getName().isBlank()
                || user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null || user.getPassword().length() < MIN_PASSWORD_LENGTH) {
            model.addAttribute("error", "Valid name, email, and a password of at least 6 characters are required.");
            return "auth/register";
        }

        String normalizedEmail = user.getEmail().trim().toLowerCase();
        if (userService.findByEmail(normalizedEmail).isPresent()) {
            model.addAttribute("error", "Email already registered!");
            return "auth/register";
        }

        // Enforce role boundary: self-registration may only create CREATOR or PARTICIPANT accounts
        if (user.getRole() != Role.CREATOR) {
            user.setRole(Role.PARTICIPANT);
        }

        userService.registerUser(user);
        return "redirect:/login";
    }
}
