package com.minipay.settlements.service.impl;

import com.minipay.merchants.domain.Merchant;
import com.minipay.merchants.service.MerchantService;
import com.minipay.payments.domain.Payment;
import com.minipay.payments.repo.PaymentRepository;
import com.minipay.settlements.api.dto.SettlementBatchResponse;
import com.minipay.settlements.api.dto.SettlementGenerationRequest;
import com.minipay.settlements.api.dto.SettlementListResponse;
import com.minipay.settlements.domain.SettlementBatch;
import com.minipay.settlements.domain.SettlementItem;
import com.minipay.settlements.repo.SettlementBatchRepository;
import com.minipay.settlements.repo.SettlementItemRepository;
import com.minipay.settlements.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SettlementServiceImpl implements SettlementService {
    
    private final SettlementBatchRepository settlementBatchRepository;
    private final SettlementItemRepository settlementItemRepository;
    private final PaymentRepository paymentRepository;
    private final MerchantService merchantService;
    
    @Override
    @Transactional
    public SettlementBatchResponse generateSettlement(SettlementGenerationRequest request) {
        LocalDate fromDate = request.getFrom();
        LocalDate toDate = request.getTo();
        
        if (fromDate.isAfter(toDate)) {
            throw new RuntimeException("From date cannot be after to date");
        }
        

        List<Merchant> merchants = getMerchantsToProcess(request.getMerchantId());
        
        SettlementBatchResponse response = null;
        
        for (Merchant merchant : merchants) {

            if (settlementBatchRepository.existsOverlappingPeriod(merchant.getId(), fromDate, toDate)) {
                throw new RuntimeException("Settlement already exists for merchant " + 
                        merchant.getMerchantId() + " in the specified period");
            }
            

            List<Payment> successfulPayments = getSuccessfulPayments(merchant, fromDate, toDate);
            
            if (successfulPayments.isEmpty()) {
                continue; // Skip if no successful payments
            }
            

            SettlementBatch settlementBatch = createSettlementBatch(merchant, fromDate, toDate, successfulPayments);
            settlementBatch = settlementBatchRepository.save(settlementBatch);
            

            createSettlementItems(settlementBatch, successfulPayments);
            

            if (response == null) {
                response = SettlementBatchResponse.fromEntity(settlementBatch);
            }
        }
        
        if (response == null) {
            throw new RuntimeException("No settlements generated for the specified period");
        }
        
        return response;
    }
    
    @Override
    public SettlementBatchResponse getSettlement(String settlementRef) {
        SettlementBatch settlement = settlementBatchRepository.findBySettlementRef(settlementRef)
                .orElseThrow(() -> new RuntimeException("Settlement not found: " + settlementRef));
        return SettlementBatchResponse.fromEntity(settlement);
    }
    
    @Override
    public SettlementListResponse getSettlements(String merchantId, String status, 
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
        
        return SettlementListResponse.builder()
                .settlements(settlementPage.getContent().stream()
                        .map(SettlementBatchResponse::fromEntity)
                        .toList())
                .page(settlementPage.getNumber())
                .size(settlementPage.getSize())
                .totalElements(settlementPage.getTotalElements())
                .totalPages(settlementPage.getTotalPages())
                .first(settlementPage.isFirst())
                .last(settlementPage.isLast())
                .build();
    }
    

    
    private List<Merchant> getMerchantsToProcess(String merchantId) {
        if (merchantId != null && !merchantId.trim().isEmpty()) {
            return List.of(merchantService.getMerchantEntity(merchantId));
        }
        

        return merchantService.getAllActiveMerchants();
    }
    
    private List<Payment> getSuccessfulPayments(Merchant merchant, LocalDate fromDate, LocalDate toDate) {
        LocalDateTime startDateTime = fromDate.atStartOfDay();
        LocalDateTime endDateTime = toDate.atTime(23, 59, 59);
        
        return paymentRepository.findByMerchantAndStatusAndDateRange(
                merchant.getMerchantId(),
                Payment.PaymentStatus.SUCCESS,
                startDateTime,
                endDateTime
        );
    }
    
    private SettlementBatch createSettlementBatch(Merchant merchant, LocalDate fromDate, LocalDate toDate, 
                                                List<Payment> payments) {

        int count = payments.size();
        BigDecimal transactionAmount = payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal msc = payments.stream()
                .map(p -> p.getMsc() != null ? p.getMsc() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal vatAmount = payments.stream()
                .map(p -> p.getVatAmount() != null ? p.getVatAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal processorFee = payments.stream()
                .map(p -> p.getProcessorFee() != null ? p.getProcessorFee() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal processorVat = payments.stream()
                .map(p -> p.getProcessorVat() != null ? p.getProcessorVat() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal payableVat = payments.stream()
                .map(p -> p.getPayableVat() != null ? p.getPayableVat() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal amountPayable = payments.stream()
                .map(p -> p.getAmountPayable() != null ? p.getAmountPayable() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        

        BigDecimal income = msc.subtract(processorFee);
        
        return SettlementBatch.builder()
                .merchant(merchant)
                .periodStart(fromDate)
                .periodEnd(toDate)
                .count(count)
                .transactionAmount(transactionAmount)
                .msc(msc)
                .vatAmount(vatAmount)
                .processorFee(processorFee)
                .processorVat(processorVat)
                .income(income)
                .payableVat(payableVat)
                .amountPayable(amountPayable)
                .status(SettlementBatch.SettlementStatus.PENDING)
                .build();
    }
    
    private void createSettlementItems(SettlementBatch settlementBatch, List<Payment> payments) {
        List<SettlementItem> items = payments.stream()
                .map(payment -> SettlementItem.builder()
                        .batch(settlementBatch)
                        .payment(payment)
                        .amount(payment.getAmount())
                        .msc(payment.getMsc())
                        .vatAmount(payment.getVatAmount())
                        .processorFee(payment.getProcessorFee())
                        .processorVat(payment.getProcessorVat())
                        .amountPayable(payment.getAmountPayable())
                        .build())
                .toList();
        
        settlementItemRepository.saveAll(items);
    }
}
