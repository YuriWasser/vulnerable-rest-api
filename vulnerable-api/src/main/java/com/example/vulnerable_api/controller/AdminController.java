package com.example.vulnerable_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AdminController demonstrating Broken Function Level Authorization vulnerability.
 * 
 * These endpoints SHOULD be protected and only accessible by users with ADMIN role,
 * but there are NO authentication or authorization checks.
 * Any authenticated user (or even unauthenticated in the current setup) can access these.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    /**
     * VULNERABILITY: Broken Function Level Authorization
     * This endpoint should only be accessible by admins, but has NO role checks.
     * Returns sensitive system statistics that should be admin-only.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/stats")
    public ResponseEntity<?> getSystemStats() {

        Map<String, Object> stats = Map.of(
            "totalUsers", 3,
            "totalOrders", 15,
            "systemUptime", "45 days 12 hours",
            "databaseVersion", "H2 2.1.214",
            "systemUser", "root",
            "configPath", "/app/config",
            "logPath", "/var/log/app.log"
        );
        return ResponseEntity.ok(stats);
    }
    
    /**
     * VULNERABILITY: Broken Function Level Authorization
     * Allows resetting the entire system without admin verification.
     * Could be catastrophic in production.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/reset-system")
    public ResponseEntity<?> resetSystem() {
        // VULNERABILITY: No authorization check
        // In production, this would wipe the database!
        return ResponseEntity.ok(Map.of(
            "message", "SYSTEM RESET INITIATED",
            "status", "SIMULATED (for demo purposes only)"
        ));
    }
    
    /**
     * VULNERABILITY: Broken Function Level Authorization
     * Should be admin-only endpoint to view all system logs.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/logs")
    public ResponseEntity<?> getSystemLogs() {
        // VULNERABILITY: No authorization check
        return ResponseEntity.ok(Map.of(
            "logs", new String[]{
                "[2024-04-18 10:15:30] USER_LOGIN: admin from 192.168.1.100",
                "[2024-04-18 10:20:15] ORDER_CREATED: Order #12345 for User #5",
                "[2024-04-18 10:25:00] PAYMENT_PROCESSED: $5000.00",
                "[2024-04-18 10:30:45] ADMIN_ACTION: Database backup",
                "[2024-04-18 10:35:20] SECURITY_ALERT: Multiple failed login attempts from 10.0.0.50"
            }
        ));
    }
    
    /**
     * VULNERABILITY: Broken Function Level Authorization
     * Allows modification of system configuration without admin verification.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/config/update")
    public ResponseEntity<?> updateSystemConfig(@RequestBody Map<String, String> config) {
        // VULNERABILITY: No authorization check
        // An attacker could change system settings, enable debug mode, etc.
        return ResponseEntity.ok(Map.of(
            "message", "Configuration updated",
            "appliedConfig", config,
            "requiresRestart", true
        ));
    }
    
    /**
     * VULNERABILITY: Broken Function Level Authorization + Sensitive Data Exposure
     * Exposes database backup paths and system credentials (in a real scenario).
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/backup-info")
    public ResponseEntity<?> getBackupInfo() {
        // VULNERABILITY: No authorization check
        // VULNERABILITY: Returns sensitive system paths and information
        return ResponseEntity.ok(Map.of(
            "backupPath", "/backups/prod/",
            "lastBackup", "2024-04-18 03:00:00 UTC",
            "backupSize", "2.5 GB",
            "encryptionKey", "SHOW_KEY_STORED_HERE", // VULNERABILITY: Hardcoded keys
            "databasePassword", "admin123", // VULNERABILITY: Credentials exposed
            "apiKey", "sk-1234567890abcdef" // VULNERABILITY: API Key exposed
        ));
    }
    
    /**
     * VULNERABILITY: Broken Function Level Authorization
     * Can grant admin privileges to any user without verification.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/users/{userId}/promote-to-admin")
    public ResponseEntity<?> promoteToAdmin(@PathVariable Long userId) {
        // VULNERABILITY: No authorization check
        // Any user can promote themselves or others to admin!
        return ResponseEntity.ok(Map.of(
            "message", "User promoted to admin",
            "userId", userId,
            "newRole", "ADMIN"
        ));
    }
    
    /**
     * VULNERABILITY: Broken Function Level Authorization
     * Allows disabling security features without authorization.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/security/disable-mfa")
    public ResponseEntity<?> disableMFA(@RequestBody Map<String, Long> request) {
        Long userId = request.get("userId");
        // VULNERABILITY: No authorization check
        // Can disable MFA for any user, including admins!
        return ResponseEntity.ok(Map.of(
            "message", "MFA disabled",
            "userId", userId,
            "securityLevel", "REDUCED"
        ));
    }
}
