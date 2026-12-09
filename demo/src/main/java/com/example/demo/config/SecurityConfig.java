package com.example.demo.config;

import com.example.demo.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 6 configuration enforcing role-based access control (RBAC),
 * BCrypt password verification, form-based login, and session logout handling.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    /**
     * Provides BCrypt password hashing for registration and login credential verification.
     *
     * @return configured {@link PasswordEncoder}
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configures DAO authentication backed by {@link CustomUserDetailsService} and BCrypt.
     *
     * @return configured {@link DaoAuthenticationProvider}
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Exposes Spring Security's {@link AuthenticationManager} bean.
     *
     * @param authConfig authentication configuration
     * @return authentication manager instance
     * @throws Exception if configuration initialization fails
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * Defines URL-level authorization rules and custom login/logout endpoints.
     *
     * @param http {@link HttpSecurity} builder
     * @return built {@link SecurityFilterChain}
     * @throws Exception if security filter chain setup fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Public pages and static frontend assets
                        .requestMatchers("/", "/register", "/login", "/css/**", "/js/**").permitAll()
                        // Strictly restricted to ADMIN users
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // Accessible to CREATOR and ADMIN users
                        .requestMatchers("/creator/**").hasAnyRole("CREATOR", "ADMIN")
                        // Exam Hall and attempt history accessible to any authenticated role
                        .requestMatchers("/participant/**", "/quizzes/**").hasAnyRole("PARTICIPANT", "CREATOR", "ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}
