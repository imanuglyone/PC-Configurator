package com.example.pcconfigurator.repository;

import com.example.pcconfigurator.entity.AuditLog;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    @EntityGraph(attributePaths = {"user"})
    List<AuditLog> findTop100ByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"user"})
    List<AuditLog> findTop100ByUser_IdOrderByCreatedAtDesc(Long userId);
}
