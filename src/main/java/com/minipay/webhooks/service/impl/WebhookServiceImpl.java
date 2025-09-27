package com.minipay.webhooks.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minipay.merchants.domain.Merchant;
import com.minipay.merchants.service.MerchantService;
import com.minipay.webhooks.api.dto.WebhookDeliveryDto;
import com.minipay.webhooks.api.dto.WebhookPayload;
import com.minipay.webhooks.domain.WebhookDelivery;
import com.minipay.webhooks.repo.WebhookDeliveryRepository;
import com.minipay.webhooks.service.WebhookService;
import com.minipay.webhooks.util.HmacSignatureUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookServiceImpl implements WebhookService {
    
    private final WebhookDeliveryRepository webhookDeliveryRepository;
    private final MerchantService merchantService;
    private final HmacSignatureUtil hmacSignatureUtil;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;
    
    @Value("${webhook.max.attempts:3}")
    private Integer maxAttempts;
    
    @Value("${webhook.retry.delay.minutes:5}")
    private Integer retryDelayMinutes;
    
    @Value("${webhook.timeout.seconds:30}")
    private Integer timeoutSeconds;
    
    @Override
    @Transactional
    public void sendWebhook(String paymentRef, String merchantId, WebhookPayload payload) {
        try {
            Merchant merchant = merchantService.getMerchantEntity(merchantId);
            
            if (merchant.getCallbackUrl() == null || merchant.getCallbackUrl().trim().isEmpty()) {
                log.warn("No callback URL configured for merchant: {}", merchantId);
                return;
            }
            

            String canonicalJson = hmacSignatureUtil.generateCanonicalJson(payload);
            

            String signature = hmacSignatureUtil.generateSignature(canonicalJson, merchant.getWebhookSecret());
            

            WebhookDelivery webhookDelivery = WebhookDelivery.builder()
                    .paymentRef(paymentRef)
                    .merchantId(merchantId)
                    .url(merchant.getCallbackUrl())
                    .status(WebhookDelivery.WebhookStatus.PENDING)
                    .attemptCount(0)
                    .payload(canonicalJson)
                    .signature(signature)
                    .nextRetryAt(LocalDateTime.now())
                    .build();
            
            webhookDelivery = webhookDeliveryRepository.save(webhookDelivery);
            

            sendWebhookAsync(webhookDelivery);
            
        } catch (Exception e) {
            log.error("Error creating webhook delivery for payment: {}", paymentRef, e);
        }
    }
    
    @Async
    public CompletableFuture<Void> sendWebhookAsync(WebhookDelivery webhookDelivery) {
        try {
            sendWebhookRequest(webhookDelivery);
        } catch (Exception e) {
            log.error("Error sending webhook for payment: {}", webhookDelivery.getPaymentRef(), e);
        }
        return CompletableFuture.completedFuture(null);
    }
    
    private void sendWebhookRequest(WebhookDelivery webhookDelivery) {
        try {

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
            headers.set(hmacSignatureUtil.getSignatureHeaderName(), webhookDelivery.getSignature());
            

            HttpEntity<String> entity = new HttpEntity<>(webhookDelivery.getPayload(), headers);
            

            ResponseEntity<String> response = restTemplate.exchange(
                    webhookDelivery.getUrl(),
                    HttpMethod.POST,
                    entity,
                    String.class
            );
            

            if (response.getStatusCode().is2xxSuccessful()) {
                webhookDelivery.setStatus(WebhookDelivery.WebhookStatus.DELIVERED);
                webhookDelivery.setLastError(null);
                log.info("Webhook delivered successfully for payment: {}", webhookDelivery.getPaymentRef());
            } else {
                handleWebhookFailure(webhookDelivery, "HTTP " + response.getStatusCode().value());
            }
            
        } catch (Exception e) {
            handleWebhookFailure(webhookDelivery, e.getMessage());
        } finally {
            webhookDelivery.setLastAttemptAt(LocalDateTime.now());
            webhookDelivery.setAttemptCount(webhookDelivery.getAttemptCount() + 1);
            webhookDeliveryRepository.save(webhookDelivery);
        }
    }
    
    private void handleWebhookFailure(WebhookDelivery webhookDelivery, String error) {
        webhookDelivery.setLastError(error);
        
        if (webhookDelivery.getAttemptCount() >= maxAttempts) {
            webhookDelivery.setStatus(WebhookDelivery.WebhookStatus.FAILED);
            log.error("Webhook failed permanently for payment: {} after {} attempts", 
                    webhookDelivery.getPaymentRef(), webhookDelivery.getAttemptCount());
        } else {
            webhookDelivery.setStatus(WebhookDelivery.WebhookStatus.RETRYING);
            webhookDelivery.setNextRetryAt(LocalDateTime.now().plusMinutes(retryDelayMinutes));
            log.warn("Webhook failed for payment: {}, will retry in {} minutes. Error: {}", 
                    webhookDelivery.getPaymentRef(), retryDelayMinutes, error);
        }
    }
    
    @Override
    public List<WebhookDeliveryDto> getWebhookDeliveries(String merchantId) {
        List<WebhookDelivery> deliveries = webhookDeliveryRepository.findByMerchantId(merchantId);
        return deliveries.stream()
                .map(this::mapToDto)
                .toList();
    }
    
    @Override
    public WebhookDeliveryDto getWebhookDelivery(String paymentRef) {
        WebhookDelivery delivery = webhookDeliveryRepository.findByPaymentRef(paymentRef)
                .orElseThrow(() -> new RuntimeException("Webhook delivery not found: " + paymentRef));
        return mapToDto(delivery);
    }
    
    @Override
    @Transactional
    public void retryFailedWebhooks() {
        List<WebhookDelivery> failedDeliveries = webhookDeliveryRepository.findFailedDeliveries(maxAttempts);
        
        for (WebhookDelivery delivery : failedDeliveries) {
            delivery.setStatus(WebhookDelivery.WebhookStatus.RETRYING);
            delivery.setNextRetryAt(LocalDateTime.now());
            webhookDeliveryRepository.save(delivery);
            
            sendWebhookAsync(delivery);
        }
        
        log.info("Retried {} failed webhook deliveries", failedDeliveries.size());
    }
    
    @Override
    @Transactional
    public void processPendingWebhooks() {
        List<WebhookDelivery> pendingDeliveries = webhookDeliveryRepository.findPendingDeliveries(LocalDateTime.now());
        
        for (WebhookDelivery delivery : pendingDeliveries) {
            sendWebhookAsync(delivery);
        }
        
        log.info("Processed {} pending webhook deliveries", pendingDeliveries.size());
    }
    
    private WebhookDeliveryDto mapToDto(WebhookDelivery delivery) {
        return WebhookDeliveryDto.builder()
                .id(delivery.getId())
                .paymentRef(delivery.getPaymentRef())
                .merchantId(delivery.getMerchantId())
                .url(delivery.getUrl())
                .status(delivery.getStatus().name())
                .attemptCount(delivery.getAttemptCount())
                .lastError(delivery.getLastError())
                .lastAttemptAt(delivery.getLastAttemptAt())
                .nextRetryAt(delivery.getNextRetryAt())
                .createdAt(delivery.getCreatedAt())
                .updatedAt(delivery.getUpdatedAt())
                .build();
    }
}

