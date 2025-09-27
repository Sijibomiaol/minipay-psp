package com.minipay.merchants.api;

import com.minipay.merchants.api.dto.CreateMerchantRequest;
import com.minipay.merchants.api.dto.MerchantListResponse;
import com.minipay.merchants.api.dto.MerchantResponse;
import com.minipay.merchants.api.dto.UpdateMerchantRequest;
import com.minipay.merchants.service.MerchantService;
import com.minipay.merchants.service.MerchantAuthorizationService;
import com.minipay.common.api.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/merchants")
@RequiredArgsConstructor
public class MerchantController {
    
    private final MerchantService merchantService;
    private final MerchantAuthorizationService merchantAuthorizationService;
    
    @PostMapping

    public ResponseEntity<ApiResponse<MerchantResponse>> createMerchant(@Valid @RequestBody CreateMerchantRequest request) {
        MerchantResponse response = merchantService.createMerchant(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Merchant created successfully"));
    }
    
    @GetMapping("/{merchantId}")
    public ResponseEntity<ApiResponse<MerchantResponse>> getMerchant(@PathVariable String merchantId) {

        if (!merchantAuthorizationService.canViewMerchant(merchantId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You can only view your own merchant account", "FORBIDDEN"));
        }
        
        MerchantResponse response = merchantService.getMerchant(merchantId);
        return ResponseEntity.ok(ApiResponse.success(response, "Merchant retrieved successfully"));
    }
    
    @PutMapping("/{merchantId}")
    public ResponseEntity<ApiResponse<MerchantResponse>> updateMerchant(
            @PathVariable String merchantId, 
            @Valid @RequestBody UpdateMerchantRequest request) {
        

        if (!merchantAuthorizationService.canUpdateMerchant(merchantId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You can only update your own merchant account", "FORBIDDEN"));
        }
        
        MerchantResponse response = merchantService.updateMerchant(merchantId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Merchant updated successfully"));
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MAKER') or hasRole('CHECKER')")
    public ResponseEntity<ApiResponse<MerchantListResponse>> getMerchants(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        MerchantListResponse response = merchantService.getMerchants(name, email, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Merchants retrieved successfully"));
    }
}
