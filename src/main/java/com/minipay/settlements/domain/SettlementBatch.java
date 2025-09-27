package com.minipay.settlements.domain;

import com.minipay.merchants.domain.Merchant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "settlement_batches")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class SettlementBatch {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "settlement_ref", unique = true, nullable = false)
    private String settlementRef;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;
    
    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;
    
    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;
    
    @Column(nullable = false)
    private Integer count;
    
    @Column(name = "transaction_amount", precision = 15, scale = 2)
    private BigDecimal transactionAmount;
    
    @Column(name = "msc", precision = 10, scale = 2)
    private BigDecimal msc;
    
    @Column(name = "vat_amount", precision = 10, scale = 2)
    private BigDecimal vatAmount;
    
    @Column(name = "processor_fee", precision = 10, scale = 2)
    private BigDecimal processorFee;
    
    @Column(name = "processor_vat", precision = 10, scale = 2)
    private BigDecimal processorVat;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal income;
    
    @Column(name = "payable_vat", precision = 10, scale = 2)
    private BigDecimal payableVat;
    
    @Column(name = "amount_payable", precision = 15, scale = 2)
    private BigDecimal amountPayable;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SettlementStatus status;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "batch", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SettlementItem> items;
    
    @PrePersist
    public void generateSettlementRef() {
        if (settlementRef == null) {
            settlementRef = UUID.randomUUID().toString();
        }
    }
    
    public enum SettlementStatus {
        PENDING, POSTED
    }
}

