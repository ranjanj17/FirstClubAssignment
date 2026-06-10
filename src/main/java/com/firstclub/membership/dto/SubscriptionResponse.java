package com.firstclub.membership.dto;

import com.firstclub.membership.entity.UserSubscription;
import lombok.Data;
import java.time.LocalDate;

@Data
public class SubscriptionResponse {
    private Long id;
    private Long userId;
    private String planName;
    private String tierName;
    private LocalDate startDate;
    private LocalDate endDate;
    private UserSubscription.SubscriptionStatus status;
    
    public static SubscriptionResponse fromEntity(UserSubscription sub) {
        SubscriptionResponse dto = new SubscriptionResponse();
        dto.setId(sub.getId());
        dto.setUserId(sub.getUser().getId());
        dto.setPlanName(sub.getPlan().getType().name());
        dto.setTierName(sub.getTier().getName());
        dto.setStartDate(sub.getStartDate());
        dto.setEndDate(sub.getEndDate());
        dto.setStatus(sub.getStatus());
        return dto;
    }
}
