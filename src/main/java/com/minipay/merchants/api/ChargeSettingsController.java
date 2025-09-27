package com.minipay.merchants.api;

import com.minipay.merchants.api.dto.ChargeSettingsRequest;
import com.minipay.merchants.api.dto.ChargeSettingsResponse;
import com.minipay.merchants.service.ChargeSettingsService;
import com.minipay.merchants.service.MerchantAuthorizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/merchants/{merchantId}/charge-settings")
@RequiredArgsConstructor
public class ChargeSettingsController {
    
    private final ChargeSettingsService chargeSettingsService;
    private final MerchantAuthorizationService merchantAuthorizationService;
    
    @PutMapping
    @PreAuthorize("hasRole('MERCHANT_USER')")
    public ResponseEntity<ChargeSettingsResponse> updateChargeSettings(
            @PathVariable String merchantId,
            @Valid @RequestBody ChargeSettingsRequest request) {
        

        if (!merchantAuthorizationService.canUpdateMerchant(merchantId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        ChargeSettingsResponse response = chargeSettingsService.updateChargeSettings(merchantId, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MAKER') or hasRole('CHECKER') or hasRole('MERCHANT_USER')")
    public ResponseEntity<ChargeSettingsResponse> getChargeSettings(@PathVariable String merchantId) {
        

        if (!merchantAuthorizationService.canViewMerchant(merchantId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        ChargeSettingsResponse response = chargeSettingsService.getChargeSettings(merchantId);
        return ResponseEntity.ok(response);
    }
}
