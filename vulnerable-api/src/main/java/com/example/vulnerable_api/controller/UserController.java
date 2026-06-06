package com.example.vulnerable_api.controller;

import com.example.vulnerable_api.model.User;
import com.example.vulnerable_api.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * UserController with intentional vulnerabilities for demonstration.
 * 
 * VULNERABILITIES DEMONSTRATED:
 * 1. Broken Object Level Authorization (BOLA)
 * 2. Excessive Data Exposure
 * 3. Broken Authentication
 * 4. Security Misconfiguration (verbose error messages, stack traces)
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * VULNERABILITY: Broken Authentication + Excessive Data Exposure
     * This login endpoint:
     * - Uses plaintext password comparison
     * - Returns the full user object including password hash
     * - Has no rate limiting
     * - No HTTPS enforcement (happens at server config level)
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        try {
            String username = credentials.get("username");
            String password = credentials.get("password");
            
            // VULNERABILITY: Broken Authentication - plaintext password comparison
            User user = userService.login(username, password);
            
            if (user != null) {
                // VULNERABILITY: Excessive Data Exposure - returns password in response
                return ResponseEntity.ok(user);
            } else {
                return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
            }
        } catch (Exception e) {
            // VULNERABILITY: Security Misconfiguration - exposing stack trace
            return ResponseEntity.status(500).body(Map.of(
                "error", "Internal server error",
                "exception", e.getClass().getName(),
                "message", e.getMessage(),
                "stackTrace", e.getStackTrace()
            ));
        }
    }
    
    /**
     * VULNERABILITY: Broken Object Level Authorization (BOLA)
     * 
     * Any authenticated user can access ANY user's data by changing the ID.
     * Example: 
     * - User A (ID=1) can access User B (ID=2) by requesting /api/users/2
     * - No verification that the requester is User B or an admin
     * 
     * Also vulnerable to Excessive Data Exposure - returns password and all fields.
     */


    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        try {
            // FIXED: Authorization check - get currently authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();
            
            // Get the current user's details
            User currentUser = userService.getUserByUsername(currentUsername);
            
            // Check authorization: user can only see their own data unless they're admin
            if (!currentUser.getId().equals(id) && !"ADMIN".equals(currentUser.getRole())) {
                return ResponseEntity.status(403).body(Map.of("error", "Access denied - you can only view your own profile"));
            }
            
            User user = userService.getUserById(id);
            
            if (user != null) {
                // VULNERABILITY: Excessive Data Exposure - returns password
                return ResponseEntity.ok(user);
            } else {
                return ResponseEntity.status(404).body(Map.of("error", "User not found"));
            }
        } catch (Exception e) {
            // VULNERABILITY: Security Misconfiguration - exposing stack trace
            return ResponseEntity.status(500).body(Map.of(
                "error", "Internal server error",
                "exception", e.getClass().getName(),
                "message", e.getMessage()
            ));
        }
    }
    
    /**
     * VULNERABILITY: Excessive Data Exposure + Broken Authentication
     * Returns all users in the system including passwords.
     * Should only be admin accessible but has no role check.
     * Should not expose password fields.
     */
    @GetMapping
    public ResponseEntity<?> getAllUsers() {
        try {
            // VULNERABILITY: Excessive Data Exposure - no field filtering
            // Also should be admin-only but has no role check (Broken Function Level Authorization)
            List<User> users = userService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            // VULNERABILITY: Security Misconfiguration - exposing stack trace
            return ResponseEntity.status(500).body(Map.of(
                "error", "Internal server error",
                "message", e.getMessage()
            ));
        }
    }
    
    /**
     * VULNERABILITY: Broken Function Level Authorization
     * This endpoint should be admin-only, but there's no role validation.
     * Any authenticated user can create new users.
     */
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        try {
            // VULNERABILITY: Broken Function Level Authorization - no admin check
            User savedUser = userService.createUser(user);
            // VULNERABILITY: Excessive Data Exposure - returns created user including password
            return ResponseEntity.status(201).body(savedUser);
        } catch (Exception e) {
            // VULNERABILITY: Security Misconfiguration - verbose error
            return ResponseEntity.status(400).body(Map.of(
                "error", "Failed to create user",
                "details", e.getMessage()
            ));
        }
    }
    
    /**
     * VULNERABILITY: Multiple security issues
     * - BOLA: No verification that requester is the user being updated
     * - Can modify role field to escalate privileges
     * - Can change password of other users
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User user) {
        try {
            // VULNERABILITY: BOLA - no authorization check
            User updatedUser = userService.updateUserById(id, user);
            
            if (updatedUser != null) {
                // VULNERABILITY: Excessive Data Exposure - returns updated user with password
                return ResponseEntity.ok(updatedUser);
            } else {
                return ResponseEntity.status(404).body(Map.of("error", "User not found"));
            }
        } catch (Exception e) {
            // VULNERABILITY: Security Misconfiguration - exposing details
            return ResponseEntity.status(400).body(Map.of(
                "error", "Failed to update user",
                "message", e.getMessage()
            ));
        }
    }
    
    /**
     * VULNERABILITY: BOLA - No authorization to prevent deletion of other users
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            // VULNERABILITY: BOLA - no authorization check
            userService.deleteUserById(id);
            return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
        } catch (Exception e) {
            // VULNERABILITY: Security Misconfiguration
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to delete user",
                "message", e.getMessage()
            ));
        }
    }

    /**
     * VULNERABILITY: Security Misconfiguration - Stack Trace Exposure
     * This endpoint intentionally throws an unhandled exception to demonstrate
     * verbose error responses that expose sensitive information like stack traces.
     */
    @GetMapping("/error/stack")
    public ResponseEntity<?> triggerError() {
        // VULNERABILITY: Security Misconfiguration - intentional unhandled exception
        // This demonstrates stack trace exposure in error responses
        String result = null;
        return ResponseEntity.ok(result.length()); // NullPointerException!
    }
}
