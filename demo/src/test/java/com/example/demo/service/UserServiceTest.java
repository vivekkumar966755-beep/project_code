package com.example.demo.service;

import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link UserService}.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("Should encode password and normalize email before persisting registered user")
    void testRegisterUserPasswordEncoding() {
        User rawUser = User.builder()
                .name("  Test User  ")
                .email("  TEST@Example.com ")
                .password("plainTextPass")
                .role(Role.PARTICIPANT)
                .build();

        when(passwordEncoder.encode("plainTextPass")).thenReturn("$2a$10$hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User registered = userService.registerUser(rawUser);

        assertNotNull(registered);
        assertEquals("Test User", registered.getName());
        assertEquals("test@example.com", registered.getEmail());
        assertEquals("$2a$10$hashedPassword", registered.getPassword());
        verify(passwordEncoder, times(1)).encode("plainTextPass");
        verify(userRepository, times(1)).save(rawUser);
    }

    @Test
    @DisplayName("Should find user by email")
    void testFindByEmail() {
        User user = User.builder().email("found@example.com").build();
        when(userRepository.findByEmail("found@example.com")).thenReturn(Optional.of(user));

        Optional<User> result = userService.findByEmail("found@example.com");

        assertTrue(result.isPresent());
        assertEquals("found@example.com", result.get().getEmail());
    }

    @Test
    @DisplayName("Should block deletion of the last remaining administrator")
    void testDeleteLastAdminThrows() {
        User admin = User.builder().id(1L).role(Role.ADMIN).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.countByRole(Role.ADMIN)).thenReturn(1L);

        assertThrows(IllegalStateException.class, () -> userService.deleteUser(1L));
        verify(userRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent user")
    void testDeleteMissingUserThrows() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(99L));
    }
}
