package com.minipay.reporting.api;

import com.minipay.reporting.service.ExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {
    
    private final ExportService exportService;
    
    @GetMapping("/transactions")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MAKER') or hasRole('CHECKER')")
    public ResponseEntity<byte[]> exportTransactions(
            @RequestParam(required = false) String merchantId,
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "1000") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "CSV") String format) {
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        ByteArrayOutputStream outputStream;
        String filename;
        MediaType mediaType;
        
        if ("XLSX".equalsIgnoreCase(format)) {
            outputStream = exportService.exportTransactionsToExcel(merchantId, channel, status, startDate, endDate, pageable);
            filename = "transactions_" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        } else {
            outputStream = exportService.exportTransactionsToCsv(merchantId, channel, status, startDate, endDate, pageable);
            filename = "transactions_" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
            mediaType = MediaType.TEXT_PLAIN;
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType);
        headers.setContentDispositionFormData("attachment", filename);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(outputStream.toByteArray());
    }
    
    @GetMapping("/settlements")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MAKER') or hasRole('CHECKER')")
    public ResponseEntity<byte[]> exportSettlements(
            @RequestParam(required = false) String merchantId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "1000") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "CSV") String format) {
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        ByteArrayOutputStream outputStream;
        String filename;
        MediaType mediaType;
        
        if ("XLSX".equalsIgnoreCase(format)) {
            outputStream = exportService.exportSettlementsToExcel(merchantId, status, startDate, endDate, pageable);
            filename = "settlements_" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        } else {
            outputStream = exportService.exportSettlementsToCsv(merchantId, status, startDate, endDate, pageable);
            filename = "settlements_" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
            mediaType = MediaType.TEXT_PLAIN;
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType);
        headers.setContentDispositionFormData("attachment", filename);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(outputStream.toByteArray());
    }
}
