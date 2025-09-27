package com.minipay.payments.api;

import com.minipay.payments.api.dto.PaymentResponse;
import com.minipay.payments.api.dto.ProcessorCallbackRequest;
import com.minipay.payments.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/simulate")
@RequiredArgsConstructor
public class SimulationController {
    
    private final PaymentService paymentService;
    
    @PostMapping("/processor-callback")
    public ResponseEntity<PaymentResponse> processCallback(@Valid @RequestBody ProcessorCallbackRequest request) {
        PaymentResponse response = paymentService.processCallback(request);
        return ResponseEntity.ok(response);
    }
}
