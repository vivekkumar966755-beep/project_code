package com.example.demo.service;

import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service encapsulating user account registration, lookup, and administrative lifecycle rules.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Hashes the raw user password with BCrypt and persists a new user record.
     *
     * @param user transient user entity containing a raw password
     * @return persisted user entity
     */
    @Transactional
    public User registerUser(User user) {
        user.setEmail(user.getEmail().trim().toLowerCase());
        user.setName(user.getName().trim());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    /**
     * Finds a user account by email address.
     *
     * @param email user email address
     * @return optional matching user
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Retrieves all registered user accounts.
     *
     * @return list of all users
     */
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Deletes a user by ID while enforcing the invariant that the last remaining
     * administrator account cannot be removed.
     *
     * @param id target user ID
     * @throws ResourceNotFoundException if the user does not exist
     * @throws IllegalStateException     if attempting to remove the final ADMIN account
     */
    @Transactional
    public void deleteUser(Long id) {
        User targetUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        if (targetUser.getRole() == Role.ADMIN && userRepository.countByRole(Role.ADMIN) <= 1) {
            throw new IllegalStateException("The last admin account cannot be deleted.");
        }

        userRepository.delete(targetUser);
    }

    /**
     * Returns total registered user count.
     *
     * @return user count
     */
    public long countUsers() {
        return userRepository.count();
    }

    /**
     * Lists users filtered by role.
     *
     * @param role target role
     * @return matching users
     */
    public List<User> findByRole(Role role) {
        return userRepository.findByRole(role);
    }
}
