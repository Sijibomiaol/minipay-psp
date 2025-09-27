package com.minipay.settlements.service;

import com.minipay.settlements.api.dto.SettlementBatchResponse;
import com.minipay.settlements.api.dto.SettlementGenerationRequest;
import com.minipay.settlements.api.dto.SettlementListResponse;
import com.minipay.settlements.domain.SettlementBatch;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface SettlementService {
    SettlementBatchResponse generateSettlement(SettlementGenerationRequest request);
    SettlementBatchResponse getSettlement(String settlementRef);
    SettlementListResponse getSettlements(String merchantId, String status, 
                                        LocalDate startDate, LocalDate endDate, Pageable pageable);

}

