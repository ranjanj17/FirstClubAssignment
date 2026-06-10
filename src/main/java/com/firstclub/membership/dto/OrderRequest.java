package com.firstclub.membership.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderRequest {
    @NotNull
    private BigDecimal orderValue;
}
