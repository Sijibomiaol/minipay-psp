package com.minipay.payments.service;

import com.minipay.payments.api.dto.CreatePaymentRequest;
import com.minipay.payments.api.dto.PaymentListResponse;
import com.minipay.payments.api.dto.PaymentResponse;
import com.minipay.payments.api.dto.ProcessorCallbackRequest;
import com.minipay.payments.domain.Payment;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface PaymentService {
    PaymentResponse createPayment(String merchantId, CreatePaymentRequest request);
    PaymentResponse getPayment(String paymentRef);
    PaymentListResponse getPayments(String merchantId, String channel, String status, 
                                  LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    PaymentResponse processCallback(ProcessorCallbackRequest request);
    Payment getPaymentEntity(String paymentRef);
}

