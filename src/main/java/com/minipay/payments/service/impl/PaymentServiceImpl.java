package com.minipay.payments.service.impl;

import com.minipay.audit.service.AuditService;
import com.minipay.auth.repository.UserRepository;
import com.minipay.merchants.domain.ChargeSetting;
import com.minipay.merchants.domain.Merchant;
import com.minipay.merchants.repo.ChargeSettingRepository;
import com.minipay.merchants.service.MerchantService;
import com.minipay.payments.api.dto.CreatePaymentRequest;
import com.minipay.payments.api.dto.PaymentListResponse;
import com.minipay.payments.api.dto.PaymentResponse;
import com.minipay.payments.api.dto.ProcessorCallbackRequest;
import com.minipay.payments.domain.Payment;
import com.minipay.payments.repo.PaymentRepository;
import com.minipay.payments.service.FeeCalculationService;
import com.minipay.payments.service.PaymentService;
import com.minipay.webhooks.api.dto.WebhookPayload;
import com.minipay.webhooks.service.WebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final MerchantService merchantService;
    private final ChargeSettingRepository chargeSettingRepository;
    private final FeeCalculationService feeCalculationService;
    private final WebhookService webhookService;
    private final AuditService auditService;
    private final UserRepository userRepository;
    
    @Override
    @Transactional
    public PaymentResponse createPayment(String merchantId, CreatePaymentRequest request) {

        Optional<Payment> existingPayment = paymentRepository
                .findByReferenceNumberAndMerchantMerchantId(request.getReferenceNumber(), merchantId);
        
        if (existingPayment.isPresent()) {

            return PaymentResponse.fromEntity(existingPayment.get());
        }
        

        Merchant merchant = merchantService.getMerchantEntity(merchantId);
        

        ChargeSetting chargeSetting = chargeSettingRepository.findByMerchant(merchant)
                .orElseThrow(() -> new RuntimeException("Charge settings not found for merchant: " + merchantId));
        

        Payment payment = Payment.builder()
                .merchant(merchant)
                .orderId(request.getOrderId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .channel(request.getChannel())
                .status(Payment.PaymentStatus.PENDING)
                .customerId(request.getCustomerId())
                .referenceNumber(request.getReferenceNumber())
                .build();
        

        FeeCalculationService.PaymentFeeCalculation feeCalculation = 
                feeCalculationService.calculateFees(payment, chargeSetting);
        

        payment.setMsc(feeCalculation.getMsc());
        payment.setVatAmount(feeCalculation.getVatAmount());
        payment.setProcessorFee(feeCalculation.getProcessorFee());
        payment.setProcessorVat(feeCalculation.getProcessorVat());
        payment.setPayableVat(feeCalculation.getPayableVat());
        payment.setAmountPayable(feeCalculation.getAmountPayable());
        

        payment = paymentRepository.save(payment);
        

        String username = userRepository.findById(merchant.getUserId())
                .map(user -> user.getUsername())
                .orElse("UNKNOWN");
        

        auditService.logAction("PAYMENT", payment.getPaymentRef(), 
                com.minipay.audit.domain.AuditLog.ActionType.CREATE, 
                merchant.getUserId(), username, null, request, null, null);
        
        return PaymentResponse.fromEntity(payment);
    }
    
    @Override
    public PaymentResponse getPayment(String paymentRef) {
        Payment payment = paymentRepository.findByPaymentRef(paymentRef)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentRef));
        return PaymentResponse.fromEntity(payment);
    }
    
    @Override
    public PaymentListResponse getPayments(String merchantId, String channel, String status, 
                                         LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        Payment.PaymentChannel channelEnum = null;
        if (channel != null && !channel.trim().isEmpty()) {
            try {
                channelEnum = Payment.PaymentChannel.valueOf(channel.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid channel: " + channel);
            }
        }
        
        Payment.PaymentStatus statusEnum = null;
        if (status != null && !status.trim().isEmpty()) {
            try {
                statusEnum = Payment.PaymentStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid status: " + status);
            }
        }
        
        Page<Payment> paymentPage = paymentRepository.findByFilters(
                merchantId, channelEnum, statusEnum, startDate, endDate, pageable);
        
        return PaymentListResponse.builder()
                .payments(paymentPage.getContent().stream()
                        .map(PaymentResponse::fromEntity)
                        .toList())
                .page(paymentPage.getNumber())
                .size(paymentPage.getSize())
                .totalElements(paymentPage.getTotalElements())
                .totalPages(paymentPage.getTotalPages())
                .first(paymentPage.isFirst())
                .last(paymentPage.isLast())
                .build();
    }
    
    @Override
    @Transactional
    public PaymentResponse processCallback(ProcessorCallbackRequest request) {
        Payment payment = paymentRepository.findByPaymentRef(request.getPaymentRef())
                .orElseThrow(() -> new RuntimeException("Payment not found: " + request.getPaymentRef()));
        

        Payment.PaymentStatus previousStatus = payment.getStatus();
        

        payment.setStatus(request.getStatus());
        

        payment = paymentRepository.save(payment);
        

        if (previousStatus != request.getStatus() && 
            (request.getStatus() == Payment.PaymentStatus.SUCCESS || 
             request.getStatus() == Payment.PaymentStatus.FAILED)) {
            
            WebhookPayload webhookPayload = WebhookPayload.builder()
                    .paymentRef(payment.getPaymentRef())
                    .orderId(payment.getOrderId())
                    .status(payment.getStatus().name())
                    .amount(payment.getAmount())
                    .currency(payment.getCurrency())
                    .msc(payment.getMsc())
                    .vatAmount(payment.getVatAmount())
                    .processorFee(payment.getProcessorFee())
                    .processorVat(payment.getProcessorVat())
                    .amountPayable(payment.getAmountPayable())
                    .timestamp(payment.getUpdatedAt())
                    .build();
            
            webhookService.sendWebhook(payment.getPaymentRef(), payment.getMerchant().getMerchantId(), webhookPayload);
        }
        
        return PaymentResponse.fromEntity(payment);
    }
    
    @Override
    public Payment getPaymentEntity(String paymentRef) {
        return paymentRepository.findByPaymentRef(paymentRef)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentRef));
    }
}
