package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Handles public landing page requests.
 */
@Controller
public class HomeController {

    /**
     * Renders the Apex Quiz landing page.
     *
     * @return Thymeleaf view name {@code index}
     */
    @GetMapping("/")
    public String home() {
        return "index";
    }
}
