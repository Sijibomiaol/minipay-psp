package com.minipay.settlements.api.dto;

import com.minipay.settlements.domain.SettlementBatch;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class SettlementBatchResponse {
    private Long id;
    private String settlementRef;
    private String merchantId;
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
    private List<SettlementItemResponse> items;
    
    public static SettlementBatchResponse fromEntity(SettlementBatch batch) {
        return SettlementBatchResponse.builder()
                .id(batch.getId())
                .settlementRef(batch.getSettlementRef())
                .merchantId(batch.getMerchant().getMerchantId())
                .periodStart(batch.getPeriodStart())
                .periodEnd(batch.getPeriodEnd())
                .count(batch.getCount())
                .transactionAmount(batch.getTransactionAmount())
                .msc(batch.getMsc())
                .vatAmount(batch.getVatAmount())
                .processorFee(batch.getProcessorFee())
                .processorVat(batch.getProcessorVat())
                .income(batch.getIncome())
                .payableVat(batch.getPayableVat())
                .amountPayable(batch.getAmountPayable())
                .status(batch.getStatus().name())
                .createdAt(batch.getCreatedAt())
                .items(batch.getItems() != null ? 
                        batch.getItems().stream()
                                .map(SettlementItemResponse::fromEntity)
                                .toList() : List.of())
                .build();
    }
}

