package com.example.vulnerable_api.service;

import com.example.vulnerable_api.model.Order;
import com.example.vulnerable_api.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * OrderService with intentional vulnerabilities for demonstration.
 * 
 * VULNERABILITIES:
 * - No authorization checks to verify user owns the order (BOLA)
 * - Returns sensitive data like internal costs and profit margins (Excessive Data Exposure)
 * - No validation on order operations
 */
@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    /**
     * VULNERABILITY: Broken Object Level Authorization (BOLA)
     * Returns order details without verifying if the requester owns or is authorized for this order.
     * An attacker can access any order by changing the ID in the URL.
     */
    public Order getOrderById(Long orderId) {
        // No authorization check - VULNERABLE!
        Optional<Order> order = orderRepository.findById(orderId);
        return order.orElse(null);
    }
    
    /**
     * VULNERABILITY: BOLA + Excessive Data Exposure
     * Returns all orders without any role or ownership checks.
     * Also exposes internal data like costs and profit margins.
     */
    public List<Order> getAllOrders() {
        // Any authenticated user can see all orders with sensitive data - VULNERABLE!
        return orderRepository.findAll();
    }
    
    /**
     * VULNERABILITY: BOLA
     * Returns orders for a user without verifying if the requester is that user.
     */
    public List<Order> getUserOrders(Long userId) {
        // No check if the current user is the requested userId - VULNERABLE!
        return orderRepository.findByUserId(userId);
    }
    
    /**
     * VULNERABILITY: No authorization checks
     * Any authenticated user can create orders for any user by changing the userId parameter.
     */
    public Order createOrder(Order order) {
        // No checks to validate the user owns this order or is authorized to create for this userId
        return orderRepository.save(order);
    }
    
    /**
     * VULNERABILITY: BOLA + Privilege Escalation
     * Any user can update any order, including changing status, internal costs, profit margins.
     */
    public Order updateOrderById(Long orderId, Order updatedOrder) {
        // No authorization check - VULNERABLE!
        Optional<Order> existingOrder = orderRepository.findById(orderId);
        if (existingOrder.isPresent()) {
            Order order = existingOrder.get();
            if (updatedOrder.getOrderNumber() != null) order.setOrderNumber(updatedOrder.getOrderNumber());
            if (updatedOrder.getTotalAmount() != null) order.setTotalAmount(updatedOrder.getTotalAmount());
            // VULNERABILITY: Internal data exposed and can be modified
            if (updatedOrder.getInternalCost() != null) order.setInternalCost(updatedOrder.getInternalCost());
            if (updatedOrder.getProfitMargin() != null) order.setProfitMargin(updatedOrder.getProfitMargin());
            if (updatedOrder.getStatus() != null) order.setStatus(updatedOrder.getStatus());
            if (updatedOrder.getDescription() != null) order.setDescription(updatedOrder.getDescription());
            if (updatedOrder.getInternalNotes() != null) order.setInternalNotes(updatedOrder.getInternalNotes());
            return orderRepository.save(order);
        }
        return null;
    }
    
    /**
     * VULNERABILITY: No authorization to delete orders
     */
    public void deleteOrderById(Long orderId) {
        // No authorization check - VULNERABLE!
        orderRepository.deleteById(orderId);
    }
}
