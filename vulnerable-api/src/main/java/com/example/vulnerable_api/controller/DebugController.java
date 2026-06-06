package com.example.vulnerable_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * DebugController with intentional vulnerabilities for demonstration.
 * 
 * VULNERABILITIES DEMONSTRATED:
 * - Security Misconfiguration - Stack Trace Exposure
 * - Unhandled exceptions that expose sensitive information
 */
@RestController
@RequestMapping("/api/debug")
public class DebugController {

    /**
     * VULNERABILITY: Security Misconfiguration - Stack Trace Exposure
     * This endpoint intentionally throws an unhandled exception to demonstrate
     * verbose error responses that expose sensitive information like stack traces.
     */
    @GetMapping("/error")
    public ResponseEntity<?> triggerError() {
        // VULNERABILITY: Security Misconfiguration - intentional unhandled exception
        // This demonstrates stack trace exposure in error responses
        String result = null;
        return ResponseEntity.ok(result.length()); // NullPointerException!
    }
}
