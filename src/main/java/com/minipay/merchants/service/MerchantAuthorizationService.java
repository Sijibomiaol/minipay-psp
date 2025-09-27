package com.minipay.merchants.service;

import com.minipay.auth.service.AuthenticationContextService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MerchantAuthorizationService {
    
    private final AuthenticationContextService authenticationContextService;
    
    public boolean canUpdateMerchant(String merchantId) {

        return authenticationContextService.canAccessMerchant(merchantId);
    }
    
    public boolean canViewMerchant(String merchantId) {

        return authenticationContextService.canAccessMerchant(merchantId);
    }
}
