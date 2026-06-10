package com.firstclub.membership.controller;

import com.firstclub.membership.dto.OrderRequest;
import com.firstclub.membership.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// This Controller is used for demo purposes to simulate actions taken by users, like placing orders.
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final SubscriptionService subscriptionService;

    // Endpoint to simulate placing an order. This will increase the user's total order count and order value,
    // which may automatically unlock higher membership tiers (like Gold or Platinum) based on the new stats.
    @PostMapping("/{userId}/orders")
    public ResponseEntity<String> simulateOrder(@PathVariable Long userId, 
                                                @Valid @RequestBody OrderRequest request) {
        subscriptionService.simulateOrder(userId, request);
        return ResponseEntity.ok("Order placed successfully. User metrics updated.");
    }
}
