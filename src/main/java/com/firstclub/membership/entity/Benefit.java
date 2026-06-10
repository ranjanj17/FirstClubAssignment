package com.firstclub.membership.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Benefit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code; // e.g., FREE_DELIVERY, DISCOUNT, EARLY_ACCESS, PRIORITY_SUPPORT
    
    private String description;
}
