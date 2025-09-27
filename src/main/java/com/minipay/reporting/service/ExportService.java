package com.minipay.reporting.service;

import com.minipay.reporting.api.dto.SettlementReportDto;
import com.minipay.reporting.api.dto.TransactionReportDto;
import org.springframework.data.domain.Pageable;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface ExportService {
    ByteArrayOutputStream exportTransactionsToCsv(String merchantId, String channel, String status, 
                                                LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    ByteArrayOutputStream exportTransactionsToExcel(String merchantId, String channel, String status, 
                                                  LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    ByteArrayOutputStream exportSettlementsToCsv(String merchantId, String status, 
                                                LocalDate startDate, LocalDate endDate, Pageable pageable);
    ByteArrayOutputStream exportSettlementsToExcel(String merchantId, String status, 
                                                  LocalDate startDate, LocalDate endDate, Pageable pageable);
}

