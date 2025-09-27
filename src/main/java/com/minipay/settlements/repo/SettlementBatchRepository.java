package com.minipay.settlements.repo;

import com.minipay.settlements.domain.SettlementBatch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface SettlementBatchRepository extends JpaRepository<SettlementBatch, Long> {
    
    Optional<SettlementBatch> findBySettlementRef(String settlementRef);
    
    @Query("SELECT s FROM SettlementBatch s WHERE " +
           "(:merchantId IS NULL OR s.merchant.merchantId = :merchantId) AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:startDate IS NULL OR s.periodStart >= :startDate) AND " +
           "(:endDate IS NULL OR s.periodEnd <= :endDate)")
    Page<SettlementBatch> findByFilters(@Param("merchantId") String merchantId,
                                       @Param("status") SettlementBatch.SettlementStatus status,
                                       @Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate,
                                       Pageable pageable);
    
    @Query("SELECT COUNT(s) > 0 FROM SettlementBatch s WHERE s.merchant.id = :merchantId AND " +
           "s.periodStart <= :endDate AND s.periodEnd >= :startDate")
    boolean existsOverlappingPeriod(@Param("merchantId") Long merchantId,
                                   @Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate);
}
