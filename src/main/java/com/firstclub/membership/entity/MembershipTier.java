package com.firstclub.membership.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class MembershipTier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // e.g., SILVER, GOLD, PLATINUM
    
    private Integer priorityLevel; // Used to determine upgrade/downgrade (e.g., 1=Silver, 2=Gold, 3=Platinum)

    // Criteria to unlock this tier
    private Integer minOrders = 0;
    
    private BigDecimal minOrderValue = BigDecimal.ZERO;
    
    private String requiredCohort; // If null, applicable to all

    // CascadeType.ALL: If this tier is saved/deleted, automatically save/delete all its benefits.
    // @JsonIgnoreProperties: Prevents infinite JSON recursion (Tier -> Benefit -> Tier).
    @OneToMany(mappedBy = "tier", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JsonIgnoreProperties("tier")
    private List<TierBenefit> benefits = new ArrayList<>();
}

