package com.minipay.payments.domain;

import com.minipay.merchants.domain.Merchant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Payment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "payment_ref", unique = true, nullable = false)
    private String paymentRef;
    
    @Column(name = "reference_number", unique = true, nullable = false)
    private String referenceNumber;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;
    
    @Column(name = "order_id", nullable = false)
    private String orderId;
    
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    
    @Column(nullable = false, length = 3)
    private String currency;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentChannel channel;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;
    
    @Column(name = "msc", precision = 10, scale = 2)
    private BigDecimal msc;
    
    @Column(name = "vat_amount", precision = 10, scale = 2)
    private BigDecimal vatAmount;
    
    @Column(name = "processor_fee", precision = 10, scale = 2)
    private BigDecimal processorFee;
    
    @Column(name = "processor_vat", precision = 10, scale = 2)
    private BigDecimal processorVat;
    
    @Column(name = "payable_vat", precision = 10, scale = 2)
    private BigDecimal payableVat;
    
    @Column(name = "amount_payable", precision = 15, scale = 2)
    private BigDecimal amountPayable;
    
    @Column(name = "customer_id")
    private String customerId;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    public void generatePaymentRef() {
        if (paymentRef == null) {
            paymentRef = UUID.randomUUID().toString();
        }
    }
    
    public enum PaymentChannel {
        CARD, WALLET, BANK_TRANSFER
    }
    
    public enum PaymentStatus {
        PENDING, SUCCESS, FAILED
    }
}
