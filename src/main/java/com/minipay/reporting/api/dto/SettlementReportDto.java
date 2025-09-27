package com.minipay.reporting.api.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class SettlementReportDto {
    private String settlementRef;
    private String merchantId;
    private String merchantName;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Integer count;
    private BigDecimal transactionAmount;
    private BigDecimal msc;
    private BigDecimal vatAmount;
    private BigDecimal processorFee;
    private BigDecimal processorVat;
    private BigDecimal income;
    private BigDecimal payableVat;
    private BigDecimal amountPayable;
    private String status;
    private LocalDateTime createdAt;
}

