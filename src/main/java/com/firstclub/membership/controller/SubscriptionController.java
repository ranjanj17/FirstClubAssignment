package com.firstclub.membership.controller;

import com.firstclub.membership.dto.SubscribeRequest;
import com.firstclub.membership.dto.SubscriptionResponse;
import com.firstclub.membership.dto.UpgradeRequest;
import com.firstclub.membership.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// This Controller handles all user interactions regarding their subscriptions (subscribe, upgrade, cancel, track)
@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {
    // The service component that contains the core logic for managing subscriptions
    private final SubscriptionService subscriptionService;

    // Endpoint for a user to subscribe to a new plan and tier. 
    // It expects the user ID in the headers and the requested plan details in the request body.
    @PostMapping("/subscribe")
    public ResponseEntity<SubscriptionResponse> subscribe(@RequestHeader("X-User-Id") Long userId, 
                                                          @Valid @RequestBody SubscribeRequest request) {
        return ResponseEntity.ok(subscriptionService.subscribe(userId, request));
    }

    // Endpoint for a user to upgrade or downgrade their current subscription tier.
    // It checks if the user meets the criteria for the newly requested tier.
    @PostMapping("/upgrade")
    public ResponseEntity<SubscriptionResponse> upgrade(@RequestHeader("X-User-Id") Long userId, 
                                                        @Valid @RequestBody UpgradeRequest request) {
        return ResponseEntity.ok(subscriptionService.upgradeOrDowngrade(userId, request));
    }

    // Endpoint to immediately cancel an active subscription.
    @PostMapping("/cancel")
    public ResponseEntity<String> cancel(@RequestHeader("X-User-Id") Long userId) {
        subscriptionService.cancel(userId);
        return ResponseEntity.ok("Subscription cancelled successfully");
    }

    // Endpoint to track the user's current membership status, active plan, tier, and expiry dates.
    @GetMapping("/me")
    public ResponseEntity<SubscriptionResponse> getCurrentSubscription(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(subscriptionService.getCurrentSubscription(userId));
    }
}
