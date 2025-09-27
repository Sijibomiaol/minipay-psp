package com.minipay.merchants.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChargeSettingsRequest {
    
    @DecimalMin(value = "0.0", message = "Percentage fee must be non-negative")
    @DecimalMax(value = "100.0", message = "Percentage fee cannot exceed 100%")
    private BigDecimal percentageFee;
    
    @DecimalMin(value = "0.0", message = "Fixed fee must be non-negative")
    private BigDecimal fixedFee;
    
    private Boolean useFixedMSC;
    
    @DecimalMin(value = "0.0", message = "MSC cap must be non-negative")
    private BigDecimal mscCap;
    
    @DecimalMin(value = "0.0", message = "VAT rate must be non-negative")
    @DecimalMax(value = "100.0", message = "VAT rate cannot exceed 100%")
    private BigDecimal vatRate;
    
    @DecimalMin(value = "0.0", message = "Platform provider rate must be non-negative")
    @DecimalMax(value = "100.0", message = "Platform provider rate cannot exceed 100%")
    private BigDecimal platformProviderRate;
    
    @DecimalMin(value = "0.0", message = "Platform provider cap must be non-negative")
    private BigDecimal platformProviderCap;
}

