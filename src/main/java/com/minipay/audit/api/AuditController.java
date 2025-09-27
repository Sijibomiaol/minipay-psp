package com.minipay.audit.api;

import com.minipay.audit.domain.AuditLog;
import com.minipay.audit.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
public class AuditController {
    
    private final AuditService auditService;
    
    @GetMapping("/logs")
    @PreAuthorize("hasRole('ADMIN') or hasRole('CHECKER')")
    public ResponseEntity<Page<AuditLog>> getAuditLogs(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String entityId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<AuditLog> auditLogs;
        
        if (entityType != null && entityId != null) {
            auditLogs = auditService.getAuditLogs(entityType, entityId, pageable);
        } else if (userId != null) {
            auditLogs = auditService.getAuditLogsByUser(userId, pageable);
        } else if (username != null) {
            auditLogs = auditService.getAuditLogsByUsername(username, pageable);
        } else {
            AuditLog.ActionType actionEnum = null;
            if (action != null) {
                try {
                    actionEnum = AuditLog.ActionType.valueOf(action.toUpperCase());
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest().build();
                }
            }
            auditLogs = auditService.getAuditLogs(entityType, actionEnum, startDate, endDate, pageable);
        }
        
        return ResponseEntity.ok(auditLogs);
    }
    
    @GetMapping("/logs/entity/{entityType}/{entityId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('CHECKER')")
    public ResponseEntity<Page<AuditLog>> getEntityAuditLogs(
            @PathVariable String entityType,
            @PathVariable String entityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<AuditLog> auditLogs = auditService.getAuditLogs(entityType, entityId, pageable);
        return ResponseEntity.ok(auditLogs);
    }
}

