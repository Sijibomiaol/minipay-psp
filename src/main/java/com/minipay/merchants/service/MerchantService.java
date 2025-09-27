package com.minipay.merchants.service;

import com.minipay.merchants.api.dto.CreateMerchantRequest;
import com.minipay.merchants.api.dto.MerchantListResponse;
import com.minipay.merchants.api.dto.MerchantResponse;
import com.minipay.merchants.api.dto.UpdateMerchantRequest;
import com.minipay.merchants.domain.Merchant;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MerchantService {
    MerchantResponse createMerchant(CreateMerchantRequest request);
    MerchantResponse getMerchant(String merchantId);
    MerchantResponse updateMerchant(String merchantId, UpdateMerchantRequest request);
    MerchantListResponse getMerchants(String name, String email, String status, Pageable pageable);
    Merchant getMerchantEntity(String merchantId);
    List<Merchant> getAllActiveMerchants();
}
