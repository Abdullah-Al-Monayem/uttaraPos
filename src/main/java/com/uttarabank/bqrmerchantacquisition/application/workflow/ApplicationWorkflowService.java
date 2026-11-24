package com.uttarabank.bqrmerchantacquisition.application.workflow;

import com.uttarabank.bqrmerchantacquisition.application.repository.BqrApplicationStatusHistoryRepository;
import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.BqrApplicationStatusHistory;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class ApplicationWorkflowService {

    // Terminals ready to receive a QR upload: the vendor generates the QR from
    // the ITCL export, so a terminal must have actually been exported
    // (SENT_TO_VENDOR) first - approval alone is not enough, no skipping the
    // export step.
    private static final Set<TerminalStatus> QR_UPLOAD_ELIGIBLE_STATUSES = EnumSet.of(
            TerminalStatus.SENT_TO_VENDOR, TerminalStatus.QR_CODE_UPLOADED, TerminalStatus.QR_CODE_DOWNLOADED);

    private final BqrApplicationStatusHistoryRepository historyRepository;
    private final AuditService auditService;

    public ApplicationWorkflowService(BqrApplicationStatusHistoryRepository historyRepository,
                                      @Lazy AuditService auditService) {
        this.historyRepository = historyRepository;
        this.auditService = auditService;
    }

    public void submitDraft(Application application, User submittedBy) {
        if (application.getStatus() != ApplicationStatus.DRAFT) {
            throw new BusinessException("Only DRAFT applications can be submitted.");
        }
        ApplicationStatus fromStatus = application.getStatus();
        application.setStatus(ApplicationStatus.SUBMITTED);
        application.setUpdatedBy(submittedBy);

        logHistory(application, fromStatus.name(), ApplicationStatus.SUBMITTED.name(), "SUBMIT_DRAFT", "Draft submitted for branch authorization", submittedBy);
    }

    // Branch Checker (Manager / Second Officer) verification step:
    // Moves pending terminals from PENDING_APPROVAL -> AUTHORIZED_BY_BRANCH
    public void authorizeByBranch(Application application, User checker) {
        if (application.getStatus() == ApplicationStatus.REJECTED || application.getStatus() == ApplicationStatus.DRAFT) {
            throw new BusinessException("Cannot authorize an application in " + application.getStatus() + " status. The application must be resubmitted first.");
        }

        boolean hasPendingTerminals = application.getTerminals() != null && application.getTerminals().stream()
                .anyMatch(t -> t.getStatus() == TerminalStatus.PENDING_APPROVAL);

        if (application.getStatus() != ApplicationStatus.SUBMITTED && !hasPendingTerminals) {
            throw new BusinessException("No pending applications or terminals found to authorize.");
        }
        ApplicationStatus fromStatus = application.getStatus();

        int authorizedCount = 0;
        if (application.getTerminals() != null) {
            for (Terminal terminal : application.getTerminals()) {
                if (terminal.getStatus() == TerminalStatus.PENDING_APPROVAL) {
                    terminal.setStatus(TerminalStatus.AUTHORIZED_BY_BRANCH);
                    authorizedCount++;
                }
            }
        }
        if (authorizedCount == 0) {
            throw new BusinessException("No pending terminals found to authorize.");
        }

        application.setUpdatedBy(checker);
        application.setRejectionReason(null);
        recomputeApplicationStatus(application);

        logHistory(application, fromStatus.name(), application.getStatus().name(), "AUTHORIZE_BRANCH",
                "Authorized " + authorizedCount + " pending terminal(s) by branch checker", checker);
    }

    // Card Division / CD Admin final approval step:
    // Moves terminals from AUTHORIZED_BY_BRANCH (or PENDING_APPROVAL for direct admin override) -> APPROVED
    public void approve(Application application, User approvedBy) {
        if (application.getStatus() == ApplicationStatus.REJECTED || application.getStatus() == ApplicationStatus.DRAFT) {
            throw new BusinessException("Cannot approve an application in " + application.getStatus() + " status. The application must be resubmitted by the maker first.");
        }

        boolean hasApprovableTerminals = application.getTerminals() != null && application.getTerminals().stream()
                .anyMatch(t -> t.getStatus() == TerminalStatus.AUTHORIZED_BY_BRANCH || t.getStatus() == TerminalStatus.PENDING_APPROVAL);

        if (application.getStatus() != ApplicationStatus.AUTHORIZED_BY_BRANCH && application.getStatus() != ApplicationStatus.SUBMITTED && !hasApprovableTerminals) {
            throw new BusinessException("No applications or terminals awaiting approval found.");
        }
        ApplicationStatus fromStatus = application.getStatus();

        int approvedCount = 0;
        if (application.getTerminals() != null) {
            for (Terminal terminal : application.getTerminals()) {
                if (terminal.getStatus() == TerminalStatus.AUTHORIZED_BY_BRANCH || terminal.getStatus() == TerminalStatus.PENDING_APPROVAL) {
                    terminal.setStatus(TerminalStatus.APPROVED);
                    approvedCount++;
                }
            }
        }
        if (approvedCount == 0) {
            throw new BusinessException("No pending/authorized terminals found to approve.");
        }

        application.setUpdatedBy(approvedBy);
        application.setRejectionReason(null);
        recomputeApplicationStatus(application);

        logHistory(application, fromStatus.name(), application.getStatus().name(), "APPROVE",
                "Approved " + approvedCount + " terminal(s) by Card Division", approvedBy);
    }

    // A rejection applies to the application and returns it to the Branch Maker with reasons.
    // Can be performed by either Branch Checker or Card Division.
    public void reject(Application application, String reason, User rejectedBy) {
        if (application.getStatus() != ApplicationStatus.SUBMITTED && application.getStatus() != ApplicationStatus.AUTHORIZED_BY_BRANCH) {
            throw new BusinessException("Only applications in 'Submitted' or 'Authorized By Branch' status can be rejected.");
        }
        if (reason == null || reason.trim().isBlank()) {
            throw new BusinessException("A rejection reason is required.");
        }
        ApplicationStatus fromStatus = application.getStatus();
        application.setStatus(ApplicationStatus.REJECTED);
        application.setRejectionReason(reason.trim());
        application.setUpdatedBy(rejectedBy);

        // When the application is rejected, all its unapproved/pending terminals must also be marked as REJECTED with the rejection reason
        if (application.getTerminals() != null) {
            for (Terminal terminal : application.getTerminals()) {
                if (terminal.getStatus() == TerminalStatus.PENDING_APPROVAL || terminal.getStatus() == TerminalStatus.AUTHORIZED_BY_BRANCH) {
                    terminal.setStatus(TerminalStatus.REJECTED);
                    terminal.setRejectionReason(reason.trim());
                }
            }
        }

        logHistory(application, fromStatus.name(), ApplicationStatus.REJECTED.name(), "REJECT", reason.trim(), rejectedBy);
    }

    public void resubmit(Application application, User maker) {
        if (application.getStatus() != ApplicationStatus.REJECTED) {
            throw new BusinessException("Only rejected applications can be resubmitted.");
        }
        ApplicationStatus fromStatus = application.getStatus();
        application.setStatus(ApplicationStatus.SUBMITTED);
        application.setUpdatedBy(maker);

        // Reset terminal statuses back to PENDING_APPROVAL so the branch checker can re-verify
        for (Terminal terminal : application.getTerminals()) {
            if (terminal.getStatus() == TerminalStatus.PENDING_APPROVAL 
                    || terminal.getStatus() == TerminalStatus.AUTHORIZED_BY_BRANCH
                    || terminal.getStatus() == TerminalStatus.REJECTED) {
                terminal.setStatus(TerminalStatus.PENDING_APPROVAL);
                terminal.setRejectionReason(null);
            }
        }

        logHistory(application, fromStatus.name(), ApplicationStatus.SUBMITTED.name(), "RESUBMIT", "Application resubmitted by maker for branch authorization", maker);
    }

    // Sends only the given (already-approved, not-yet-exported) terminals to the
    // vendor - sibling terminals on the same application that were exported in
    // an earlier batch are left exactly as they are.
    public void markSentToVendor(Application application, List<Terminal> terminalsToExport, User cdAdmin) {
        if (terminalsToExport == null || terminalsToExport.isEmpty()) {
            throw new BusinessException("No approved terminals ready to be sent to vendor for application " + application.getApplicationNo());
        }
        ApplicationStatus fromStatus = application.getStatus();
        for (Terminal terminal : terminalsToExport) {
            terminal.setStatus(TerminalStatus.SENT_TO_VENDOR);
        }
        application.setUpdatedBy(cdAdmin);
        recomputeApplicationStatus(application);

        logHistory(application, fromStatus.name(), application.getStatus().name(), "SENT_TO_VENDOR",
                "Exported " + terminalsToExport.size() + " terminal(s) to vendor format", cdAdmin);
    }

    public void markQrUploaded(Terminal terminal, User uploader) {
        if (!QR_UPLOAD_ELIGIBLE_STATUSES.contains(terminal.getStatus())) {
            throw new BusinessException("QR code cannot be uploaded: this terminal must be approved and exported to ITCL first (current status: "
                    + terminal.getStatus().getDisplayName() + ").");
        }
        Application application = terminal.getApplication();
        ApplicationStatus fromStatus = application.getStatus();
        terminal.setStatus(TerminalStatus.QR_CODE_UPLOADED);
        application.setUpdatedBy(uploader);
        recomputeApplicationStatus(application);

        logHistory(application, fromStatus.name(), application.getStatus().name(), "QR_CODE_UPLOADED",
                "QR code uploaded for terminal: " + terminal.getTerminalName(), uploader);
    }

    public void markQrDownloaded(Terminal terminal, User downloader) {
        if (terminal.getStatus() == TerminalStatus.QR_CODE_UPLOADED) {
            Application application = terminal.getApplication();
            ApplicationStatus fromStatus = application.getStatus();
            terminal.setStatus(TerminalStatus.QR_CODE_DOWNLOADED);
            application.setUpdatedBy(downloader);
            recomputeApplicationStatus(application);

            logHistory(application, fromStatus.name(), application.getStatus().name(), "QR_CODE_DOWNLOADED",
                    "QR code downloaded for terminal: " + terminal.getTerminalName(), downloader);
        }
    }

    // Recomputes application.status based on terminals.
    // If the application has established/active terminals (APPROVED, SENT_TO_VENDOR, QR_CODE_UPLOADED, QR_CODE_DOWNLOADED),
    // newly added terminals (PENDING_APPROVAL / AUTHORIZED_BY_BRANCH) must NOT drag the parent application's operational
    // status backward to SUBMITTED or AUTHORIZED_BY_BRANCH.
    public void recomputeApplicationStatus(Application application) {
        List<Terminal> terminals = application.getTerminals();
        if (terminals == null || terminals.isEmpty()) {
            return;
        }

        // Active/operational terminals that have already passed approval
        List<Terminal> activeTerminals = terminals.stream()
                .filter(t -> t.getStatus() != TerminalStatus.PENDING_APPROVAL
                          && t.getStatus() != TerminalStatus.AUTHORIZED_BY_BRANCH
                          && t.getStatus() != TerminalStatus.REJECTED)
                .toList();

        if (!activeTerminals.isEmpty()) {
            // Base application status on the least advanced among active terminals
            TerminalStatus leastActive = activeTerminals.stream()
                    .map(Terminal::getStatus)
                    .min(Comparator.naturalOrder())
                    .orElse(TerminalStatus.APPROVED);
            application.setStatus(mapToApplicationStatus(leastActive));
        } else {
            // Initial application pipeline (all terminals are pending, authorized by branch, or rejected)
            boolean allRejected = terminals.stream().allMatch(t -> t.getStatus() == TerminalStatus.REJECTED);
            if (allRejected) {
                application.setStatus(ApplicationStatus.REJECTED);
            } else {
                TerminalStatus least = terminals.stream()
                        .map(Terminal::getStatus)
                        .filter(s -> s != TerminalStatus.REJECTED)
                        .min(Comparator.naturalOrder())
                        .orElse(TerminalStatus.PENDING_APPROVAL);
                application.setStatus(mapToApplicationStatus(least));
            }
        }
    }

    private ApplicationStatus mapToApplicationStatus(TerminalStatus status) {
        return switch (status) {
            case PENDING_APPROVAL -> ApplicationStatus.SUBMITTED;
            case AUTHORIZED_BY_BRANCH -> ApplicationStatus.AUTHORIZED_BY_BRANCH;
            case APPROVED -> ApplicationStatus.APPROVED;
            case SENT_TO_VENDOR -> ApplicationStatus.SENT_TO_VENDOR;
            case DISPATCHED -> ApplicationStatus.DISPATCHED;
            case RECEIVED_BY_BRANCH -> ApplicationStatus.RECEIVED_BY_BRANCH;
            case ACKNOWLEDGMENT_UPLOADED -> ApplicationStatus.ACKNOWLEDGMENT_UPLOADED;
            case QR_CODE_UPLOADED -> ApplicationStatus.QR_CODE_UPLOADED;
            case QR_CODE_DOWNLOADED -> ApplicationStatus.QR_CODE_DOWNLOADED;
            case REJECTED -> ApplicationStatus.REJECTED;
        };
    }

    private void logHistory(Application application, String fromStatus, String toStatus, String action, String remarks, User user) {
        BqrApplicationStatusHistory history = BqrApplicationStatusHistory.builder()
                .application(application)
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .action(action)
                .remarks(remarks)
                .changedBy(user)
                .changedAt(LocalDateTime.now())
                .build();
        historyRepository.save(history);

        // Audit Trail Logging
        String username = user != null ? user.getUsername() : "SYSTEM";
        String appNo = application != null ? application.getApplicationNo() : "UNKNOWN";
        String details = (remarks != null && !remarks.isBlank())
                ? remarks + " (Status: " + fromStatus + " -> " + toStatus + ")"
                : "Status changed from " + fromStatus + " to " + toStatus;
        auditService.log(username, action, "Application", appNo, details);
    }
}
