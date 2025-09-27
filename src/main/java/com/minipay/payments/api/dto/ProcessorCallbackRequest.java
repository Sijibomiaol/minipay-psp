package com.minipay.payments.api.dto;

import com.minipay.payments.domain.Payment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProcessorCallbackRequest {
    
    @NotBlank(message = "Payment reference is required")
    private String paymentRef;
    
    @NotNull(message = "Status is required")
    private Payment.PaymentStatus status;
    
    private String processorTransactionId;
    private String failureReason;
}

