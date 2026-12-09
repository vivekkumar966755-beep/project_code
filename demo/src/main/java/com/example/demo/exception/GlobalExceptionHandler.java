package com.example.demo.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Centralized MVC exception handler translating domain and runtime exceptions
 * into clean user-facing error views without exposing internal stack traces.
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles missing entity lookups.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(ResourceNotFoundException ex, Model model) {
        log.warn("Resource not found: {}", ex.getMessage());
        model.addAttribute("error", ex.getMessage());
        return "error";
    }

    /**
     * Handles unauthorized ownership or business-rule violations.
     */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class, AccessDeniedException.class})
    public String handleClientRuleException(RuntimeException ex, Model model) {
        log.warn("Request rejected: {}", ex.getMessage());
        model.addAttribute("error", ex.getMessage());
        return "error";
    }

    /**
     * Fallback handler for unexpected internal failures.
     */
    @ExceptionHandler(Exception.class)
    public String handleGeneralException(Exception ex, Model model) {
        log.error("Unhandled exception intercepted by GlobalExceptionHandler", ex);
        model.addAttribute("error", "An unexpected system error occurred. Please try again.");
        return "error";
    }
}
