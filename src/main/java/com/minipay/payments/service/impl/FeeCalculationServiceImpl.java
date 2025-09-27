package com.minipay.payments.service.impl;

import com.minipay.merchants.domain.ChargeSetting;
import com.minipay.payments.domain.Payment;
import com.minipay.payments.service.FeeCalculationService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class FeeCalculationServiceImpl extends FeeCalculationService {

    @Override
    public PaymentFeeCalculation calculateFees(Payment payment, ChargeSetting chargeSetting) {
        return super.calculateFees(payment, chargeSetting);
    }
}
