package com.example.pcconfigurator.service;

import com.example.pcconfigurator.entity.AuditLog;
import com.example.pcconfigurator.entity.User;
import com.example.pcconfigurator.repository.AuditLogRepository;
import com.example.pcconfigurator.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @Transactional
    public void logByEmail(String email, String action, String entityType, Long entityId, String details) {
        User user = null;
        if (email != null) {
            user = userRepository.findByEmailIgnoreCase(email).orElse(null);
        }
        log(user, action, entityType, entityId, details);
    }

    @Transactional
    public void log(User user, String action, String entityType, Long entityId, String details) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUser(user);
        auditLog.setAction(action);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setDetails(details);
        auditLog.setCreatedAt(LocalDateTime.now());
        auditLogRepository.save(auditLog);
        log.info("AUDIT action={} entityType={} entityId={} user={}", action, entityType, entityId,
            user != null ? user.getEmail() : "system");
    }

    @Transactional(readOnly = true)
    public List<AuditLog> latestForUser(Long userId) {
        return auditLogRepository.findTop100ByUser_IdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> latestAll() {
        return auditLogRepository.findTop100ByOrderByCreatedAtDesc();
    }
}
