package com.minipay.payments.service;

import com.minipay.merchants.domain.ChargeSetting;
import com.minipay.merchants.domain.Merchant;
import com.minipay.payments.domain.Payment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FeeCalculationServiceTest {

    @InjectMocks
    private FeeCalculationService feeCalculationService;

    private Merchant merchant;
    private ChargeSetting chargeSetting;

    @BeforeEach
    void setUp() {
        merchant = Merchant.builder()
                .id(1L)
                .merchantId("MERCHANT_001")
                .name("Test Merchant")
                .email("test@merchant.com")
                .status(Merchant.MerchantStatus.ACTIVE)
                .build();

        chargeSetting = ChargeSetting.builder()
                .id(1L)
                .merchant(merchant)
                .percentageFee(new BigDecimal("1.5"))
                .fixedFee(new BigDecimal("50.00"))
                .useFixedMSC(false)
                .mscCap(new BigDecimal("2000.00"))
                .vatRate(new BigDecimal("7.5"))
                .platformProviderRate(new BigDecimal("1.0"))
                .platformProviderCap(new BigDecimal("1200.00"))
                .build();
    }

    @Test
    void calculateFees_ShouldCalculateCorrectly_WhenUseFixedMSCIsTrue() {

        BigDecimal amount = new BigDecimal("1000.00");
        chargeSetting.setUseFixedMSC(true);
        chargeSetting.setFixedFee(new BigDecimal("50.00"));
        
        Payment payment = Payment.builder()
                .amount(amount)
                .merchant(merchant)
                .build();


        FeeCalculationService.PaymentFeeCalculation result = feeCalculationService.calculateFees(payment, chargeSetting);


        assertEquals(new BigDecimal("50.00"), result.getMsc());
    }

    @Test
    void calculateFees_ShouldCalculateCorrectly_WhenUseFixedMSCIsFalse() {

        BigDecimal amount = new BigDecimal("100000.00");
        chargeSetting.setUseFixedMSC(false);
        
        Payment payment = Payment.builder()
                .amount(amount)
                .merchant(merchant)
                .build();


        FeeCalculationService.PaymentFeeCalculation result = feeCalculationService.calculateFees(payment, chargeSetting);


        assertEquals(new BigDecimal("1550.00"), result.getMsc()); // (100000 * 1.5%) + 50 = 1500 + 50 = 1550
    }

    @Test
    void calculateFees_ShouldApplyMscCap_WhenPercentageExceedsCap() {

        BigDecimal amount = new BigDecimal("200000.00");
        chargeSetting.setUseFixedMSC(false);
        chargeSetting.setMscCap(new BigDecimal("1000.00"));
        
        Payment payment = Payment.builder()
                .amount(amount)
                .merchant(merchant)
                .build();


        FeeCalculationService.PaymentFeeCalculation result = feeCalculationService.calculateFees(payment, chargeSetting);


        assertEquals(new BigDecimal("1050.00"), result.getMsc()); // min(200000 * 1.5%, 1000) + 50 = 1000 + 50 = 1050
    }

    @Test
    void calculateFees_ShouldCalculateVATCorrectly() {

        BigDecimal amount = new BigDecimal("1000.00");
        chargeSetting.setUseFixedMSC(true);
        chargeSetting.setFixedFee(new BigDecimal("100.00"));
        chargeSetting.setVatRate(new BigDecimal("10.0"));
        
        Payment payment = Payment.builder()
                .amount(amount)
                .merchant(merchant)
                .build();


        FeeCalculationService.PaymentFeeCalculation result = feeCalculationService.calculateFees(payment, chargeSetting);


        assertEquals(new BigDecimal("100.00"), result.getMsc());
        assertEquals(new BigDecimal("10.00"), result.getVatAmount()); // 100 * 10% = 10
    }

    @Test
    void calculateFees_ShouldCalculateProcessorFeeCorrectly() {

        BigDecimal amount = new BigDecimal("10000.00");
        chargeSetting.setPlatformProviderRate(new BigDecimal("0.5"));
        chargeSetting.setPlatformProviderCap(new BigDecimal("100.00"));
        
        Payment payment = Payment.builder()
                .amount(amount)
                .merchant(merchant)
                .build();


        FeeCalculationService.PaymentFeeCalculation result = feeCalculationService.calculateFees(payment, chargeSetting);


        assertEquals(new BigDecimal("50.00"), result.getProcessorFee()); // 10000 * 0.5% = 50
    }

    @Test
    void calculateFees_ShouldApplyProcessorCap_WhenFeeExceedsCap() {

        BigDecimal amount = new BigDecimal("50000.00");
        chargeSetting.setPlatformProviderRate(new BigDecimal("1.0"));
        chargeSetting.setPlatformProviderCap(new BigDecimal("100.00"));
        
        Payment payment = Payment.builder()
                .amount(amount)
                .merchant(merchant)
                .build();


        FeeCalculationService.PaymentFeeCalculation result = feeCalculationService.calculateFees(payment, chargeSetting);


        assertEquals(new BigDecimal("100.00"), result.getProcessorFee()); // min(50000 * 1%, 100) = 100
    }

    @Test
    void calculateFees_ShouldCalculatePayableVATCorrectly() {

        BigDecimal amount = new BigDecimal("1000.00");
        chargeSetting.setUseFixedMSC(true);
        chargeSetting.setFixedFee(new BigDecimal("100.00"));
        chargeSetting.setVatRate(new BigDecimal("10.0"));
        chargeSetting.setPlatformProviderRate(new BigDecimal("0.5"));
        
        Payment payment = Payment.builder()
                .amount(amount)
                .merchant(merchant)
                .build();


        FeeCalculationService.PaymentFeeCalculation result = feeCalculationService.calculateFees(payment, chargeSetting);


        assertEquals(new BigDecimal("100.00"), result.getMsc());
        assertEquals(new BigDecimal("10.00"), result.getVatAmount()); // 100 * 10% = 10
        assertEquals(new BigDecimal("5.00"), result.getProcessorFee()); // 1000 * 0.5% = 5
        assertEquals(new BigDecimal("0.50"), result.getProcessorVat()); // 5 * 10% = 0.5
        assertEquals(new BigDecimal("9.50"), result.getPayableVat()); // 10 - 0.5 = 9.5
    }

    @Test
    void calculateFees_ShouldCalculateAmountPayableCorrectly() {

        BigDecimal amount = new BigDecimal("1000.00");
        chargeSetting.setUseFixedMSC(true);
        chargeSetting.setFixedFee(new BigDecimal("100.00"));
        chargeSetting.setVatRate(new BigDecimal("10.0"));
        chargeSetting.setPlatformProviderRate(new BigDecimal("0.5"));
        
        Payment payment = Payment.builder()
                .amount(amount)
                .merchant(merchant)
                .build();


        FeeCalculationService.PaymentFeeCalculation result = feeCalculationService.calculateFees(payment, chargeSetting);


        BigDecimal expectedAmountPayable = amount
                .subtract(result.getMsc())
                .subtract(result.getVatAmount())
                .subtract(result.getProcessorFee())
                .subtract(result.getProcessorVat());
        
        assertEquals(expectedAmountPayable, result.getAmountPayable());
    }

    @Test
    void calculateFees_ShouldHandleZeroVATRate() {

        BigDecimal amount = new BigDecimal("1000.00");
        chargeSetting.setUseFixedMSC(true);
        chargeSetting.setFixedFee(new BigDecimal("100.00"));
        chargeSetting.setVatRate(BigDecimal.ZERO);
        chargeSetting.setPlatformProviderRate(new BigDecimal("0.5"));
        
        Payment payment = Payment.builder()
                .amount(amount)
                .merchant(merchant)
                .build();


        FeeCalculationService.PaymentFeeCalculation result = feeCalculationService.calculateFees(payment, chargeSetting);


        assertEquals(new BigDecimal("100.00"), result.getMsc());
        assertEquals(BigDecimal.ZERO, result.getVatAmount());
        assertEquals(new BigDecimal("5.00"), result.getProcessorFee());
        assertEquals(BigDecimal.ZERO, result.getProcessorVat());
        assertEquals(BigDecimal.ZERO, result.getPayableVat());
    }
}