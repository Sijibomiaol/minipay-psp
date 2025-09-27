package com.minipay.settlements.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SettlementGenerationRequest {
    
    @NotNull(message = "From date is required")
    private LocalDate from;
    
    @NotNull(message = "To date is required")
    private LocalDate to;
    
    private String merchantId; // Optional - if provided, only generate for specific merchant
}

