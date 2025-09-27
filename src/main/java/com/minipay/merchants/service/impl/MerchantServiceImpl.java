package com.minipay.merchants.service.impl;

import com.minipay.merchants.api.dto.CreateMerchantRequest;
import com.minipay.merchants.api.dto.MerchantListResponse;
import com.minipay.merchants.api.dto.MerchantResponse;
import com.minipay.merchants.api.dto.UpdateMerchantRequest;
import com.minipay.merchants.domain.Merchant;
import com.minipay.merchants.repo.MerchantRepository;
import com.minipay.merchants.service.MerchantService;
import com.minipay.auth.domain.Role;
import com.minipay.auth.domain.User;
import com.minipay.auth.repository.RoleRepository;
import com.minipay.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {
    
    private final MerchantRepository merchantRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    @Transactional
    public MerchantResponse createMerchant(CreateMerchantRequest request) {

        if (merchantRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists: " + request.getEmail());
        }
        

        String merchantId = generateUniqueMerchantId();
        

        String webhookSecret = request.getWebhookSecret();
        if (webhookSecret == null || webhookSecret.trim().isEmpty()) {
            webhookSecret = UUID.randomUUID().toString();
        }
        

        User user = createMerchantUser(request);
        
        Merchant merchant = Merchant.builder()
                .merchantId(merchantId)
                .userId(user.getId())  // Link to user
                .name(request.getName())
                .email(request.getEmail())
                .status(Merchant.MerchantStatus.ACTIVE)
                .settlementAccount(request.getSettlementAccount())
                .settlementBank(request.getSettlementBank())
                .callbackUrl(request.getCallbackUrl())
                .webhookSecret(webhookSecret)
                .build();
        
        merchant = merchantRepository.save(merchant);
        
        return MerchantResponse.fromEntity(merchant);
    }
    
    @Override
    public MerchantResponse getMerchant(String merchantId) {
        Merchant merchant = merchantRepository.findByMerchantId(merchantId)
                .orElseThrow(() -> new RuntimeException("Merchant not found: " + merchantId));
        return MerchantResponse.fromEntity(merchant);
    }
    
    @Override
    @Transactional
    public MerchantResponse updateMerchant(String merchantId, UpdateMerchantRequest request) {
        Merchant merchant = merchantRepository.findByMerchantId(merchantId)
                .orElseThrow(() -> new RuntimeException("Merchant not found: " + merchantId));
        

        if (request.getEmail() != null && !request.getEmail().equals(merchant.getEmail())) {
            if (merchantRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Email already exists: " + request.getEmail());
            }
        }
        

        if (request.getName() != null) {
            merchant.setName(request.getName());
        }
        if (request.getEmail() != null) {
            merchant.setEmail(request.getEmail());
        }
        if (request.getSettlementAccount() != null) {
            merchant.setSettlementAccount(request.getSettlementAccount());
        }
        if (request.getSettlementBank() != null) {
            merchant.setSettlementBank(request.getSettlementBank());
        }
        if (request.getCallbackUrl() != null) {
            merchant.setCallbackUrl(request.getCallbackUrl());
        }
        if (request.getWebhookSecret() != null) {
            merchant.setWebhookSecret(request.getWebhookSecret());
        }
        
        merchant = merchantRepository.save(merchant);
        return MerchantResponse.fromEntity(merchant);
    }
    
    @Override
    public MerchantListResponse getMerchants(String name, String email, String status, Pageable pageable) {
        Merchant.MerchantStatus statusEnum = null;
        if (status != null && !status.trim().isEmpty()) {
            try {
                statusEnum = Merchant.MerchantStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid status: " + status);
            }
        }
        

        String namePattern = name != null ? "%" + name + "%" : null;
        String emailPattern = email != null ? "%" + email + "%" : null;
        
        Page<Merchant> merchantPage = merchantRepository.findByFilters(namePattern, emailPattern, statusEnum, pageable);
        
        return MerchantListResponse.builder()
                .merchants(merchantPage.getContent().stream()
                        .map(MerchantResponse::fromEntity)
                        .toList())
                .page(merchantPage.getNumber())
                .size(merchantPage.getSize())
                .totalElements(merchantPage.getTotalElements())
                .totalPages(merchantPage.getTotalPages())
                .first(merchantPage.isFirst())
                .last(merchantPage.isLast())
                .build();
    }
    
    @Override
    public Merchant getMerchantEntity(String merchantId) {
        return merchantRepository.findByMerchantId(merchantId)
                .orElseThrow(() -> new RuntimeException("Merchant not found: " + merchantId));
    }
    
    @Override
    public List<Merchant> getAllActiveMerchants() {
        return merchantRepository.findByStatus(Merchant.MerchantStatus.ACTIVE);
    }
    
    private User createMerchantUser(CreateMerchantRequest request) {

        if (userRepository.existsByUsername(request.getUsername()) || 
            userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Username or email already exists");
        }
        

        Role merchantRole = roleRepository.findByName(Role.RoleName.MERCHANT_USER)
                .orElseThrow(() -> new RuntimeException("MERCHANT_USER role not found"));
        

        User user = User.builder()
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .status(User.UserStatus.ACTIVE)
                .roles(Set.of(merchantRole))
                .build();
        
        return userRepository.save(user);
    }
    
    private String generateUniqueMerchantId() {
        String merchantId;
        int attempts = 0;
        int maxAttempts = 10;
        
        do {

            String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            merchantId = "MERCH_" + randomPart;
            attempts++;
            
            if (attempts >= maxAttempts) {
                throw new RuntimeException("Unable to generate unique merchant ID after " + maxAttempts + " attempts");
            }
        } while (merchantRepository.existsByMerchantId(merchantId));
        
        return merchantId;
    }
}
