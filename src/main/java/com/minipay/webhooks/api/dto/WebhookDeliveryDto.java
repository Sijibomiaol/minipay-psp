package com.minipay.webhooks.api.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class WebhookDeliveryDto {
    private Long id;
    private String paymentRef;
    private String merchantId;
    private String url;
    private String status;
    private Integer attemptCount;
    private String lastError;
    private LocalDateTime lastAttemptAt;
    private LocalDateTime nextRetryAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

