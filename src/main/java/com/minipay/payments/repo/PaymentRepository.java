package com.minipay.payments.repo;

import com.minipay.payments.domain.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    Optional<Payment> findByPaymentRef(String paymentRef);
    
    Optional<Payment> findByReferenceNumberAndMerchantMerchantId(String referenceNumber, String merchantId);
    
    @Query("SELECT p FROM Payment p WHERE p.merchant.merchantId = :merchantId AND p.status = :status AND " +
           "p.createdAt >= :startDate AND p.createdAt <= :endDate")
    List<Payment> findByMerchantAndStatusAndDateRange(@Param("merchantId") String merchantId,
                                                      @Param("status") Payment.PaymentStatus status,
                                                      @Param("startDate") LocalDateTime startDate,
                                                      @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT p FROM Payment p WHERE " +
           "(:merchantId IS NULL OR p.merchant.merchantId = :merchantId) AND " +
           "(:channel IS NULL OR p.channel = :channel) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:startDate IS NULL OR p.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR p.createdAt <= :endDate)")
    Page<Payment> findByFilters(@Param("merchantId") String merchantId,
                               @Param("channel") Payment.PaymentChannel channel,
                               @Param("status") Payment.PaymentStatus status,
                               @Param("startDate") LocalDateTime startDate,
                               @Param("endDate") LocalDateTime endDate,
                               Pageable pageable);
}
