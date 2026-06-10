package com.firstclub.membership.service;

import com.firstclub.membership.dto.SubscribeRequest;
import com.firstclub.membership.dto.SubscriptionResponse;
import com.firstclub.membership.entity.MembershipPlan;
import com.firstclub.membership.entity.MembershipTier;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.entity.UserSubscription;
import com.firstclub.membership.exception.SubscriptionException;
import com.firstclub.membership.repository.MembershipPlanRepository;
import com.firstclub.membership.repository.MembershipTierRepository;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.repository.UserSubscriptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SubscriptionServiceTest {

    @Mock
    private UserSubscriptionRepository subscriptionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private MembershipPlanRepository planRepository;
    @Mock
    private MembershipTierRepository tierRepository;
    @Mock
    private TierEvaluationService tierEvaluationService;

    @InjectMocks
    private SubscriptionService subscriptionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testSubscribe_Success() {
        User user = new User();
        user.setId(1L);

        MembershipPlan plan = new MembershipPlan();
        plan.setId(10L);
        plan.setType(MembershipPlan.PlanType.MONTHLY);
        plan.setDurationMonths(1);

        MembershipTier silver = new MembershipTier();
        silver.setId(100L);
        silver.setName("SILVER");
        silver.setPriorityLevel(1);

        SubscribeRequest req = new SubscribeRequest();
        req.setPlanId(10L);
        req.setTierId(100L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(subscriptionRepository.findByUserIdAndStatus(1L, UserSubscription.SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.empty());
        when(planRepository.findById(10L)).thenReturn(Optional.of(plan));
        when(tierRepository.findById(100L)).thenReturn(Optional.of(silver));
        when(tierEvaluationService.evaluateEligibleTier(user)).thenReturn(silver);

        UserSubscription savedSub = new UserSubscription();
        savedSub.setId(1000L);
        savedSub.setUser(user);
        savedSub.setPlan(plan);
        savedSub.setTier(silver);
        savedSub.setStatus(UserSubscription.SubscriptionStatus.ACTIVE);
        savedSub.setStartDate(LocalDate.now());
        savedSub.setEndDate(LocalDate.now().plusMonths(1));

        when(subscriptionRepository.save(any(UserSubscription.class))).thenReturn(savedSub);

        SubscriptionResponse response = subscriptionService.subscribe(1L, req);

        assertNotNull(response);
        assertEquals("MONTHLY", response.getPlanName());
        assertEquals("SILVER", response.getTierName());
        verify(subscriptionRepository, times(1)).save(any(UserSubscription.class));
    }

    @Test
    void testSubscribe_FailsIfAlreadyActive() {
        User user = new User();
        user.setId(1L);

        UserSubscription activeSub = new UserSubscription();

        SubscribeRequest req = new SubscribeRequest();
        req.setPlanId(10L);
        req.setTierId(100L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(subscriptionRepository.findByUserIdAndStatus(1L, UserSubscription.SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.of(activeSub));

        assertThrows(SubscriptionException.class, () -> subscriptionService.subscribe(1L, req));
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void testSubscribe_FailsIfNotEligible() {
        User user = new User();
        user.setId(1L);

        MembershipPlan plan = new MembershipPlan();
        plan.setId(10L);

        MembershipTier platinum = new MembershipTier();
        platinum.setId(300L);
        platinum.setName("PLATINUM");
        platinum.setPriorityLevel(3);

        MembershipTier silver = new MembershipTier();
        silver.setId(100L);
        silver.setName("SILVER");
        silver.setPriorityLevel(1);

        SubscribeRequest req = new SubscribeRequest();
        req.setPlanId(10L);
        req.setTierId(300L); // Requesting platinum

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(subscriptionRepository.findByUserIdAndStatus(1L, UserSubscription.SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.empty());
        when(planRepository.findById(10L)).thenReturn(Optional.of(plan));
        when(tierRepository.findById(300L)).thenReturn(Optional.of(platinum));
        
        // Evaluated as Silver, not eligible for Platinum
        when(tierEvaluationService.evaluateEligibleTier(user)).thenReturn(silver);

        assertThrows(SubscriptionException.class, () -> subscriptionService.subscribe(1L, req));
    }
}
