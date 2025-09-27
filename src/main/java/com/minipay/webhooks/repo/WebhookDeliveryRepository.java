package com.minipay.webhooks.repo;

import com.minipay.webhooks.domain.WebhookDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WebhookDeliveryRepository extends JpaRepository<WebhookDelivery, Long> {
    
    Optional<WebhookDelivery> findByPaymentRef(String paymentRef);
    
    @Query("SELECT w FROM WebhookDelivery w WHERE w.status IN ('PENDING', 'RETRYING') AND " +
           "(w.nextRetryAt IS NULL OR w.nextRetryAt <= :now) ORDER BY w.createdAt ASC")
    List<WebhookDelivery> findPendingDeliveries(@Param("now") LocalDateTime now);
    
    @Query("SELECT w FROM WebhookDelivery w WHERE w.merchantId = :merchantId AND " +
           "w.status IN ('PENDING', 'RETRYING', 'DELIVERED') ORDER BY w.createdAt DESC")
    List<WebhookDelivery> findByMerchantId(@Param("merchantId") String merchantId);
    
    @Query("SELECT w FROM WebhookDelivery w WHERE w.status = 'FAILED' AND " +
           "w.attemptCount >= :maxAttempts ORDER BY w.createdAt ASC")
    List<WebhookDelivery> findFailedDeliveries(@Param("maxAttempts") Integer maxAttempts);
}

