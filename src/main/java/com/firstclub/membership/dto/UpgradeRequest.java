package com.firstclub.membership.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpgradeRequest {
    @NotNull(message = "Tier ID is required")
    private Long tierId;
    
    // Plan can optionally be changed as well
    private Long planId;
}
