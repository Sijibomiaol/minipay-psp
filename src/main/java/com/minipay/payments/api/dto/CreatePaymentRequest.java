package com.minipay.payments.api.dto;

import com.minipay.payments.domain.Payment;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreatePaymentRequest {
    
    @NotBlank(message = "Order ID is required")
    @Size(max = 255, message = "Order ID must not exceed 255 characters")
    private String orderId;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;
    
    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be 3 characters")
    private String currency;
    
    @NotBlank(message = "Customer ID is required")
    @Size(max = 255, message = "Customer ID must not exceed 255 characters")
    private String customerId;
    
    @NotNull(message = "Channel is required")
    private Payment.PaymentChannel channel;
    
    @NotBlank(message = "Reference number is required")
    @Size(max = 255, message = "Reference number must not exceed 255 characters")
    private String referenceNumber;
    
    private String callbackUrl;
}
