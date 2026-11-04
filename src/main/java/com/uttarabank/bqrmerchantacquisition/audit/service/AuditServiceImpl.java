package com.uttarabank.bqrmerchantacquisition.audit.service;

import com.uttarabank.bqrmerchantacquisition.audit.domain.AuditLog;
import com.uttarabank.bqrmerchantacquisition.audit.dto.AuditFilterDTO;
import com.uttarabank.bqrmerchantacquisition.audit.dto.AuditMetricsDTO;
import com.uttarabank.bqrmerchantacquisition.audit.repository.AuditLogRepository;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import jakarta.persistence.criteria.Predicate;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // Both overloads must be @Async themselves, each calling the shared private doLog() helper directly -
    // NOT delegating to one another. A call from one public method of this class to another public method
    // on "this" is a self-invocation that bypasses Spring's AOP proxy entirely, silently ignoring @Async
    // (and @Transactional) on the target - the original code had the 5-arg overload call the 6-arg one via
    // a plain `this.log(...)`, which meant the audit write actually ran synchronously, inside whatever
    // transaction the caller happened to be in. If that write then failed (e.g. a value too long for its
    // column) the failure was swallowed here, but the caller's transaction had already been marked
    // rollback-only by Hibernate, surfacing later as a confusing UnexpectedRollbackException on an
    // unrelated commit - e.g. QrServiceImpl.uploadQr() failing whenever applicationNo + " / " + terminalName
    // exceeded entity_id's 50-character column limit.
    @Override
    @org.springframework.scheduling.annotation.Async
    public void log(String username, String action, String entityName, String entityId, String details) {
        doLog(username, action, entityName, entityId, details, null);
    }

    @Override
    @org.springframework.scheduling.annotation.Async
    public void log(String username, String action, String entityName, String entityId, String details, String ipAddress) {
        doLog(username, action, entityName, entityId, details, ipAddress);
    }

    private void doLog(String username, String action, String entityName, String entityId, String details, String ipAddress) {
        try {
            String resolvedIp = resolveClientIp(ipAddress);
            AuditLog auditLog = AuditLog.builder()
                    .username(truncate(username != null ? username : "SYSTEM", 100))
                    .action(truncate(action != null ? action.toUpperCase() : "UNKNOWN", 100))
                    .entityName(truncate(entityName, 100))
                    .entityId(truncate(entityId, 50))
                    .details(truncate(details, 1000))
                    .ipAddress(truncate(resolvedIp, 50))
                    .timestamp(LocalDateTime.now())
                    .build();
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.warn("Failed to persist audit log entry for user '{}' action '{}': {}", username, action, e.getMessage());
        }
    }

    // Defensive backstop so a long constructed string (e.g. "applicationNo / terminalName") can never
    // fail the insert with a data-truncation error - matches each AuditLog column's own @Column length.
    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }

    private String resolveClientIp(String providedIp) {
        if (providedIp != null && !providedIp.isBlank() && !"UNKNOWN".equalsIgnoreCase(providedIp)) {
            return normalizeIp(providedIp);
        }

        try {
            org.springframework.web.context.request.ServletRequestAttributes attributes =
                    (org.springframework.web.context.request.ServletRequestAttributes) org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                jakarta.servlet.http.HttpServletRequest request = attributes.getRequest();
                String[] headers = {
                        "X-Forwarded-For",
                        "X-Real-IP",
                        "Proxy-Client-IP",
                        "WL-Proxy-Client-IP",
                        "HTTP_CLIENT_IP",
                        "HTTP_X_FORWARDED_FOR"
                };

                for (String header : headers) {
                    String ip = request.getHeader(header);
                    if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
                        return normalizeIp(ip.split(",")[0].trim());
                    }
                }

                String remoteAddr = request.getRemoteAddr();
                if (remoteAddr != null && !remoteAddr.isBlank()) {
                    return normalizeIp(remoteAddr);
                }
            }
        } catch (Exception ignored) {
        }

        return "127.0.0.1";
    }

    private String normalizeIp(String ip) {
        if (ip == null || ip.isBlank()) {
            return "127.0.0.1";
        }
        ip = ip.trim();
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "127.0.0.1";
        }
        return ip;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getRecentLogs() {
        return auditLogRepository.findTop50ByOrderByTimestampDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> getLogs(AuditFilterDTO filter, Pageable pageable) {
        Specification<AuditLog> spec = buildSpecification(filter);
        return auditLogRepository.findAll(spec, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsForExport(AuditFilterDTO filter) {
        Specification<AuditLog> spec = buildSpecification(filter);
        return auditLogRepository.findAll(spec);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditMetricsDTO getMetrics() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);

        long total = auditLogRepository.count();
        long today = auditLogRepository.countEventsToday(startOfDay, endOfDay);
        long securityAndAdmin = auditLogRepository.countSecurityAndAdminEvents();
        long activeUsers = auditLogRepository.countActiveUsersToday(startOfDay, endOfDay);

        return AuditMetricsDTO.builder()
                .totalEvents(total)
                .todayEvents(today)
                .securityAndAdminEvents(securityAndAdmin)
                .activeUsersToday(activeUsers)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ByteArrayInputStream exportToExcel(AuditFilterDTO filter) {
        List<AuditLog> logs = getLogsForExport(filter);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Audit Logs");

            // Header Style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerFont.setFontHeightInPoints((short) 11);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Date Time Formatter
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            // Headers
            String[] headers = {"SL", "Timestamp", "User / Actor", "Action", "Module / Entity", "Entity ID", "Details", "IP Address"};
            Row headerRow = sheet.createRow(0);
            headerRow.setHeightInPoints(24);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data Rows
            int rowIdx = 1;
            for (AuditLog log : logs) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(rowIdx - 1);
                row.createCell(1).setCellValue(log.getTimestamp() != null ? log.getTimestamp().format(formatter) : "N/A");
                row.createCell(2).setCellValue(log.getUsername() != null ? log.getUsername() : "SYSTEM");
                row.createCell(3).setCellValue(log.getAction() != null ? log.getAction() : "N/A");
                row.createCell(4).setCellValue(log.getEntityName() != null ? log.getEntityName() : "N/A");
                row.createCell(5).setCellValue(log.getEntityId() != null ? log.getEntityId() : "N/A");
                row.createCell(6).setCellValue(log.getDetails() != null ? log.getDetails() : "");
                row.createCell(7).setCellValue(log.getIpAddress() != null ? log.getIpAddress() : "N/A");
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new BusinessException("Failed to generate Audit Log Excel export: " + e.getMessage());
        }
    }

    // A leading-wildcard LIKE (needed for free-text "contains" search) can never use an index,
    // so the 6-column OR search below always scans every row it's allowed to see. That's fine
    // at today's volume, but audit_logs is a 3-year-retention table expected to reach tens of
    // millions of rows - an unbounded free-text search at that size would scan the entire table.
    // The timestamp column IS indexed (IX_AUDIT_LOGS_TIMESTAMP), so whenever a free-text search
    // is used without an explicit date range, one is applied automatically: SQL Server seeks the
    // date range via the index first, then only scans that (small) window for the text match,
    // instead of the whole table. This is invisible to the caller - explicit date filters (if
    // provided) are always honored as-is; this only fills the gap when none were given.
    private static final int DEFAULT_SEARCH_WINDOW_DAYS = 90;

    private Specification<AuditLog> buildSpecification(AuditFilterDTO filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter != null) {
                if (filter.getStartDate() != null) {
                    predicates.add(cb.greaterThanOrEqualTo(root.get("timestamp"), filter.getStartDate().atStartOfDay()));
                } else if (filter.getSearchTerm() != null && !filter.getSearchTerm().isBlank()) {
                    predicates.add(cb.greaterThanOrEqualTo(root.get("timestamp"),
                            LocalDate.now().minusDays(DEFAULT_SEARCH_WINDOW_DAYS).atStartOfDay()));
                }
                if (filter.getEndDate() != null) {
                    predicates.add(cb.lessThanOrEqualTo(root.get("timestamp"), filter.getEndDate().atTime(LocalTime.MAX)));
                }
                if (filter.getUsername() != null && !filter.getUsername().isBlank()) {
                    predicates.add(cb.like(cb.lower(root.get("username")), "%" + filter.getUsername().toLowerCase().trim() + "%"));
                }
                if (filter.getAction() != null && !filter.getAction().isBlank()) {
                    predicates.add(cb.equal(cb.upper(root.get("action")), filter.getAction().toUpperCase().trim()));
                }
                if (filter.getEntityName() != null && !filter.getEntityName().isBlank()) {
                    predicates.add(cb.equal(cb.upper(root.get("entityName")), filter.getEntityName().toUpperCase().trim()));
                }
                if (filter.getSearchTerm() != null && !filter.getSearchTerm().isBlank()) {
                    String term = "%" + filter.getSearchTerm().toLowerCase().trim() + "%";
                    Predicate searchPredicate = cb.or(
                            cb.like(cb.lower(root.get("username")), term),
                            cb.like(cb.lower(root.get("action")), term),
                            cb.like(cb.lower(root.get("entityName")), term),
                            cb.like(cb.lower(root.get("entityId")), term),
                            cb.like(cb.lower(root.get("details")), term),
                            cb.like(cb.lower(root.get("ipAddress")), term)
                    );
                    predicates.add(searchPredicate);
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
