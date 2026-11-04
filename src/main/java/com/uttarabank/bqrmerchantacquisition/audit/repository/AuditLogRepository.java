package com.uttarabank.bqrmerchantacquisition.audit.repository;

import com.uttarabank.bqrmerchantacquisition.audit.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long>, JpaSpecificationExecutor<AuditLog> {

    List<AuditLog> findTop50ByOrderByTimestampDesc();

    List<AuditLog> findByUsernameOrderByTimestampDesc(String username);

    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.timestamp >= :startOfDay AND a.timestamp <= :endOfDay")
    long countEventsToday(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);

    @Query("SELECT COUNT(DISTINCT a.username) FROM AuditLog a WHERE a.timestamp >= :startOfDay AND a.timestamp <= :endOfDay AND a.username <> 'SYSTEM'")
    long countActiveUsersToday(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);

    @Query("SELECT COUNT(a) FROM AuditLog a WHERE UPPER(a.action) LIKE '%LOGIN%' OR UPPER(a.action) LIKE '%USER%' OR UPPER(a.action) LIKE '%ROLE%' OR UPPER(a.action) LIKE '%PASSWORD%' OR UPPER(a.action) LIKE '%SECURITY%'")
    long countSecurityAndAdminEvents();
}
