package com.minipay.payments.service;

import com.minipay.merchants.domain.ChargeSetting;
import com.minipay.payments.domain.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class FeeCalculationService {
    
    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    
    public PaymentFeeCalculation calculateFees(Payment payment, ChargeSetting chargeSetting) {
        BigDecimal amount = payment.getAmount();
        

        BigDecimal msc = calculateMSC(amount, chargeSetting);
        

        BigDecimal vatAmount = calculateVAT(msc, chargeSetting.getVatRate());
        

        BigDecimal processorFee = calculateProcessorFee(amount, chargeSetting);
        

        BigDecimal processorVat = calculateVAT(processorFee, chargeSetting.getVatRate());
        

        BigDecimal payableVat = vatAmount.subtract(processorVat);
        

        BigDecimal amountPayable = amount
                .subtract(msc)
                .subtract(vatAmount)
                .subtract(processorFee)
                .subtract(processorVat);
        
        return PaymentFeeCalculation.builder()
                .msc(msc)
                .vatAmount(vatAmount)
                .processorFee(processorFee)
                .processorVat(processorVat)
                .payableVat(payableVat)
                .amountPayable(amountPayable)
                .build();
    }
    
    private BigDecimal calculateMSC(BigDecimal amount, ChargeSetting chargeSetting) {
        if (Boolean.TRUE.equals(chargeSetting.getUseFixedMSC())) {
            return chargeSetting.getFixedFee() != null ? chargeSetting.getFixedFee() : BigDecimal.ZERO;
        }
        
        BigDecimal percentageFee = chargeSetting.getPercentageFee() != null ? 
                chargeSetting.getPercentageFee() : BigDecimal.ZERO;
        BigDecimal fixedFee = chargeSetting.getFixedFee() != null ? 
                chargeSetting.getFixedFee() : BigDecimal.ZERO;
        BigDecimal mscCap = chargeSetting.getMscCap();
        

        BigDecimal percentageMSC = amount.multiply(percentageFee).divide(new BigDecimal("100"), SCALE, ROUNDING_MODE);
        

        if (mscCap != null && percentageMSC.compareTo(mscCap) > 0) {
            percentageMSC = mscCap;
        }
        

        return percentageMSC.add(fixedFee).setScale(SCALE, ROUNDING_MODE);
    }
    
    private BigDecimal calculateProcessorFee(BigDecimal amount, ChargeSetting chargeSetting) {
        BigDecimal providerRate = chargeSetting.getPlatformProviderRate() != null ? 
                chargeSetting.getPlatformProviderRate() : BigDecimal.ZERO;
        BigDecimal providerCap = chargeSetting.getPlatformProviderCap();
        

        BigDecimal processorFee = amount.multiply(providerRate).divide(new BigDecimal("100"), SCALE, ROUNDING_MODE);
        

        if (providerCap != null && processorFee.compareTo(providerCap) > 0) {
            processorFee = providerCap;
        }
        
        return processorFee.setScale(SCALE, ROUNDING_MODE);
    }
    
    private BigDecimal calculateVAT(BigDecimal amount, BigDecimal vatRate) {
        if (vatRate == null || vatRate.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        return amount.multiply(vatRate).divide(new BigDecimal("100"), SCALE, ROUNDING_MODE);
    }
    
    @lombok.Builder
    @lombok.Data
    public static class PaymentFeeCalculation {
        private BigDecimal msc;
        private BigDecimal vatAmount;
        private BigDecimal processorFee;
        private BigDecimal processorVat;
        private BigDecimal payableVat;
        private BigDecimal amountPayable;
    }
}

