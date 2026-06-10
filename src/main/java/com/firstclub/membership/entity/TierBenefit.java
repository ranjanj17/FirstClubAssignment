package com.firstclub.membership.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Data
public class TierBenefit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tier_id")
    @JsonIgnore
    @ToString.Exclude
    private MembershipTier tier;

    @ManyToOne
    @JoinColumn(name = "benefit_id")
    private Benefit benefit;

    private String configValue; // e.g., "10" for 10% discount
}
