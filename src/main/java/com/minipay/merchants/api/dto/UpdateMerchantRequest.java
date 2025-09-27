package com.minipay.merchants.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateMerchantRequest {
    
    @Size(min = 2, max = 255, message = "Name must be between 2 and 255 characters")
    private String name;
    
    @Email(message = "Email should be valid")
    private String email;
    
    private String settlementAccount;
    private String settlementBank;
    private String callbackUrl;
    private String webhookSecret;
}

