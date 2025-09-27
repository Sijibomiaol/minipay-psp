package com.minipay.reporting.api.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransactionReportDto {
    private String paymentRef;
    private String merchantId;
    private String merchantName;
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
}

