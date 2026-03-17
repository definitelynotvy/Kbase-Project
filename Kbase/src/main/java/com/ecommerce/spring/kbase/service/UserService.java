package com.ecommerce.spring.kbase.service;

import com.ecommerce.spring.kbase.model.Role;
import com.ecommerce.spring.kbase.model.User;
import com.ecommerce.spring.kbase.repository.UserRepository;
import com.ecommerce.spring.kbase.security.request.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Register a new user in the system
     * @param request - Contains email, password, and full name
     * @return The newly created User entity
     * @throws RuntimeException if email already exists
     */
    public User registerUser(RegisterRequest request) {
        // Check if email already exists in database
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        // Create a new User entity
        User user = new User();

        // Set basic information from the request
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());

        // Encode the password using BCrypt before saving
        // NEVER store plain text passwords!
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Set default role as USER (new users are not admins)
        user.setRole(Role.USER);

        // Set account as active
        user.setActive(true);

        // Set creation timestamp
        user.setCreatedAt(new Date());

        // Save to database and return the saved user
        return userRepository.save(user);
    }

    /**
     * Find a user by their email address
     * @param email - The email to search for
     * @return Optional containing the User if found
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Search for users by email (partial matching, case-insensitive)
     * Only returns active users
     * @param email - The email pattern to search for
     * @return List of users matching the email pattern
     */
    public List<User> searchUsersByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return List.of(); // Return empty list for invalid input
        }
        return userRepository.findByEmailContainingIgnoreCase(email.trim());
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }

    public User updateUserProfile(Long id, String fullName, String email) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) {
            throw new RuntimeException("User not found with id: " + id);
        }

        User user = optionalUser.get();

        // Check if the new email is already taken by another user
        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        user.setFullName(fullName);
        user.setEmail(email);

        return userRepository.save(user);
    }

    public User updateUserRole(Long userId, Role role) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty()) {
            throw new RuntimeException("User not found with id: " + userId);
        }

        User user = optionalUser.get();
        user.setRole(role);

        return userRepository.save(user);
    }

    public void deactivateUser(Long userId) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty()) {
            throw new RuntimeException("User not found with id: " + userId);
        }

        User user = optionalUser.get();
        user.setActive(false);

        userRepository.save(user);
    }

    public User reactivateUser(Long userId) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty()) {
            throw new RuntimeException("User not found with id: " + userId);
        }

        User user = optionalUser.get();
        user.setActive(true);

        return userRepository.save(user);
    }
}

