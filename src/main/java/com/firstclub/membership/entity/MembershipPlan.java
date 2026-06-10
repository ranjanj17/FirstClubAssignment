package com.firstclub.membership.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Data
public class MembershipPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private PlanType type;

    private Integer durationMonths;

    private BigDecimal basePrice;

    public enum PlanType {
        MONTHLY, QUARTERLY, YEARLY
    }
}
