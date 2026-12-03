package com.uttarabank.bqrmerchantacquisition.posterminal.service;

import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachine;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCard;
import com.uttarabank.bqrmerchantacquisition.posterminal.dto.MerchantPosSummaryDto;
import com.uttarabank.bqrmerchantacquisition.posterminal.dto.PosTerminalViewDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PosTerminalService {

    private final TerminalRepository terminalRepository;
    private final ApplicationRepository applicationRepository;
    @org.springframework.context.annotation.Lazy
    private final com.uttarabank.bqrmerchantacquisition.application.workflow.ApplicationWorkflowService workflowService;
    @org.springframework.context.annotation.Lazy
    private final com.uttarabank.bqrmerchantacquisition.audit.service.AuditService auditService;

    public Page<PosTerminalViewDto> searchPosTerminals(Long branchId, TerminalStatus status, String search, Pageable pageable) {
        String cleanSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        Page<Terminal> terminalPage = terminalRepository.searchPosTerminals(branchId, status, cleanSearch, pageable);

        return terminalPage.map(this::mapToViewDto);
    }

    public Page<PosTerminalViewDto> searchBranchReceiveTerminals(Long branchId, List<TerminalStatus> statuses, String search, Pageable pageable) {
        String cleanSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        List<TerminalStatus> effectiveStatuses = (statuses != null && !statuses.isEmpty())
                ? statuses
                : List.of(
                        TerminalStatus.DISPATCHED,
                        TerminalStatus.RECEIVED_BY_BRANCH,
                        TerminalStatus.ACKNOWLEDGMENT_UPLOADED,
                        TerminalStatus.QR_CODE_DOWNLOADED
                );
        Page<Terminal> terminalPage = terminalRepository.searchBranchReceiveTerminals(branchId, effectiveStatuses, cleanSearch, pageable);
        return terminalPage.map(this::mapToViewDto);
    }

    public Map<String, Object> getBranchReceiveStats(Long branchId) {
        Map<String, Object> stats = new HashMap<>();
        long dispatchedCount = terminalRepository.countByBranchAndStatus(branchId, TerminalStatus.DISPATCHED);
        long receivedCount = terminalRepository.countByBranchAndStatus(branchId, TerminalStatus.RECEIVED_BY_BRANCH);
        long ackUploadedCount = terminalRepository.countByBranchAndStatus(branchId, TerminalStatus.ACKNOWLEDGMENT_UPLOADED);
        long activatedCount = terminalRepository.countByBranchAndStatus(branchId, TerminalStatus.QR_CODE_DOWNLOADED);

        stats.put("dispatchedCount", dispatchedCount);
        stats.put("receivedCount", receivedCount);
        stats.put("ackUploadedCount", ackUploadedCount);
        stats.put("activatedCount", activatedCount);
        stats.put("actionableCount", dispatchedCount + receivedCount);
        stats.put("allCount", dispatchedCount + receivedCount + ackUploadedCount + activatedCount);
        return stats;
    }

    public void verifyBranchAccess(Long terminalId, com.uttarabank.bqrmerchantacquisition.domain.user.User user) {
        if (user == null || !user.isBranchScoped()) {
            return;
        }
        Terminal terminal = terminalRepository.findById(terminalId)
                .orElseThrow(() -> new IllegalArgumentException("Terminal not found: " + terminalId));
        Application app = terminal.getApplication();
        if (user.getBranch() == null || app == null || app.getBranch() == null
                || user.getBranch().getId() != app.getBranch().getId()) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Access Denied: You can only access POS terminals belonging to your assigned branch.");
        }
    }

    public List<MerchantPosSummaryDto> getMerchantPosSummaries(Long branchId, String search) {
        String cleanSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        List<Application> applications = applicationRepository.findForPosMerchantSummary(branchId, cleanSearch);

        return applications.stream()
                .filter(app -> app.getTerminals() != null && !app.getTerminals().isEmpty())
                .map(app -> {
                    List<Terminal> terms = app.getTerminals();
                    int total = terms.size();
                    int active = (int) terms.stream().filter(t -> t.getStatus() == TerminalStatus.QR_CODE_DOWNLOADED).count();
                    int pending = (int) terms.stream().filter(t -> t.getStatus() != TerminalStatus.QR_CODE_DOWNLOADED && t.getStatus() != TerminalStatus.REJECTED).count();

                    return MerchantPosSummaryDto.builder()
                            .applicationId(app.getId())
                            .applicationNo(app.getApplicationNo())
                            .merchantName(app.getMerchantName())
                            .ownerName(app.getOwnerName())
                            .contactNo(app.getContactNo())
                            .companyAddress(app.getCompanyAddress())
                            .district(app.getDistrict())
                            .branchId(app.getBranch() != null ? app.getBranch().getId() : null)
                            .branchName(app.getBranch() != null ? app.getBranch().getBranchName() : "Head Office")
                            .branchCode(app.getBranch() != null ? app.getBranch().getBranchCode() : "")
                            .totalPosCount(total)
                            .activePosCount(active)
                            .pendingPosCount(pending)
                            .build();
                })
                .collect(Collectors.toList());
    }

    public Map<String, Object> getPosStats(Long branchId) {
        Map<String, Object> stats = new HashMap<>();

        long totalTerminals = terminalRepository.countByBranch(branchId);
        long activeTerminals = terminalRepository.countByBranchAndStatus(branchId, TerminalStatus.QR_CODE_DOWNLOADED);
        long configuredTerminals = terminalRepository.countByBranchAndStatus(branchId, TerminalStatus.QR_CODE_UPLOADED);

        List<Application> apps = applicationRepository.findForPosMerchantSummary(branchId, null);
        long totalMerchantsWithPos = apps.stream()
                .filter(a -> a.getTerminals() != null && !a.getTerminals().isEmpty())
                .count();

        long merchantsWithActivePos = apps.stream()
                .filter(a -> a.getTerminals() != null && a.getTerminals().stream().anyMatch(t -> t.getStatus() == TerminalStatus.QR_CODE_DOWNLOADED))
                .count();

        stats.put("totalTerminals", totalTerminals);
        stats.put("activeTerminals", activeTerminals);
        stats.put("configuredTerminals", configuredTerminals);
        stats.put("totalMerchantsWithPos", totalMerchantsWithPos);
        stats.put("merchantsWithActivePos", merchantsWithActivePos);

        return stats;
    }

    @Transactional
    public void confirmReceipt(Long terminalId, String username) {
        Terminal terminal = terminalRepository.findById(terminalId)
                .orElseThrow(() -> new IllegalArgumentException("Terminal not found: " + terminalId));

        if (terminal.getStatus() != TerminalStatus.DISPATCHED) {
            throw new IllegalStateException("Terminal cannot be received: current status is " + terminal.getStatus());
        }

        terminal.setStatus(TerminalStatus.RECEIVED_BY_BRANCH);
        terminal.setBranchReceivedAt(java.time.LocalDateTime.now());
        terminal.setBranchReceivedBy(username);
        terminalRepository.save(terminal);

        Application application = terminal.getApplication();
        if (application != null) {
            workflowService.recomputeApplicationStatus(application);
            workflowService.advanceProcessingSubStatusByUsername(
                    application,
                    com.uttarabank.bqrmerchantacquisition.domain.application.ProcessingSubStatus.AWAITING_BRANCH_ACKNOWLEDGEMENT,
                    "Branch confirmed POS receipt for terminal " + terminal.getTerminalName() + "; awaiting signed acknowledgement",
                    username
            );
            applicationRepository.save(application);
        }

        auditService.log(username, "RECEIVE_POS", "Terminal", terminal.getTerminalName(),
                "Branch confirmed physical receipt of POS machine for terminal " + terminal.getTerminalName());
        log.info("Branch confirmed receipt of terminal {} by {}", terminalId, username);
    }

    @Transactional
    public void uploadAcknowledgment(Long terminalId, org.springframework.web.multipart.MultipartFile file, String username) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Acknowledgment slip file is required.");
        }
        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }
        if (!java.util.List.of(".pdf", ".jpg", ".jpeg", ".png").contains(ext)) {
            throw new IllegalArgumentException("Acknowledgment slip must be in PDF, JPG, or PNG format.");
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("File size exceeds maximum allowed limit of 10MB.");
        }

        Terminal terminal = terminalRepository.findById(terminalId)
                .orElseThrow(() -> new IllegalArgumentException("Terminal not found: " + terminalId));

        try {
            java.nio.file.Path uploadDir = java.nio.file.Paths.get("uploads/acknowledgments").toAbsolutePath().normalize();
            java.nio.file.Files.createDirectories(uploadDir);

            String storedFileName = "ack_term_" + terminal.getId() + "_" + System.currentTimeMillis() + ext;
            java.nio.file.Path targetPath = uploadDir.resolve(storedFileName);
            java.nio.file.Files.write(targetPath, file.getBytes(),
                    java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING, java.nio.file.StandardOpenOption.WRITE);

            terminal.setAcknowledgmentFilePath(targetPath.toString());
            terminal.setAcknowledgmentUploadedAt(java.time.LocalDateTime.now());
            terminal.setAcknowledgmentUploadedBy(username);
            terminal.setStatus(TerminalStatus.ACKNOWLEDGMENT_UPLOADED);
            terminalRepository.save(terminal);

            Application application = terminal.getApplication();
            if (application != null) {
                workflowService.recomputeApplicationStatus(application);
                applicationRepository.save(application);
            }

            auditService.log(username, "UPLOAD_ACKNOWLEDGMENT", "Terminal", terminal.getTerminalName(),
                    "Uploaded signed merchant acknowledgment slip: " + storedFileName);
            log.info("Uploaded acknowledgment slip for terminal {} by {}", terminalId, username);
        } catch (java.io.IOException e) {
            log.error("Failed to store acknowledgment file", e);
            throw new RuntimeException("Failed to save acknowledgment document: " + e.getMessage());
        }
    }

    @Transactional
    public void activateTerminal(Long terminalId, String username) {
        Terminal terminal = terminalRepository.findById(terminalId)
                .orElseThrow(() -> new IllegalArgumentException("Terminal not found: " + terminalId));

        terminal.setStatus(TerminalStatus.QR_CODE_DOWNLOADED);
        terminal.setActivatedAt(java.time.LocalDateTime.now());
        terminal.setActivatedBy(username);
        terminalRepository.save(terminal);

        Application application = terminal.getApplication();
        if (application != null) {
            workflowService.recomputeApplicationStatus(application);
            applicationRepository.save(application);
        }

        auditService.log(username, "ACTIVATE_POS", "Terminal", terminal.getTerminalName(),
                "POS terminal verified and activated by Head Office: " + username);
        log.info("Activated terminal {} by {}", terminalId, username);
    }

    public java.io.File getAcknowledgmentFile(Long terminalId) {
        Terminal terminal = terminalRepository.findById(terminalId)
                .orElseThrow(() -> new IllegalArgumentException("Terminal not found: " + terminalId));

        if (terminal.getAcknowledgmentFilePath() == null) {
            throw new IllegalStateException("No acknowledgment file found for terminal: " + terminalId);
        }
        java.io.File file = new java.io.File(terminal.getAcknowledgmentFilePath());
        if (!file.exists()) {
            throw new IllegalStateException("Acknowledgment file not found on disk");
        }
        return file;
    }

    private PosTerminalViewDto mapToViewDto(Terminal terminal) {
        Application app = terminal.getApplication();
        PosMachine pm = terminal.getPosMachine();
        SimCard sim = (pm != null) ? pm.getAllocatedSimCard() : null;

        boolean isActive = terminal.getStatus() == TerminalStatus.QR_CODE_DOWNLOADED;

        return PosTerminalViewDto.builder()
                .terminalId(terminal.getId())
                .terminalName(terminal.getTerminalName())
                .location(terminal.getLocation())
                .terminalMobileNo(terminal.getTerminalMobileNo())
                .mcc(terminal.getMcc())
                .applicationId(app != null ? app.getId() : null)
                .applicationNo(app != null ? app.getApplicationNo() : "N/A")
                .merchantName(app != null ? app.getMerchantName() : "Unknown")
                .ownerName(app != null ? app.getOwnerName() : "")
                .contactNo(app != null ? app.getContactNo() : "")
                .district(app != null ? app.getDistrict() : "")
                .branchId(app != null && app.getBranch() != null ? app.getBranch().getId() : null)
                .branchName(app != null && app.getBranch() != null ? app.getBranch().getBranchName() : "Head Office")
                .branchCode(app != null && app.getBranch() != null ? app.getBranch().getBranchCode() : "")
                .status(terminal.getStatus())
                .active(isActive)
                .posModel(pm != null ? pm.getModelName() : null)
                .posSerialNumber(pm != null ? pm.getSerialNumber() : null)
                .posBrand(pm != null ? pm.getBrand() : null)
                .posType(pm != null ? pm.getPosType() : null)
                .simNumber(sim != null ? sim.getMobileNumber() : null)
                .simOperator(sim != null ? sim.getOperator() : null)
                .dispatchedAt(terminal.getDispatchedAt())
                .dispatchedBy(terminal.getDispatchedBy())
                .branchReceivedAt(terminal.getBranchReceivedAt())
                .branchReceivedBy(terminal.getBranchReceivedBy())
                .acknowledgmentFilePath(terminal.getAcknowledgmentFilePath())
                .acknowledgmentUploadedAt(terminal.getAcknowledgmentUploadedAt())
                .acknowledgmentUploadedBy(terminal.getAcknowledgmentUploadedBy())
                .activatedAt(terminal.getActivatedAt())
                .activatedBy(terminal.getActivatedBy())
                .createdAt(terminal.getCreatedAt())
                .build();
    }
}

