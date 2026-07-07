package com.firstclub.membership.service;

import com.firstclub.membership.entity.MembershipTier;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.repository.MembershipTierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class TierEvaluationServiceTest {

    @Mock
    private MembershipTierRepository tierRepository;

    @InjectMocks
    private TierEvaluationService evaluationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testEvaluateEligibleTier_Silver() {
        User user = new User();
        user.setTotalOrders(1);
        user.setMonthlyOrderValue(new BigDecimal("100"));

        MembershipTier silver = new MembershipTier();
        silver.setName("SILVER");
        silver.setPriorityLevel(1);
        silver.setMinOrders(0);
        silver.setMinOrderValue(BigDecimal.ZERO);

        MembershipTier gold = new MembershipTier();
        gold.setName("GOLD");
        gold.setPriorityLevel(2);
        gold.setMinOrders(5);
        gold.setMinOrderValue(new BigDecimal("500"));

        when(tierRepository.findAll()).thenReturn(new ArrayList<>(List.of(silver, gold)));

        MembershipTier result = evaluationService.evaluateEligibleTier(user);

        assertEquals("SILVER", result.getName());
    }

    @Test
    void testEvaluateEligibleTier_Gold() {
        User user = new User();
        user.setTotalOrders(6);
        user.setMonthlyOrderValue(new BigDecimal("600"));

        MembershipTier silver = new MembershipTier();
        silver.setName("SILVER");
        silver.setPriorityLevel(1);
        silver.setMinOrders(0);
        silver.setMinOrderValue(BigDecimal.ZERO);

        MembershipTier gold = new MembershipTier();
        gold.setName("GOLD");
        gold.setPriorityLevel(2);
        gold.setMinOrders(5);
        gold.setMinOrderValue(new BigDecimal("500"));

        when(tierRepository.findAll()).thenReturn(new ArrayList<>(List.of(silver, gold)));

        MembershipTier result = evaluationService.evaluateEligibleTier(user);

        assertEquals("GOLD", result.getName());
    }
}
