package com.firstclub.membership.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

// This is a JPA Entity, meaning it directly maps to a database table named "users".
// The @Data annotation is from Lombok, which automatically generates Getters and Setters for us.
@Entity
@Table(name = "users")
@Data
public class User {
    // The primary key for the database table. It auto-increments.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    
    private Integer totalOrders = 0;
    
    private BigDecimal monthlyOrderValue = BigDecimal.ZERO;
    
    // The cohort groups users together (e.g., "STUDENT", "CORPORATE"). Tiers can be restricted to specific cohorts.
    private String cohort;

    // This field prevents "Race Conditions" (Optimistic Locking). 
    // If two threads try to update the user's orders at the exact same time, 
    // JPA will use this version number to ensure one thread doesn't secretly overwrite the other's data.
    @Version
    private Long version;
}
