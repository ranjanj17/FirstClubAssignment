package com.firstclub.membership.controller;

import com.firstclub.membership.entity.MembershipPlan;
import com.firstclub.membership.entity.MembershipTier;
import com.firstclub.membership.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Marks this class as a Web Controller that handles HTTP requests for "/api/plans"
@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {
    // The service that holds the actual business logic for plans
    private final PlanService planService;

    // Handles GET requests to "/api/plans". Returns a list of all available plans (Monthly, Yearly, etc.)
    @GetMapping
    public ResponseEntity<List<MembershipPlan>> getPlans() {
        return ResponseEntity.ok(planService.getAllPlans());
    }

    // Handles GET requests to "/api/plans/tiers". Returns all tiers (Silver, Gold, Platinum) and their benefits
    @GetMapping("/tiers")
    public ResponseEntity<List<MembershipTier>> getTiers() {
        return ResponseEntity.ok(planService.getAllTiers());
    }
}
