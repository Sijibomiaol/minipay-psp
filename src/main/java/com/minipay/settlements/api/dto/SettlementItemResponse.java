package com.minipay.settlements.api.dto;

import com.minipay.settlements.domain.SettlementItem;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class SettlementItemResponse {
    private Long id;
    private String paymentRef;
    private BigDecimal amount;
    private BigDecimal msc;
    private BigDecimal vatAmount;
    private BigDecimal processorFee;
    private BigDecimal processorVat;
    private BigDecimal amountPayable;
    
    public static SettlementItemResponse fromEntity(SettlementItem item) {
        return SettlementItemResponse.builder()
                .id(item.getId())
                .paymentRef(item.getPayment().getPaymentRef())
                .amount(item.getAmount())
                .msc(item.getMsc())
                .vatAmount(item.getVatAmount())
                .processorFee(item.getProcessorFee())
                .processorVat(item.getProcessorVat())
                .amountPayable(item.getAmountPayable())
                .build();
    }
}

