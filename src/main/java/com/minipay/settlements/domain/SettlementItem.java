package com.minipay.settlements.domain;

import com.minipay.payments.domain.Payment;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "settlement_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettlementItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false)
    private SettlementBatch batch;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;
    
    @Column(precision = 15, scale = 2)
    private BigDecimal amount;
    
    @Column(name = "msc", precision = 10, scale = 2)
    private BigDecimal msc;
    
    @Column(name = "vat_amount", precision = 10, scale = 2)
    private BigDecimal vatAmount;
    
    @Column(name = "processor_fee", precision = 10, scale = 2)
    private BigDecimal processorFee;
    
    @Column(name = "processor_vat", precision = 10, scale = 2)
    private BigDecimal processorVat;
    
    @Column(name = "amount_payable", precision = 15, scale = 2)
    private BigDecimal amountPayable;
}

