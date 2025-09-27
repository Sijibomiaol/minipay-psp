package com.minipay.webhooks.scheduler;

import com.minipay.webhooks.service.WebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebhookScheduler {
    
    private final WebhookService webhookService;
    
    @Scheduled(fixedRate = 30000)
    public void processPendingWebhooks() {
        try {
            webhookService.processPendingWebhooks();
        } catch (Exception e) {
            log.error("Error processing pending webhooks", e);
        }
    }
    
    @Scheduled(fixedRate = 300000)
    public void retryFailedWebhooks() {
        try {
            webhookService.retryFailedWebhooks();
        } catch (Exception e) {
            log.error("Error retrying failed webhooks", e);
        }
    }
}

