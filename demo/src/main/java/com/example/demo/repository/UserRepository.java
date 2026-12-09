package com.example.demo.repository;

import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link User} persistence and lookup operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Retrieves a user by unique email address.
     *
     * @param email user email address
     * @return optional matching user
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks whether a user account already exists for the specified email.
     *
     * @param email user email address
     * @return true if registered, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Lists all users assigned a given authorization role.
     *
     * @param role platform role
     * @return list of matching users
     */
    List<User> findByRole(Role role);

    /**
     * Counts users holding a given role (used to protect the last administrator).
     *
     * @param role platform role
     * @return total count of users with that role
     */
    long countByRole(Role role);
}
