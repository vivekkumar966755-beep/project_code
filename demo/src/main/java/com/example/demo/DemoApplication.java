package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Apex Quiz Spring Boot application.
 */
@SpringBootApplication
public class DemoApplication {

    /**
     * Bootstraps the Spring application context and embedded servlet container.
     *
     * @param args command-line startup arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
