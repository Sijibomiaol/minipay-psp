package com.minipay.merchants.domain;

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

@Entity
@Table(name = "charge_settings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class ChargeSetting {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;
    
    @Column(name = "percentage_fee", precision = 5, scale = 4)
    private BigDecimal percentageFee;
    
    @Column(name = "fixed_fee", precision = 10, scale = 2)
    private BigDecimal fixedFee;
    
    @Column(name = "use_fixed_msc")
    private Boolean useFixedMSC;
    
    @Column(name = "msc_cap", precision = 10, scale = 2)
    private BigDecimal mscCap;
    
    @Column(name = "vat_rate", precision = 5, scale = 4)
    private BigDecimal vatRate;
    
    @Column(name = "platform_provider_rate", precision = 5, scale = 4)
    private BigDecimal platformProviderRate;
    
    @Column(name = "platform_provider_cap", precision = 10, scale = 2)
    private BigDecimal platformProviderCap;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

