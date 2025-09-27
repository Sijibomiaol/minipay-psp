package com.minipay.settlements.api;

import com.minipay.settlements.api.dto.SettlementBatchResponse;
import com.minipay.settlements.api.dto.SettlementGenerationRequest;
import com.minipay.settlements.api.dto.SettlementListResponse;
import com.minipay.settlements.service.SettlementService;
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

import java.time.LocalDate;

@RestController
@RequestMapping("/settlements")
@RequiredArgsConstructor
public class SettlementController {
    
    private final SettlementService settlementService;
    
    @PostMapping("/generate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MAKER')")
    public ResponseEntity<SettlementBatchResponse> generateSettlement(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String merchantId) {
        
        SettlementGenerationRequest request = new SettlementGenerationRequest();
        request.setFrom(from);
        request.setTo(to);
        request.setMerchantId(merchantId);
        
        SettlementBatchResponse response = settlementService.generateSettlement(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MAKER') or hasRole('CHECKER')")
    public ResponseEntity<SettlementListResponse> getSettlements(
            @RequestParam(required = false) String merchantId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        SettlementListResponse response = settlementService.getSettlements(
                merchantId, status, startDate, endDate, pageable);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{settlementRef}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MAKER') or hasRole('CHECKER')")
    public ResponseEntity<SettlementBatchResponse> getSettlement(@PathVariable String settlementRef) {
        SettlementBatchResponse response = settlementService.getSettlement(settlementRef);
        return ResponseEntity.ok(response);
    }
}
