package com.example.vulnerable_api.controller;

import com.example.vulnerable_api.model.Order;
import com.example.vulnerable_api.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * OrderController with intentional vulnerabilities for demonstration.
 * 
 * VULNERABILITIES DEMONSTRATED:
 * 1. Broken Object Level Authorization (BOLA)
 * 2. Excessive Data Exposure (internal costs, profit margins)
 * 3. Broken Function Level Authorization (should restrict operations)
 * 4. Security Misconfiguration (verbose errors)
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    /**
     * VULNERABILITY: Broken Object Level Authorization (BOLA)
     * 
     * An attacker can access ANY order by simply changing the ID in the URL.
     * Example:
     * - User A (ID=1) can access Order 100 (belonging to User B) by requesting /api/orders/100
     * - No verification that the order belongs to the authenticated user
     * 
     * Also returns sensitive internal data (internalCost, profitMargin, internalNotes)
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(@PathVariable Long id) {
        try {
            // VULNERABILITY: BOLA - no authorization check
            Order order = orderService.getOrderById(id);
            
            if (order != null) {
                // VULNERABILITY: Excessive Data Exposure - returns internal business data
                return ResponseEntity.ok(order);
            } else {
                return ResponseEntity.status(404).body(Map.of("error", "Order not found"));
            }
        } catch (Exception e) {
            // VULNERABILITY: Security Misconfiguration - exposing details
            return ResponseEntity.status(500).body(Map.of(
                "error", "Internal server error",
                "message", e.getMessage()
            ));
        }
    }
    
    /**
     * VULNERABILITY: Excessive Data Exposure + Broken Function Level Authorization
     * Returns ALL orders in the system with sensitive internal data.
     * Should be restricted to admin users only, but has no role validation.
     */
    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        try {
            // VULNERABILITY: Broken Function Level Authorization - should be admin only
            // VULNERABILITY: Excessive Data Exposure - returns all sensitive data
            List<Order> orders = orderService.getAllOrders();
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            // VULNERABILITY: Security Misconfiguration
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to retrieve orders",
                "message", e.getMessage()
            ));
        }
    }
    
    /**
     * VULNERABILITY: BOLA
     * 
     * No verification that the authenticated user is actually the owner of userId.
     * Example:
     * - User A (ID=1) can view all orders of User B by requesting /api/orders/user/2
     * - An attacker can enumerate all users and their orders by iterating through user IDs
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserOrders(@PathVariable Long userId) {
        try {
            // VULNERABILITY: BOLA - no check if current user == userId
            List<Order> orders = orderService.getUserOrders(userId);
            // VULNERABILITY: Excessive Data Exposure - returns internal data
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            // VULNERABILITY: Security Misconfiguration
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to retrieve user orders",
                "message", e.getMessage()
            ));
        }
    }
    
    /**
     * VULNERABILITY: Broken Function Level Authorization + BOLA
     * Any authenticated user can create orders for ANY user.
     * Example:
     * - User A can create orders for User B by setting userId=2 in the request body
     * - No validation that the user is authorized to create orders for this userId
     */
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Order order) {
        try {
            // VULNERABILITY: No authorization check for the userId in the order
            Order savedOrder = orderService.createOrder(order);
            // VULNERABILITY: Excessive Data Exposure - returns all fields
            return ResponseEntity.status(201).body(savedOrder);
        } catch (Exception e) {
            // VULNERABILITY: Security Misconfiguration
            return ResponseEntity.status(400).body(Map.of(
                "error", "Failed to create order",
                "message", e.getMessage()
            ));
        }
    }
    
    /**
     * VULNERABILITY: Multiple critical issues
     * - BOLA: Can update ANY order without ownership verification
     * - Can modify internal_cost and profit_margin (business logic bypass)
     * - Can change order status without proper workflow validation
     * - Can inject internal notes
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrder(@PathVariable Long id, @RequestBody Order order) {
        try {
            // VULNERABILITY: BOLA - no authorization check
            Order updatedOrder = orderService.updateOrderById(id, order);
            
            if (updatedOrder != null) {
                // VULNERABILITY: Excessive Data Exposure + allows modification of sensitive fields
                return ResponseEntity.ok(updatedOrder);
            } else {
                return ResponseEntity.status(404).body(Map.of("error", "Order not found"));
            }
        } catch (Exception e) {
            // VULNERABILITY: Security Misconfiguration
            return ResponseEntity.status(400).body(Map.of(
                "error", "Failed to update order",
                "message", e.getMessage()
            ));
        }
    }
    
    /**
     * VULNERABILITY: BOLA - Can delete ANY order
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long id) {
        try {
            // VULNERABILITY: BOLA - no authorization check
            orderService.deleteOrderById(id);
            return ResponseEntity.ok(Map.of("message", "Order deleted successfully"));
        } catch (Exception e) {
            // VULNERABILITY: Security Misconfiguration
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to delete order",
                "message", e.getMessage()
            ));
        }
    }
}
