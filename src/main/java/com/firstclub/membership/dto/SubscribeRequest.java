package com.firstclub.membership.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubscribeRequest {
    @NotNull(message = "Plan ID is required")
    private Long planId;
    
    @NotNull(message = "Tier ID is required")
    private Long tierId;
}
