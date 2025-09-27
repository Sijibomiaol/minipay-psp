package com.minipay.webhooks.service;

import com.minipay.webhooks.api.dto.WebhookDeliveryDto;
import com.minipay.webhooks.api.dto.WebhookPayload;
import com.minipay.webhooks.domain.WebhookDelivery;

import java.util.List;

public interface WebhookService {
    void sendWebhook(String paymentRef, String merchantId, WebhookPayload payload);
    List<WebhookDeliveryDto> getWebhookDeliveries(String merchantId);
    WebhookDeliveryDto getWebhookDelivery(String paymentRef);
    void retryFailedWebhooks();
    void processPendingWebhooks();
}

