package com.example.vulnerable_api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Order entity with intentional vulnerabilities for demonstration purposes.
 * 
 * VULNERABILITIES:
 * - Associated with user but authorization checks are weak (BOLA risk)
 * - All order details are exposed in responses (Excessive Data Exposure)
 */
@Entity
@Table(name = "orders")
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId;
    
    private String orderNumber;
    
    // VULNERABILITY: Sensitive data exposed - internal cost and profit margins
    private BigDecimal totalAmount;
    private BigDecimal internalCost;
    private BigDecimal profitMargin;
    
    private String status; // "PENDING", "SHIPPED", "DELIVERED"
    
    private String description;
    
    private LocalDateTime createdAt;
    
    private String internalNotes; // VULNERABILITY: Internal notes exposed to all authenticated users
    
    // Constructors
    public Order() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Order(Long userId, String orderNumber, BigDecimal totalAmount, String status) {
        this.userId = userId;
        this.orderNumber = orderNumber;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getOrderNumber() {
        return orderNumber;
    }
    
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public BigDecimal getInternalCost() {
        return internalCost;
    }
    
    public void setInternalCost(BigDecimal internalCost) {
        this.internalCost = internalCost;
    }
    
    public BigDecimal getProfitMargin() {
        return profitMargin;
    }
    
    public void setProfitMargin(BigDecimal profitMargin) {
        this.profitMargin = profitMargin;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getInternalNotes() {
        return internalNotes;
    }
    
    public void setInternalNotes(String internalNotes) {
        this.internalNotes = internalNotes;
    }
}
