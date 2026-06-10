package com.firstclub.membership.service;

import com.firstclub.membership.dto.OrderRequest;
import com.firstclub.membership.dto.SubscribeRequest;
import com.firstclub.membership.dto.SubscriptionResponse;
import com.firstclub.membership.dto.UpgradeRequest;
import com.firstclub.membership.entity.MembershipPlan;
import com.firstclub.membership.entity.MembershipTier;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.entity.UserSubscription;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.exception.SubscriptionException;
import com.firstclub.membership.repository.MembershipPlanRepository;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.repository.UserSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

// The @Service annotation marks this class as containing the core business logic.
// This is where the heavy lifting happens for subscriptions.
@Service
@RequiredArgsConstructor
public class SubscriptionService {
    private final UserSubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final MembershipPlanRepository planRepository;
    private final MembershipTierRepository tierRepository;
    private final TierEvaluationService tierEvaluationService;

    // @Transactional ensures that all database operations in this method happen as a single "transaction".
    // If anything fails or throws an exception, all database changes made inside this method are rolled back.
    @Transactional
    public SubscriptionResponse subscribe(Long userId, SubscribeRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Optional<UserSubscription> existingActive = subscriptionRepository.findByUserIdAndStatus(userId, UserSubscription.SubscriptionStatus.ACTIVE);
        if (existingActive.isPresent()) {
            throw new SubscriptionException("User already has an active subscription. Please upgrade or cancel instead.");
        }

        MembershipPlan plan = planRepository.findById(req.getPlanId())
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found"));
        MembershipTier tier = tierRepository.findById(req.getTierId())
                .orElseThrow(() -> new ResourceNotFoundException("Tier not found"));

        // Validate if the user actually qualifies for the tier they are requesting.
        // We use the TierEvaluationService to check their past order history and cohort.
        MembershipTier eligibleTier = tierEvaluationService.evaluateEligibleTier(user);
        if (tier.getPriorityLevel() > eligibleTier.getPriorityLevel()) {
            throw new SubscriptionException("User is not eligible for tier: " + tier.getName() + 
                ". Highest eligible tier is: " + eligibleTier.getName());
        }

        // If validation passes, we create a new UserSubscription object to save to the database.
        UserSubscription sub = new UserSubscription();
        sub.setUser(user);
        sub.setPlan(plan);
        sub.setTier(tier);
        sub.setStartDate(LocalDate.now());
        sub.setEndDate(LocalDate.now().plusMonths(plan.getDurationMonths()));
        sub.setStatus(UserSubscription.SubscriptionStatus.ACTIVE);

        return SubscriptionResponse.fromEntity(subscriptionRepository.save(sub));
    }

    // Upgrades or downgrades an existing subscription.
    @Transactional
    public SubscriptionResponse upgradeOrDowngrade(Long userId, UpgradeRequest req) {
        UserSubscription activeSub = subscriptionRepository.findByUserIdAndStatus(userId, UserSubscription.SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new SubscriptionException("No active subscription found to upgrade/downgrade"));

        User user = activeSub.getUser();
        
        MembershipTier newTier = tierRepository.findById(req.getTierId())
                .orElseThrow(() -> new ResourceNotFoundException("Tier not found"));

        // Check if the user's order history meets the requirements for the newly requested tier.
        MembershipTier eligibleTier = tierEvaluationService.evaluateEligibleTier(user);
        if (newTier.getPriorityLevel() > eligibleTier.getPriorityLevel()) {
            throw new SubscriptionException("User is not eligible for tier: " + newTier.getName() + 
                ". Highest eligible tier is: " + eligibleTier.getName());
        }

        activeSub.setTier(newTier);

        if (req.getPlanId() != null) {
            MembershipPlan newPlan = planRepository.findById(req.getPlanId())
                    .orElseThrow(() -> new ResourceNotFoundException("Plan not found"));
            activeSub.setPlan(newPlan);
            // Optionally adjust end date based on new plan, for simplicity we just set it from today
            activeSub.setEndDate(LocalDate.now().plusMonths(newPlan.getDurationMonths()));
        }

        // Concurrency Control: The '@Version' field on UserSubscription handles "Optimistic Locking".
        // This ensures that if two requests try to modify this subscription at the exact same millisecond,
        // JPA (Hibernate) will safely reject one of them instead of allowing corrupt data overwrites.
        return SubscriptionResponse.fromEntity(subscriptionRepository.save(activeSub));
    }

    @Transactional
    public void cancel(Long userId) {
        UserSubscription activeSub = subscriptionRepository.findByUserIdAndStatus(userId, UserSubscription.SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new SubscriptionException("No active subscription found to cancel"));

        activeSub.setStatus(UserSubscription.SubscriptionStatus.CANCELLED);
        subscriptionRepository.save(activeSub);
    }

    public SubscriptionResponse getCurrentSubscription(Long userId) {
        UserSubscription activeSub = subscriptionRepository.findByUserIdAndStatus(userId, UserSubscription.SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("No active subscription found for user"));
        return SubscriptionResponse.fromEntity(activeSub);
    }

    /**
     * Demo method to simulate an order being placed.
     * Increases order count and total order value, potentially unlocking new tiers.
     */
    @Transactional
    public void simulateOrder(Long userId, OrderRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Update the user's metrics with the new order.
        user.setTotalOrders(user.getTotalOrders() + 1);
        user.setMonthlyOrderValue(user.getMonthlyOrderValue().add(req.getOrderValue()));
        
        // Save the updated user. If two orders are placed concurrently, the @Version field on User
        // will throw an OptimisticLockException for the second thread, preventing lost updates.
        userRepository.save(user);
    }
}
