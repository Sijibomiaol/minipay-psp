package com.minipay.merchants.api.dto;

import com.minipay.merchants.domain.ChargeSetting;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ChargeSettingsResponse {
    private Long id;
    private String merchantId;
    private BigDecimal percentageFee;
    private BigDecimal fixedFee;
    private Boolean useFixedMSC;
    private BigDecimal mscCap;
    private BigDecimal vatRate;
    private BigDecimal platformProviderRate;
    private BigDecimal platformProviderCap;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static ChargeSettingsResponse fromEntity(ChargeSetting chargeSetting) {
        return ChargeSettingsResponse.builder()
                .id(chargeSetting.getId())
                .merchantId(chargeSetting.getMerchant().getMerchantId())
                .percentageFee(chargeSetting.getPercentageFee())
                .fixedFee(chargeSetting.getFixedFee())
                .useFixedMSC(chargeSetting.getUseFixedMSC())
                .mscCap(chargeSetting.getMscCap())
                .vatRate(chargeSetting.getVatRate())
                .platformProviderRate(chargeSetting.getPlatformProviderRate())
                .platformProviderCap(chargeSetting.getPlatformProviderCap())
                .createdAt(chargeSetting.getCreatedAt())
                .updatedAt(chargeSetting.getUpdatedAt())
                .build();
    }
}

