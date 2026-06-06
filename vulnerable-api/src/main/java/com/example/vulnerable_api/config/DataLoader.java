package com.example.vulnerable_api.config;

import com.example.vulnerable_api.model.Order;
import com.example.vulnerable_api.model.User;
import com.example.vulnerable_api.repository.OrderRepository;
import com.example.vulnerable_api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * DataLoader - Initializes the database with sample users and orders
 * for testing the vulnerable API.
 * 
 * Creates:
 * - Admin user (ID=1)
 * - Regular user 1 (ID=2)
 * - Regular user 2 (ID=3)
 * - Orders for each user with various statuses
 */
@Component
public class DataLoader implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    
    public DataLoader(UserRepository userRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }
    
    @Override
    public void run(String... args) throws Exception {
        // Create admin user
        User admin = new User(
            "admin",
            "admin123", // VULNERABILITY: Plaintext password
            "admin@company.com",
            "Admin User",
            "ADMIN"
        );
        admin.setPhone("123-456-7890");
        admin.setAddress("123 Admin Street, Tech City");
        User savedAdmin = userRepository.save(admin);
        
        // Create regular user 1
        User user1 = new User(
            "john.doe",
            "password123", // VULNERABILITY: Plaintext password
            "john.doe@example.com",
            "John Doe",
            "USER"
        );
        user1.setPhone("555-0101");
        user1.setAddress("100 Main Street, Anytown");
        User savedUser1 = userRepository.save(user1);
        
        // Create regular user 2
        User user2 = new User(
            "jane.smith",
            "securepass456", // VULNERABILITY: Plaintext password
            "jane.smith@example.com",
            "Jane Smith",
            "USER"
        );
        user2.setPhone("555-0102");
        user2.setAddress("200 Oak Avenue, Somewhere");
        User savedUser2 = userRepository.save(user2);
        
        // Create orders for admin
        Order adminOrder1 = new Order(
            savedAdmin.getId(),
            "ORD-001",
            new BigDecimal("5000.00"),
            "DELIVERED"
        );
        adminOrder1.setDescription("Enterprise Software License");
        adminOrder1.setInternalCost(new BigDecimal("2000.00"));
        adminOrder1.setProfitMargin(new BigDecimal("3000.00"));
        adminOrder1.setInternalNotes("VIP customer - high priority");
        orderRepository.save(adminOrder1);
        
        // Create orders for user 1
        Order user1Order1 = new Order(
            savedUser1.getId(),
            "ORD-002",
            new BigDecimal("1500.00"),
            "SHIPPED"
        );
        user1Order1.setDescription("Laptop Computer");
        user1Order1.setInternalCost(new BigDecimal("800.00"));
        user1Order1.setProfitMargin(new BigDecimal("700.00"));
        user1Order1.setInternalNotes("Standard order");
        orderRepository.save(user1Order1);
        
        Order user1Order2 = new Order(
            savedUser1.getId(),
            "ORD-003",
            new BigDecimal("299.99"),
            "PENDING"
        );
        user1Order2.setDescription("Wireless Mouse");
        user1Order2.setInternalCost(new BigDecimal("80.00"));
        user1Order2.setProfitMargin(new BigDecimal("219.99"));
        user1Order2.setInternalNotes("Awaiting shipment");
        orderRepository.save(user1Order2);
        
        // Create orders for user 2
        Order user2Order1 = new Order(
            savedUser2.getId(),
            "ORD-004",
            new BigDecimal("2500.00"),
            "SHIPPED"
        );
        user2Order1.setDescription("Conference Package");
        user2Order1.setInternalCost(new BigDecimal("1500.00"));
        user2Order1.setProfitMargin(new BigDecimal("1000.00"));
        user2Order1.setInternalNotes("Corporate client - bulk order");
        orderRepository.save(user2Order1);
        
        Order user2Order2 = new Order(
            savedUser2.getId(),
            "ORD-005",
            new BigDecimal("3200.00"),
            "DELIVERED"
        );
        user2Order2.setDescription("Server Equipment");
        user2Order2.setInternalCost(new BigDecimal("2000.00"));
        user2Order2.setProfitMargin(new BigDecimal("1200.00"));
        user2Order2.setInternalNotes("Installation completed, customer satisfied");
        orderRepository.save(user2Order2);
        
        System.out.println("✓ Database initialized with sample data");
        System.out.println("✓ Admin user: admin / admin123");
        System.out.println("✓ User 1: john.doe / password123");
        System.out.println("✓ User 2: jane.smith / securepass456");
    }
}
