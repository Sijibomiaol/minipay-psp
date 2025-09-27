package com.minipay.merchants.service.impl;

import com.minipay.audit.service.AuditService;
import com.minipay.auth.repository.UserRepository;
import com.minipay.merchants.api.dto.ChargeSettingsRequest;
import com.minipay.merchants.api.dto.ChargeSettingsResponse;
import com.minipay.merchants.domain.ChargeSetting;
import com.minipay.merchants.domain.Merchant;
import com.minipay.merchants.repo.ChargeSettingRepository;
import com.minipay.merchants.service.ChargeSettingsService;
import com.minipay.merchants.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChargeSettingsServiceImpl implements ChargeSettingsService {
    
    private final ChargeSettingRepository chargeSettingRepository;
    private final MerchantService merchantService;
    private final AuditService auditService;
    private final UserRepository userRepository;
    
    @Override
    @Transactional
    public ChargeSettingsResponse updateChargeSettings(String merchantId, ChargeSettingsRequest request) {
        Merchant merchant = merchantService.getMerchantEntity(merchantId);
        
        ChargeSetting chargeSetting = chargeSettingRepository.findByMerchant(merchant)
                .orElse(ChargeSetting.builder().merchant(merchant).build());
        

        ChargeSettingsRequest oldValues = null;
        if (chargeSetting.getId() != null) {
            oldValues = ChargeSettingsRequest.builder()
                    .percentageFee(chargeSetting.getPercentageFee())
                    .fixedFee(chargeSetting.getFixedFee())
                    .useFixedMSC(chargeSetting.getUseFixedMSC())
                    .mscCap(chargeSetting.getMscCap())
                    .vatRate(chargeSetting.getVatRate())
                    .platformProviderRate(chargeSetting.getPlatformProviderRate())
                    .platformProviderCap(chargeSetting.getPlatformProviderCap())
                    .build();
        }
        

        chargeSetting.setPercentageFee(request.getPercentageFee());
        chargeSetting.setFixedFee(request.getFixedFee());
        chargeSetting.setUseFixedMSC(request.getUseFixedMSC());
        chargeSetting.setMscCap(request.getMscCap());
        chargeSetting.setVatRate(request.getVatRate());
        chargeSetting.setPlatformProviderRate(request.getPlatformProviderRate());
        chargeSetting.setPlatformProviderCap(request.getPlatformProviderCap());
        
        chargeSetting = chargeSettingRepository.save(chargeSetting);
        

        String username = userRepository.findById(merchant.getUserId())
                .map(user -> user.getUsername())
                .orElse("UNKNOWN");
        

        auditService.logAction("CHARGE_SETTING", merchantId, 
                com.minipay.audit.domain.AuditLog.ActionType.UPDATE, 
                merchant.getUserId(), username, oldValues, request, null, null);
        
        return ChargeSettingsResponse.fromEntity(chargeSetting);
    }
    
    @Override
    public ChargeSettingsResponse getChargeSettings(String merchantId) {
        Merchant merchant = merchantService.getMerchantEntity(merchantId);
        
        ChargeSetting chargeSetting = chargeSettingRepository.findByMerchant(merchant)
                .orElseThrow(() -> new RuntimeException("Charge settings not found for merchant: " + merchantId));
        
        return ChargeSettingsResponse.fromEntity(chargeSetting);
    }
}
