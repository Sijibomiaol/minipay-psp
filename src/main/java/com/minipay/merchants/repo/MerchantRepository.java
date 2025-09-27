package com.minipay.merchants.repo;

import com.minipay.merchants.domain.Merchant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {
    
    Optional<Merchant> findByMerchantId(String merchantId);
    Optional<Merchant> findByEmail(String email);
    Optional<Merchant> findByUserId(Long userId);
    boolean existsByMerchantId(String merchantId);
    boolean existsByEmail(String email);
    boolean existsByUserId(Long userId);
    
    @Query("SELECT m FROM Merchant m WHERE " +
           "(:name IS NULL OR m.name LIKE :name) AND " +
           "(:email IS NULL OR m.email LIKE :email) AND " +
           "(:status IS NULL OR m.status = :status)")
    Page<Merchant> findByFilters(@Param("name") String name, 
                                @Param("email") String email, 
                                @Param("status") Merchant.MerchantStatus status, 
                                Pageable pageable);
    
    List<Merchant> findByStatus(Merchant.MerchantStatus status);
}
