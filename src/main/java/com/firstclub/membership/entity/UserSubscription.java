package com.firstclub.membership.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
public class UserSubscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "plan_id")
    private MembershipPlan plan;

    @ManyToOne
    @JoinColumn(name = "tier_id")
    private MembershipTier tier;

    private LocalDate startDate;
    
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status; // ACTIVE, CANCELLED, EXPIRED

    @Version
    private Long version; // Optimistic locking for concurrency control

    public enum SubscriptionStatus {
        ACTIVE, CANCELLED, EXPIRED
    }
}
