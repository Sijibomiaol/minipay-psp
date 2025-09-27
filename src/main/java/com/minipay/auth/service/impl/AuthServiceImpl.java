package com.minipay.auth.service.impl;

import com.minipay.auth.dto.LoginRequest;
import com.minipay.auth.dto.LoginResponse;
import com.minipay.auth.dto.RegisterRequest;
import com.minipay.auth.dto.RefreshTokenRequest;
import com.minipay.auth.domain.Role;
import com.minipay.auth.domain.User;
import com.minipay.auth.repository.RoleRepository;
import com.minipay.auth.repository.UserRepository;
import com.minipay.auth.service.AuthService;
import com.minipay.auth.util.JwtUtil;
import com.minipay.merchants.repo.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final MerchantRepository merchantRepository;
    
    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String accessToken = jwtUtil.generateToken(userDetails, user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(userDetails, user.getId());
        
        String[] roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .toArray(String[]::new);
        

        String merchantId = getMerchantIdForUser(user);
        
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .username(user.getUsername())
                .roles(roles)
                .merchantId(merchantId)
                .build();
    }
    
    @Override
    @Transactional
    public LoginResponse register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already in use!");
        }
        

        User user = User.builder()
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .status(User.UserStatus.ACTIVE)
                .roles(getRolesFromNames(request.getRoles()))
                .build();
        
        user = userRepository.save(user);
        

        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPasswordHash())
                .authorities(getAuthorities(user))
                .build();
        
        String accessToken = jwtUtil.generateToken(userDetails, user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(userDetails, user.getId());
        
        String[] roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .toArray(String[]::new);
        

        String merchantId = getMerchantIdForUser(user);
        
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .username(user.getUsername())
                .roles(roles)
                .merchantId(merchantId)
                .build();
    }
    
    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }
        
        String tokenType = jwtUtil.getTokenType(refreshToken);
        if (!"refresh".equals(tokenType)) {
            throw new RuntimeException("Invalid token type");
        }
        
        String username = jwtUtil.extractUsername(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                  .password(user.getPasswordHash())
                  .authorities(getAuthorities(user))
                  .build();
        
        String merchantId = getMerchantIdForUser(user);
        
        String newAccessToken = jwtUtil.generateToken(userDetails, user.getId());
        String newRefreshToken = jwtUtil.generateRefreshToken(userDetails, user.getId());
        
        String[] roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .toArray(String[]::new);
        
        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .username(user.getUsername())
                .roles(roles)
                .merchantId(merchantId)
                .build();
    }
    
    private Set<Role> getRolesFromNames(Set<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {

            return Set.of(roleRepository.findByName(Role.RoleName.MERCHANT_USER)
                    .orElseThrow(() -> new RuntimeException("Default role not found")));
        }
        
        return roleNames.stream()
                .map(roleName -> roleRepository.findByName(Role.RoleName.valueOf(roleName))
                        .orElseThrow(() -> new RuntimeException("Role not found: " + roleName)))
                .collect(Collectors.toSet());
    }
    
    private Set<org.springframework.security.core.GrantedAuthority> getAuthorities(User user) {
        return user.getRoles().stream()
                .map(role -> new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + role.getName().name()))
                .collect(Collectors.toSet());
    }
    
    private String getMerchantIdForUser(User user) {

        boolean isMerchantUser = user.getRoles().stream()
                .anyMatch(role -> role.getName().name().equals("MERCHANT_USER"));
        
        if (isMerchantUser) {

            return merchantRepository.findByEmail(user.getEmail())
                    .map(merchant -> merchant.getMerchantId())
                    .orElse(null);
        }
        
        return null;
    }
}
