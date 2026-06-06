package com.example.vulnerable_api.service;

import com.example.vulnerable_api.model.User;
import com.example.vulnerable_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * UserService with intentional vulnerabilities for demonstration.
 * 
 * VULNERABILITIES:
 * - No authentication checks in getUserById (BOLA)
 * - getAllUsers returns all user data including passwords (Excessive Data Exposure)
 * - Password validation is weak to non-existent (Broken Authentication)
 */
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * VULNERABILITY: Broken Object Level Authorization (BOLA)
     * This method returns user data without verifying if the requester is the actual user
     * or has admin privileges. Anyone who knows a user ID can access that user's full data.
     */
    public User getUserById(Long userId) {
        // No authorization check - VULNERABLE!
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            return user.get();
        }
        return null;
    }
    
    /**
     * VULNERABILITY: Excessive Data Exposure
     * Returns all user information including passwords and sensitive data.
     * A real API should only return necessary fields and hash passwords.
     */
    public List<User> getAllUsers() {
        // Returns all users with all fields including passwords - VULNERABLE!
        return userRepository.findAll();
    }
    
    /**
     * VULNERABILITY: Broken Authentication
     * The login method only checks username and password without proper validation.
     * No token generation or session management.
     * Password comparison is done in plaintext (no hashing).
     */
    public User login(String username, String password) {
        Optional<User> user = userRepository.findByUsername(username);
        
        // VULNERABILITY: Plaintext password comparison
        if (user.isPresent() && user.get().getPassword().equals(password)) {
            return user.get();
        }
        return null;
    }
    
    /**
     * Get user by username for authorization checks.
     */
    public User getUserByUsername(String username) {
        Optional<User> user = userRepository.findByUsername(username);
        return user.orElse(null);
    }
    
    /**
     * VULNERABILITY: No authorization checks
     * Regular users can create new users, and there's no admin verification
     */
    public User createUser(User user) {
        // No role-based checks - any authenticated user can create users
        return userRepository.save(user);
    }
    
    /**
     * VULNERABILITY: BOLA - updateUserById doesn't verify if the requester owns this user
     */
    public User updateUserById(Long userId, User updatedUser) {
        // No authorization check - VULNERABLE!
        Optional<User> existingUser = userRepository.findById(userId);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            if (updatedUser.getUsername() != null) user.setUsername(updatedUser.getUsername());
            if (updatedUser.getEmail() != null) user.setEmail(updatedUser.getEmail());
            if (updatedUser.getFullName() != null) user.setFullName(updatedUser.getFullName());
            if (updatedUser.getPassword() != null) user.setPassword(updatedUser.getPassword());
            if (updatedUser.getRole() != null) user.setRole(updatedUser.getRole()); // VULNERABILITY: Role can be escalated
            if (updatedUser.getPhone() != null) user.setPhone(updatedUser.getPhone());
            if (updatedUser.getAddress() != null) user.setAddress(updatedUser.getAddress());
            return userRepository.save(user);
        }
        return null;
    }
    
    /**
     * VULNERABILITY: No authorization to delete users
     */
    public void deleteUserById(Long userId) {
        // No authorization check - VULNERABLE!
        userRepository.deleteById(userId);
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
