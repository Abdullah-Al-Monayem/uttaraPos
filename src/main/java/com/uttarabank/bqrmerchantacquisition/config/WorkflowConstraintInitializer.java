package com.uttarabank.bqrmerchantacquisition.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WorkflowConstraintInitializer {

    private final JdbcTemplate jdbcTemplate;

    @EventListener(ApplicationReadyEvent.class)
    public void ensureStatusConstraints() {
        try {
            log.info("Verifying SQL Server check constraints for 2-stage workflow...");
            jdbcTemplate.execute(
                "IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_BQR_APPS_STATUS') " +
                "BEGIN ALTER TABLE bqr_applications DROP CONSTRAINT CK_BQR_APPS_STATUS; END"
            );
            jdbcTemplate.execute(
                "ALTER TABLE bqr_applications ADD CONSTRAINT CK_BQR_APPS_STATUS CHECK (" +
                "status IN ('DRAFT', 'SUBMITTED', 'AUTHORIZED_BY_BRANCH', 'REJECTED', 'APPROVED', 'SENT_TO_VENDOR', 'DISPATCHED', 'RECEIVED_BY_BRANCH', 'ACKNOWLEDGMENT_UPLOADED', 'QR_CODE_UPLOADED', 'QR_CODE_DOWNLOADED')" +
                ")"
            );

            jdbcTemplate.execute(
                "IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_TERMINALS_STATUS') " +
                "BEGIN ALTER TABLE terminals DROP CONSTRAINT CK_TERMINALS_STATUS; END"
            );
            jdbcTemplate.execute(
                "ALTER TABLE terminals ADD CONSTRAINT CK_TERMINALS_STATUS CHECK (" +
                "terminal_status IN ('PENDING_APPROVAL', 'AUTHORIZED_BY_BRANCH', 'APPROVED', 'SENT_TO_VENDOR', 'DISPATCHED', 'RECEIVED_BY_BRANCH', 'ACKNOWLEDGMENT_UPLOADED', 'QR_CODE_UPLOADED', 'QR_CODE_DOWNLOADED', 'REJECTED')" +
                ")"
            );
            log.info("SQL Server check constraints successfully verified and updated.");
        } catch (Exception ex) {
            log.debug("Workflow constraint initializer note: {}", ex.getMessage());
        }
    }
}
