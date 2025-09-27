package com.minipay.merchants.api.dto;

import com.minipay.merchants.domain.Merchant;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MerchantResponse {
    private Long id;
    private String merchantId;
    private Long userId;
    private String name;
    private String email;
    private String status;
    private String settlementAccount;
    private String settlementBank;
    private String callbackUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static MerchantResponse fromEntity(Merchant merchant) {
        return MerchantResponse.builder()
                .id(merchant.getId())
                .merchantId(merchant.getMerchantId())
                .userId(merchant.getUserId())
                .name(merchant.getName())
                .email(merchant.getEmail())
                .status(merchant.getStatus().name())
                .settlementAccount(merchant.getSettlementAccount())
                .settlementBank(merchant.getSettlementBank())
                .callbackUrl(merchant.getCallbackUrl())
                .createdAt(merchant.getCreatedAt())
                .updatedAt(merchant.getUpdatedAt())
                .build();
    }
}
