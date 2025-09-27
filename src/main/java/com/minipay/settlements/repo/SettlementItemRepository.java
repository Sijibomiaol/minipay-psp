package com.minipay.settlements.repo;

import com.minipay.settlements.domain.SettlementItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementItemRepository extends JpaRepository<SettlementItem, Long> {
    List<SettlementItem> findByBatchId(Long batchId);
}

