package com.uttarabank.bqrmerchantacquisition.audit.service;

import com.uttarabank.bqrmerchantacquisition.audit.domain.AuditLog;
import com.uttarabank.bqrmerchantacquisition.audit.dto.AuditFilterDTO;
import com.uttarabank.bqrmerchantacquisition.audit.dto.AuditMetricsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.ByteArrayInputStream;
import java.util.List;

public interface AuditService {
    void log(String username, String action, String entityName, String entityId, String details);

    void log(String username, String action, String entityName, String entityId, String details, String ipAddress);

    List<AuditLog> getRecentLogs();

    Page<AuditLog> getLogs(AuditFilterDTO filter, Pageable pageable);

    List<AuditLog> getLogsForExport(AuditFilterDTO filter);

    AuditMetricsDTO getMetrics();

    ByteArrayInputStream exportToExcel(AuditFilterDTO filter);
}
