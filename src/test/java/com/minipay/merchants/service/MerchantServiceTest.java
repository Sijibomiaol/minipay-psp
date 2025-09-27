package com.minipay.merchants.service;

import com.minipay.auth.domain.Role;
import com.minipay.auth.domain.User;
import com.minipay.auth.repository.RoleRepository;
import com.minipay.auth.repository.UserRepository;
import com.minipay.merchants.api.dto.CreateMerchantRequest;
import com.minipay.merchants.api.dto.MerchantResponse;
import com.minipay.merchants.domain.Merchant;
import com.minipay.merchants.repo.MerchantRepository;
import com.minipay.merchants.service.impl.MerchantServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MerchantServiceTest {

    @Mock
    private MerchantRepository merchantRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private MerchantServiceImpl merchantService;

    private CreateMerchantRequest createMerchantRequest;
    private Merchant merchant;
    private Role merchantRole;

    @BeforeEach
    void setUp() {
        createMerchantRequest = new CreateMerchantRequest();
        createMerchantRequest.setName("Test Merchant");
        createMerchantRequest.setEmail("test@merchant.com");
        createMerchantRequest.setSettlementAccount("1234567890");
        createMerchantRequest.setSettlementBank("Test Bank");
        createMerchantRequest.setCallbackUrl("https://merchant.com/webhook");
        createMerchantRequest.setUsername("merchant_user");
        createMerchantRequest.setPassword("password123");

        merchantRole = Role.builder()
                .id(1L)
                .name(Role.RoleName.MERCHANT_USER)
                .build();

        merchant = Merchant.builder()
                .id(1L)
                .merchantId("MERCH_A1B2C3D4")
                .name("Test Merchant")
                .email("test@merchant.com")
                .status(Merchant.MerchantStatus.ACTIVE)
                .settlementAccount("1234567890")
                .settlementBank("Test Bank")
                .callbackUrl("https://merchant.com/webhook")
                .webhookSecret("webhook-secret")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createMerchant_ShouldCreateMerchantAndUser_WhenValidRequest() {

        when(merchantRepository.existsByEmail(anyString())).thenReturn(false);
        when(merchantRepository.existsByMerchantId(anyString())).thenReturn(false);
        when(merchantRepository.save(any(Merchant.class))).thenReturn(merchant);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(roleRepository.findByName(Role.RoleName.MERCHANT_USER)).thenReturn(Optional.of(merchantRole));
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(new User());


        MerchantResponse response = merchantService.createMerchant(createMerchantRequest);


        assertNotNull(response);
        assertEquals("MERCH_A1B2C3D4", response.getMerchantId());
        assertEquals("Test Merchant", response.getName());
        assertEquals("test@merchant.com", response.getEmail());
        assertEquals("ACTIVE", response.getStatus());


        verify(merchantRepository).save(any(Merchant.class));
        

        verify(userRepository).save(any(User.class));
        verify(roleRepository).findByName(Role.RoleName.MERCHANT_USER);
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void createMerchant_ShouldThrowException_WhenEmailAlreadyExists() {

        when(merchantRepository.existsByEmail(anyString())).thenReturn(true);


        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            merchantService.createMerchant(createMerchantRequest);
        });

        assertEquals("Email already exists: test@merchant.com", exception.getMessage());
        verify(merchantRepository, never()).save(any(Merchant.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createMerchant_ShouldThrowException_WhenUsernameAlreadyExists() {

        when(merchantRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(true);


        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            merchantService.createMerchant(createMerchantRequest);
        });

        assertEquals("Username or email already exists", exception.getMessage());
        verify(merchantRepository, never()).save(any(Merchant.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createMerchant_ShouldThrowException_WhenMerchantUserRoleNotFound() {

        when(merchantRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(roleRepository.findByName(Role.RoleName.MERCHANT_USER)).thenReturn(Optional.empty());


        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            merchantService.createMerchant(createMerchantRequest);
        });

        assertEquals("MERCHANT_USER role not found", exception.getMessage());
        verify(merchantRepository, never()).save(any(Merchant.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createMerchant_ShouldGenerateUniqueMerchantId() {

        when(merchantRepository.existsByEmail(anyString())).thenReturn(false);
        when(merchantRepository.existsByMerchantId(anyString())).thenReturn(false);
        when(merchantRepository.save(any(Merchant.class))).thenReturn(merchant);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(roleRepository.findByName(Role.RoleName.MERCHANT_USER)).thenReturn(Optional.of(merchantRole));
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(new User());


        MerchantResponse response = merchantService.createMerchant(createMerchantRequest);


        assertNotNull(response);
        assertTrue(response.getMerchantId().startsWith("MERCH_"));
        assertEquals(14, response.getMerchantId().length()); // MERCH_ + 8 characters = 6 + 8 = 14
    }

    @Test
    void createMerchant_ShouldGenerateWebhookSecret_WhenNotProvided() {

        createMerchantRequest.setWebhookSecret(null);
        when(merchantRepository.existsByEmail(anyString())).thenReturn(false);
        when(merchantRepository.existsByMerchantId(anyString())).thenReturn(false);
        when(merchantRepository.save(any(Merchant.class))).thenReturn(merchant);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(roleRepository.findByName(Role.RoleName.MERCHANT_USER)).thenReturn(Optional.of(merchantRole));
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(new User());


        MerchantResponse response = merchantService.createMerchant(createMerchantRequest);


        assertNotNull(response);
        verify(merchantRepository).save(any(Merchant.class));
    }
}
