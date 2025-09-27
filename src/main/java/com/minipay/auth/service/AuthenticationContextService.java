package com.minipay.auth.service;

import com.minipay.auth.util.JwtUtil;
import com.minipay.auth.repository.UserRepository;
import com.minipay.merchants.repo.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthenticationContextService {
    
    private final JwtUtil jwtUtil;
    private final TokenContextService tokenContextService;
    private final MerchantRepository merchantRepository;
    private final UserRepository userRepository;
    
    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return authentication.getName();
    }
    
    public Set<String> getCurrentUserRoles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Set.of();
        }
        
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(authority -> authority.replace("ROLE_", ""))
                .collect(Collectors.toSet());
    }
    
    public String getCurrentUserMerchantId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        

        String token = tokenContextService.getCurrentToken();
        if (token != null) {
            Long userId = jwtUtil.extractUserId(token);
            if (userId != null) {

                return merchantRepository.findByUserId(userId)
                        .map(merchant -> merchant.getMerchantId())
                        .orElse(null);
            }
        }
        
        return null;
    }
    
    public boolean hasAnyRole(String... roles) {
        Set<String> userRoles = getCurrentUserRoles();
        for (String role : roles) {
            if (userRoles.contains(role)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isMerchantUser() {
        return hasAnyRole("MERCHANT_USER");
    }
    
    public boolean isAdminOrMaker() {
        return hasAnyRole("ADMIN", "MAKER");
    }
    
    public boolean canAccessMerchant(String merchantId) {
        if (merchantId == null) {
            return false;
        }
        

        if (hasAnyRole("ADMIN", "MAKER", "CHECKER")) {
            return true;
        }
        

        if (isMerchantUser()) {
            String userMerchantId = getCurrentUserMerchantId();
            return merchantId.equals(userMerchantId);
        }
        
        return false;
    }
    
}
