package com.minipay.webhooks.api;

import com.minipay.webhooks.api.dto.WebhookDeliveryDto;
import com.minipay.webhooks.service.WebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/webhooks")
@RequiredArgsConstructor
public class WebhookController {
    
    private final WebhookService webhookService;
    
    @GetMapping("/deliveries")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MAKER') or hasRole('CHECKER')")
    public ResponseEntity<List<WebhookDeliveryDto>> getWebhookDeliveries(
            @RequestParam String merchantId) {
        List<WebhookDeliveryDto> deliveries = webhookService.getWebhookDeliveries(merchantId);
        return ResponseEntity.ok(deliveries);
    }
    
    @GetMapping("/deliveries/{paymentRef}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MAKER') or hasRole('CHECKER')")
    public ResponseEntity<WebhookDeliveryDto> getWebhookDelivery(@PathVariable String paymentRef) {
        WebhookDeliveryDto delivery = webhookService.getWebhookDelivery(paymentRef);
        return ResponseEntity.ok(delivery);
    }
    
    @PostMapping("/retry")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MAKER')")
    public ResponseEntity<Void> retryFailedWebhooks() {
        webhookService.retryFailedWebhooks();
        return ResponseEntity.ok().build();
    }
}
