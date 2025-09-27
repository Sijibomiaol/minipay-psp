package com.minipay.payments.api;

import com.minipay.payments.api.dto.CreatePaymentRequest;
import com.minipay.payments.api.dto.PaymentListResponse;
import com.minipay.payments.api.dto.PaymentResponse;
import com.minipay.payments.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {
    
    private final PaymentService paymentService;
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MERCHANT_USER')")
    public ResponseEntity<PaymentResponse> createPayment(
            @RequestParam String merchantId,
            @Valid @RequestBody CreatePaymentRequest request) {
        PaymentResponse response = paymentService.createPayment(merchantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{paymentRef}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MAKER') or hasRole('CHECKER') or hasRole('MERCHANT_USER')")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable String paymentRef) {
        PaymentResponse response = paymentService.getPayment(paymentRef);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MAKER') or hasRole('CHECKER')")
    public ResponseEntity<PaymentListResponse> getPayments(
            @RequestParam(required = false) String merchantId,
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        PaymentListResponse response = paymentService.getPayments(
                merchantId, channel, status, startDate, endDate, pageable);
        return ResponseEntity.ok(response);
    }
}
