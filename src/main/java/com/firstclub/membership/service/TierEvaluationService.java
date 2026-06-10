package com.firstclub.membership.service;

import com.firstclub.membership.entity.MembershipTier;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.repository.MembershipTierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

// This Service acts like a "Rules Engine". It figures out what tier a user deserves
// based on their shopping activity (number of orders, total money spent, etc.).
@Service
@RequiredArgsConstructor
public class TierEvaluationService {
    private final MembershipTierRepository tierRepository;

    /**
     * Evaluates the highest tier a user is eligible for based on their current stats.
     * It checks all available tiers and returns the best one the user qualifies for.
     */
    public MembershipTier evaluateEligibleTier(User user) {
        List<MembershipTier> allTiers = tierRepository.findAll();

        // Sort tiers by priority descending (e.g., Platinum=3, Gold=2, Silver=1).
        // This ensures we check the highest and most premium tiers first.
        allTiers.sort((t1, t2) -> Integer.compare(t2.getPriorityLevel(), t1.getPriorityLevel()));

        for (MembershipTier tier : allTiers) {
            boolean matchesOrders = user.getTotalOrders() >= tier.getMinOrders();
            boolean matchesValue = user.getMonthlyOrderValue().compareTo(tier.getMinOrderValue()) >= 0;
            boolean matchesCohort = tier.getRequiredCohort() == null || 
                                    (user.getCohort() != null && user.getCohort().equals(tier.getRequiredCohort()));

            // The user must match ALL required conditions for the tier to unlock it.
            if (matchesOrders && matchesValue && matchesCohort) {
                return tier;
            }
        }
        
        // If they don't meet any higher tier requirements, return the lowest baseline tier.
        // In our setup, this is usually "Silver" which requires 0 orders and $0 spent.
        return allTiers.get(allTiers.size() - 1);
    }
}
