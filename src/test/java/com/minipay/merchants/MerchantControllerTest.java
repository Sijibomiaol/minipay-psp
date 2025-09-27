package com.minipay.merchants;

import com.minipay.merchants.api.dto.CreateMerchantRequest;
import com.minipay.merchants.api.dto.MerchantResponse;
import com.minipay.merchants.service.MerchantService;
import com.minipay.merchants.service.MerchantAuthorizationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MerchantControllerTest {

    @Mock
    private MerchantService merchantService;

    @Mock
    private MerchantAuthorizationService merchantAuthorizationService;

    @InjectMocks
    private com.minipay.merchants.api.MerchantController merchantController;

    @Test
    void createMerchant_ShouldReturnCreatedMerchant_WhenValidRequest() {

        CreateMerchantRequest request = new CreateMerchantRequest();
        request.setName("Test Merchant");
        request.setEmail("test@merchant.com");
        request.setSettlementAccount("1234567890");
        request.setSettlementBank("Test Bank");
        request.setCallbackUrl("https://merchant.com/webhook");
        request.setUsername("merchant_user");
        request.setPassword("password123");

        MerchantResponse response = MerchantResponse.builder()
                .merchantId("MERCH_A1B2C3D4")
                .name("Test Merchant")
                .email("test@merchant.com")
                .status("ACTIVE")
                .settlementAccount("1234567890")
                .settlementBank("Test Bank")
                .callbackUrl("https://merchant.com/webhook")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(merchantService.createMerchant(any(CreateMerchantRequest.class))).thenReturn(response);


        var result = merchantController.createMerchant(request);


        assertNotNull(result);
        assertEquals(201, result.getStatusCode().value());
        assertTrue(result.getBody().isSuccess());
        assertEquals("Merchant created successfully", result.getBody().getMessage());
        assertEquals("MERCH_A1B2C3D4", result.getBody().getData().getMerchantId());
        assertEquals("Test Merchant", result.getBody().getData().getName());
        assertEquals("test@merchant.com", result.getBody().getData().getEmail());
        assertEquals("ACTIVE", result.getBody().getData().getStatus());
    }

    @Test
    void getMerchant_ShouldReturnMerchant_WhenValidId() {

        String merchantId = "MERCH_A1B2C3D4";
        MerchantResponse response = MerchantResponse.builder()
                .merchantId(merchantId)
                .name("Test Merchant")
                .email("test@merchant.com")
                .status("ACTIVE")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(merchantAuthorizationService.canViewMerchant(merchantId)).thenReturn(true);
        when(merchantService.getMerchant(merchantId)).thenReturn(response);


        var result = merchantController.getMerchant(merchantId);


        assertNotNull(result);
        assertEquals(200, result.getStatusCode().value());
        assertTrue(result.getBody().isSuccess());
        assertEquals("Merchant retrieved successfully", result.getBody().getMessage());
        assertEquals(merchantId, result.getBody().getData().getMerchantId());
        assertEquals("Test Merchant", result.getBody().getData().getName());
    }
}
