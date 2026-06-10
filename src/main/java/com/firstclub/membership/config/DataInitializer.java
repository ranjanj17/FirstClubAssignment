package com.firstclub.membership.config;

import com.firstclub.membership.entity.*;
import com.firstclub.membership.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final MembershipPlanRepository planRepository;
    private final MembershipTierRepository tierRepository;
    private final BenefitRepository benefitRepository;

    @Override
    public void run(String... args) {
        // Create demo user
        User user = new User();
        user.setName("Demo User");
        user.setCohort("REGULAR");
        userRepository.save(user);

        // Create Benefits
        Benefit freeDelivery = new Benefit();
        freeDelivery.setCode("FREE_DELIVERY");
        freeDelivery.setDescription("Free delivery on eligible orders");
        
        Benefit discount = new Benefit();
        discount.setCode("DISCOUNT");
        discount.setDescription("Extra discount on selected items");
        
        Benefit prioritySupport = new Benefit();
        prioritySupport.setCode("PRIORITY_SUPPORT");
        prioritySupport.setDescription("Priority support for premium members");
        
        benefitRepository.saveAll(List.of(freeDelivery, discount, prioritySupport));

        // Create Plans
        MembershipPlan monthly = new MembershipPlan();
        monthly.setType(MembershipPlan.PlanType.MONTHLY);
        monthly.setDurationMonths(1);
        monthly.setBasePrice(new BigDecimal("9.99"));

        MembershipPlan yearly = new MembershipPlan();
        yearly.setType(MembershipPlan.PlanType.YEARLY);
        yearly.setDurationMonths(12);
        yearly.setBasePrice(new BigDecimal("99.99"));
        
        planRepository.saveAll(List.of(monthly, yearly));

        // Create Tiers
        MembershipTier silver = new MembershipTier();
        silver.setName("SILVER");
        silver.setPriorityLevel(1);
        silver.setMinOrders(0);
        silver.setMinOrderValue(BigDecimal.ZERO);
        
        TierBenefit silverTb1 = new TierBenefit();
        silverTb1.setBenefit(freeDelivery);
        silverTb1.setTier(silver);
        silver.getBenefits().add(silverTb1);

        MembershipTier gold = new MembershipTier();
        gold.setName("GOLD");
        gold.setPriorityLevel(2);
        gold.setMinOrders(5);
        gold.setMinOrderValue(new BigDecimal("500.00"));
        
        TierBenefit goldTb1 = new TierBenefit();
        goldTb1.setBenefit(freeDelivery);
        goldTb1.setTier(gold);
        
        TierBenefit goldTb2 = new TierBenefit();
        goldTb2.setBenefit(discount);
        goldTb2.setConfigValue("5"); // 5% discount
        goldTb2.setTier(gold);
        
        gold.getBenefits().addAll(List.of(goldTb1, goldTb2));

        MembershipTier platinum = new MembershipTier();
        platinum.setName("PLATINUM");
        platinum.setPriorityLevel(3);
        platinum.setMinOrders(10);
        platinum.setMinOrderValue(new BigDecimal("1000.00"));
        
        TierBenefit platTb1 = new TierBenefit();
        platTb1.setBenefit(freeDelivery);
        platTb1.setTier(platinum);
        
        TierBenefit platTb2 = new TierBenefit();
        platTb2.setBenefit(discount);
        platTb2.setConfigValue("10"); // 10% discount
        platTb2.setTier(platinum);
        
        TierBenefit platTb3 = new TierBenefit();
        platTb3.setBenefit(prioritySupport);
        platTb3.setTier(platinum);
        
        platinum.getBenefits().addAll(List.of(platTb1, platTb2, platTb3));

        tierRepository.saveAll(List.of(silver, gold, platinum));
    }
}
