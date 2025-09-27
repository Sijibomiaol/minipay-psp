package com.minipay.audit.service;

import com.minipay.audit.domain.AuditLog;
import com.minipay.audit.repo.AuditLogRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {
    
    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;
    
    public void logAction(String entityType, String entityId, AuditLog.ActionType action,
                         Long userId, String username, Object oldValues, Object newValues,
                         String ipAddress, String userAgent) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(action)
                    .userId(userId)
                    .username(username)
                    .oldValues(serializeValues(oldValues))
                    .newValues(serializeValues(newValues))
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .build();
            
            auditLogRepository.save(auditLog);
            log.debug("Audit log created for {} {} on {}", action, entityType, entityId);
            
        } catch (Exception e) {
            log.error("Failed to create audit log for {} {} on {}: {}", 
                     action, entityType, entityId, e.getMessage());
        }
    }
    
    public void logAction(String entityType, String entityId, AuditLog.ActionType action,
                         Long userId, String username) {
        logAction(entityType, entityId, action, userId, username, null, null, null, null);
    }
    
    public Page<AuditLog> getAuditLogs(String entityType, String entityId, Pageable pageable) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId, pageable);
    }
    
    public Page<AuditLog> getAuditLogsByUser(Long userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable);
    }
    
    public Page<AuditLog> getAuditLogsByUsername(String username, Pageable pageable) {
        return auditLogRepository.findByUsername(username, pageable);
    }
    
    public Page<AuditLog> getAuditLogs(String entityType, AuditLog.ActionType action,
                                      LocalDateTime startDate, LocalDateTime endDate,
                                      Pageable pageable) {
        return auditLogRepository.findByFilters(entityType, action, startDate, endDate, pageable);
    }
    
    private String serializeValues(Object values) {
        if (values == null) {
            return null;
        }
        
        try {
            if (values instanceof Map) {
                return objectMapper.writeValueAsString(values);
            } else {
                return objectMapper.writeValueAsString(values);
            }
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize values for audit log: {}", e.getMessage());
            return values.toString();
        }
    }
}

