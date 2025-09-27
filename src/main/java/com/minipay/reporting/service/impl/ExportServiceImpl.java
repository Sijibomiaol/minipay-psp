package com.minipay.reporting.service.impl;

import com.minipay.payments.domain.Payment;
import com.minipay.payments.repo.PaymentRepository;
import com.minipay.reporting.api.dto.SettlementReportDto;
import com.minipay.reporting.api.dto.TransactionReportDto;
import com.minipay.reporting.service.ExportService;
import com.minipay.settlements.domain.SettlementBatch;
import com.minipay.settlements.repo.SettlementBatchRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExportServiceImpl implements ExportService {
    
    private final PaymentRepository paymentRepository;
    private final SettlementBatchRepository settlementBatchRepository;
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @Override
    public ByteArrayOutputStream exportTransactionsToCsv(String merchantId, String channel, String status, 
                                                       LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        List<TransactionReportDto> transactions = getTransactionReportData(merchantId, channel, status, startDate, endDate, pageable);
        
        StringBuilder csv = new StringBuilder();
        csv.append("Payment Ref,Merchant ID,Merchant Name,Order ID,Amount,Currency,Channel,Status,")
           .append("MSC,VAT Amount,Processor Fee,Processor VAT,Payable VAT,Amount Payable,Customer ID,Created At,Updated At\n");
        
        for (TransactionReportDto transaction : transactions) {
            csv.append(escapeCsv(transaction.getPaymentRef())).append(",")
               .append(escapeCsv(transaction.getMerchantId())).append(",")
               .append(escapeCsv(transaction.getMerchantName())).append(",")
               .append(escapeCsv(transaction.getOrderId())).append(",")
               .append(transaction.getAmount()).append(",")
               .append(escapeCsv(transaction.getCurrency())).append(",")
               .append(escapeCsv(transaction.getChannel())).append(",")
               .append(escapeCsv(transaction.getStatus())).append(",")
               .append(transaction.getMsc()).append(",")
               .append(transaction.getVatAmount()).append(",")
               .append(transaction.getProcessorFee()).append(",")
               .append(transaction.getProcessorVat()).append(",")
               .append(transaction.getPayableVat()).append(",")
               .append(transaction.getAmountPayable()).append(",")
               .append(escapeCsv(transaction.getCustomerId())).append(",")
               .append(transaction.getCreatedAt() != null ? transaction.getCreatedAt().format(DATE_TIME_FORMATTER) : "").append(",")
               .append(transaction.getUpdatedAt() != null ? transaction.getUpdatedAt().format(DATE_TIME_FORMATTER) : "")
               .append("\n");
        }
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            outputStream.write(csv.toString().getBytes("UTF-8"));
        } catch (IOException e) {
            throw new RuntimeException("Error writing CSV data", e);
        }
        return outputStream;
    }
    
    @Override
    public ByteArrayOutputStream exportTransactionsToExcel(String merchantId, String channel, String status, 
                                                         LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        List<TransactionReportDto> transactions = getTransactionReportData(merchantId, channel, status, startDate, endDate, pageable);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Transactions");
            

            Row headerRow = sheet.createRow(0);
            String[] headers = {"Payment Ref", "Merchant ID", "Merchant Name", "Order ID", "Amount", "Currency", 
                              "Channel", "Status", "MSC", "VAT Amount", "Processor Fee", "Processor VAT", 
                              "Payable VAT", "Amount Payable", "Customer ID", "Created At", "Updated At"};
            
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            

            int rowNum = 1;
            for (TransactionReportDto transaction : transactions) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(transaction.getPaymentRef());
                row.createCell(1).setCellValue(transaction.getMerchantId());
                row.createCell(2).setCellValue(transaction.getMerchantName());
                row.createCell(3).setCellValue(transaction.getOrderId());
                row.createCell(4).setCellValue(transaction.getAmount().doubleValue());
                row.createCell(5).setCellValue(transaction.getCurrency());
                row.createCell(6).setCellValue(transaction.getChannel());
                row.createCell(7).setCellValue(transaction.getStatus());
                row.createCell(8).setCellValue(transaction.getMsc().doubleValue());
                row.createCell(9).setCellValue(transaction.getVatAmount().doubleValue());
                row.createCell(10).setCellValue(transaction.getProcessorFee().doubleValue());
                row.createCell(11).setCellValue(transaction.getProcessorVat().doubleValue());
                row.createCell(12).setCellValue(transaction.getPayableVat().doubleValue());
                row.createCell(13).setCellValue(transaction.getAmountPayable().doubleValue());
                row.createCell(14).setCellValue(transaction.getCustomerId());
                row.createCell(15).setCellValue(transaction.getCreatedAt() != null ? 
                        transaction.getCreatedAt().format(DATE_TIME_FORMATTER) : "");
                row.createCell(16).setCellValue(transaction.getUpdatedAt() != null ? 
                        transaction.getUpdatedAt().format(DATE_TIME_FORMATTER) : "");
            }
            

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream;
            
        } catch (IOException e) {
            throw new RuntimeException("Error creating Excel file", e);
        }
    }
    
    @Override
    public ByteArrayOutputStream exportSettlementsToCsv(String merchantId, String status, 
                                                      LocalDate startDate, LocalDate endDate, Pageable pageable) {
        List<SettlementReportDto> settlements = getSettlementReportData(merchantId, status, startDate, endDate, pageable);
        
        StringBuilder csv = new StringBuilder();
        csv.append("Settlement Ref,Merchant ID,Merchant Name,Period Start,Period End,Count,")
           .append("Transaction Amount,MSC,VAT Amount,Processor Fee,Processor VAT,Income,")
           .append("Payable VAT,Amount Payable,Status,Created At\n");
        
        for (SettlementReportDto settlement : settlements) {
            csv.append(escapeCsv(settlement.getSettlementRef())).append(",")
               .append(escapeCsv(settlement.getMerchantId())).append(",")
               .append(escapeCsv(settlement.getMerchantName())).append(",")
               .append(settlement.getPeriodStart().format(DATE_FORMATTER)).append(",")
               .append(settlement.getPeriodEnd().format(DATE_FORMATTER)).append(",")
               .append(settlement.getCount()).append(",")
               .append(settlement.getTransactionAmount()).append(",")
               .append(settlement.getMsc()).append(",")
               .append(settlement.getVatAmount()).append(",")
               .append(settlement.getProcessorFee()).append(",")
               .append(settlement.getProcessorVat()).append(",")
               .append(settlement.getIncome()).append(",")
               .append(settlement.getPayableVat()).append(",")
               .append(settlement.getAmountPayable()).append(",")
               .append(escapeCsv(settlement.getStatus())).append(",")
               .append(settlement.getCreatedAt() != null ? settlement.getCreatedAt().format(DATE_TIME_FORMATTER) : "")
               .append("\n");
        }
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            outputStream.write(csv.toString().getBytes("UTF-8"));
        } catch (IOException e) {
            throw new RuntimeException("Error writing CSV data", e);
        }
        return outputStream;
    }
    
    @Override
    public ByteArrayOutputStream exportSettlementsToExcel(String merchantId, String status, 
                                                        LocalDate startDate, LocalDate endDate, Pageable pageable) {
        List<SettlementReportDto> settlements = getSettlementReportData(merchantId, status, startDate, endDate, pageable);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Settlements");
            

            Row headerRow = sheet.createRow(0);
            String[] headers = {"Settlement Ref", "Merchant ID", "Merchant Name", "Period Start", "Period End", 
                              "Count", "Transaction Amount", "MSC", "VAT Amount", "Processor Fee", "Processor VAT", 
                              "Income", "Payable VAT", "Amount Payable", "Status", "Created At"};
            
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            

            int rowNum = 1;
            for (SettlementReportDto settlement : settlements) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(settlement.getSettlementRef());
                row.createCell(1).setCellValue(settlement.getMerchantId());
                row.createCell(2).setCellValue(settlement.getMerchantName());
                row.createCell(3).setCellValue(settlement.getPeriodStart().format(DATE_FORMATTER));
                row.createCell(4).setCellValue(settlement.getPeriodEnd().format(DATE_FORMATTER));
                row.createCell(5).setCellValue(settlement.getCount());
                row.createCell(6).setCellValue(settlement.getTransactionAmount().doubleValue());
                row.createCell(7).setCellValue(settlement.getMsc().doubleValue());
                row.createCell(8).setCellValue(settlement.getVatAmount().doubleValue());
                row.createCell(9).setCellValue(settlement.getProcessorFee().doubleValue());
                row.createCell(10).setCellValue(settlement.getProcessorVat().doubleValue());
                row.createCell(11).setCellValue(settlement.getIncome().doubleValue());
                row.createCell(12).setCellValue(settlement.getPayableVat().doubleValue());
                row.createCell(13).setCellValue(settlement.getAmountPayable().doubleValue());
                row.createCell(14).setCellValue(settlement.getStatus());
                row.createCell(15).setCellValue(settlement.getCreatedAt() != null ? 
                        settlement.getCreatedAt().format(DATE_TIME_FORMATTER) : "");
            }
            

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream;
            
        } catch (IOException e) {
            throw new RuntimeException("Error creating Excel file", e);
        }
    }
    
    private List<TransactionReportDto> getTransactionReportData(String merchantId, String channel, String status, 
                                                              LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        Payment.PaymentChannel channelEnum = null;
        if (channel != null && !channel.trim().isEmpty()) {
            try {
                channelEnum = Payment.PaymentChannel.valueOf(channel.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid channel: " + channel);
            }
        }
        
        Payment.PaymentStatus statusEnum = null;
        if (status != null && !status.trim().isEmpty()) {
            try {
                statusEnum = Payment.PaymentStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid status: " + status);
            }
        }
        
        Page<Payment> paymentPage = paymentRepository.findByFilters(
                merchantId, channelEnum, statusEnum, startDate, endDate, pageable);
        
        return paymentPage.getContent().stream()
                .map(this::mapToTransactionReportDto)
                .toList();
    }
    
    private List<SettlementReportDto> getSettlementReportData(String merchantId, String status, 
                                                            LocalDate startDate, LocalDate endDate, Pageable pageable) {
        SettlementBatch.SettlementStatus statusEnum = null;
        if (status != null && !status.trim().isEmpty()) {
            try {
                statusEnum = SettlementBatch.SettlementStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid status: " + status);
            }
        }
        
        Page<SettlementBatch> settlementPage = settlementBatchRepository.findByFilters(
                merchantId, statusEnum, startDate, endDate, pageable);
        
        return settlementPage.getContent().stream()
                .map(this::mapToSettlementReportDto)
                .toList();
    }
    
    private TransactionReportDto mapToTransactionReportDto(Payment payment) {
        return TransactionReportDto.builder()
                .paymentRef(payment.getPaymentRef())
                .merchantId(payment.getMerchant().getMerchantId())
                .merchantName(payment.getMerchant().getName())
                .orderId(payment.getOrderId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .channel(payment.getChannel().name())
                .status(payment.getStatus().name())
                .msc(payment.getMsc())
                .vatAmount(payment.getVatAmount())
                .processorFee(payment.getProcessorFee())
                .processorVat(payment.getProcessorVat())
                .payableVat(payment.getPayableVat())
                .amountPayable(payment.getAmountPayable())
                .customerId(payment.getCustomerId())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
    
    private SettlementReportDto mapToSettlementReportDto(SettlementBatch settlement) {
        return SettlementReportDto.builder()
                .settlementRef(settlement.getSettlementRef())
                .merchantId(settlement.getMerchant().getMerchantId())
                .merchantName(settlement.getMerchant().getName())
                .periodStart(settlement.getPeriodStart())
                .periodEnd(settlement.getPeriodEnd())
                .count(settlement.getCount())
                .transactionAmount(settlement.getTransactionAmount())
                .msc(settlement.getMsc())
                .vatAmount(settlement.getVatAmount())
                .processorFee(settlement.getProcessorFee())
                .processorVat(settlement.getProcessorVat())
                .income(settlement.getIncome())
                .payableVat(settlement.getPayableVat())
                .amountPayable(settlement.getAmountPayable())
                .status(settlement.getStatus().name())
                .createdAt(settlement.getCreatedAt())
                .build();
    }
    
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}

