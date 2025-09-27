package com.minipay.payments.api.dto;

import com.minipay.payments.domain.Payment;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PaymentResponse {
    private Long id;
    private String paymentRef;
    private String referenceNumber;
    private String merchantId;
    private String orderId;
    private BigDecimal amount;
    private String currency;
    private String channel;
    private String status;
    private BigDecimal msc;
    private BigDecimal vatAmount;
    private BigDecimal processorFee;
    private BigDecimal processorVat;
    private BigDecimal payableVat;
    private BigDecimal amountPayable;
    private String customerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static PaymentResponse fromEntity(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .paymentRef(payment.getPaymentRef())
                .referenceNumber(payment.getReferenceNumber())
                .merchantId(payment.getMerchant().getMerchantId())
                .orderId(payment.getOrderId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .channel(payment.getChannel().name())
                .status(payment.getStatus().name())
                .msc(payment.getMsc())
                .vatAmount(payment.getVatAmount())
                .processorFee(payment.getProcessorFee())
                .processorVat(payment.getProcessorVat())
                .payableVat(payment.getPayableVat())
                .amountPayable(payment.getAmountPayable())
                .customerId(payment.getCustomerId())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
