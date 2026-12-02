package com.uttarabank.bqrmerchantacquisition.requisition.service;

import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.requisition.RequisitionStatus;
import com.uttarabank.bqrmerchantacquisition.domain.requisition.RollPaperRequisition;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.requisition.dto.RequisitionFormDto;
import com.uttarabank.bqrmerchantacquisition.requisition.repository.RollPaperRequisitionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RequisitionService {

    private final RollPaperRequisitionRepository requisitionRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final TerminalRepository terminalRepository;

    public Page<RollPaperRequisition> searchRequisitions(Long branchId, RequisitionStatus status, String search, Pageable pageable) {
        return requisitionRepository.searchRequisitions(branchId, status, search, pageable);
    }

    @Transactional
    public RollPaperRequisition submitRequisition(RequisitionFormDto dto, String username) {
        User maker = userRepository.findByEmployeeId(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        Branch branch = maker.getBranch();
        if (branch == null) {
            throw new IllegalStateException("User does not have an assigned branch");
        }

        Application app = null;
        if (dto.getApplicationId() != null) {
            app = applicationRepository.findById(dto.getApplicationId()).orElse(null);
        }

        Terminal terminal = null;
        if (dto.getTerminalId() != null) {
            terminal = terminalRepository.findById(dto.getTerminalId()).orElse(null);
        }

        String reqNo = "REQ-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" +
                (1000 + ThreadLocalRandom.current().nextInt(9000));

        RollPaperRequisition requisition = RollPaperRequisition.builder()
                .requisitionNo(reqNo)
                .branch(branch)
                .application(app)
                .terminal(terminal)
                .merchantName(dto.getMerchantName().trim())
                .itemType(dto.getItemType())
                .quantityRequested(dto.getQuantityRequested())
                .status(RequisitionStatus.PENDING)
                .makerUser(maker)
                .makerRemarks(dto.getRemarks())
                .build();

        return requisitionRepository.save(requisition);
    }

    @Transactional
    public RollPaperRequisition approveRequisitionByPosAdmin(Long requisitionId, Integer approvedQty, String remarks, String username) {
        RollPaperRequisition req = requisitionRepository.findById(requisitionId)
                .orElseThrow(() -> new IllegalArgumentException("Requisition not found: " + requisitionId));

        User admin = userRepository.findByEmployeeId(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        req.setStatus(RequisitionStatus.APPROVED);
        req.setQuantityApproved(approvedQty != null && approvedQty > 0 ? approvedQty : req.getQuantityRequested());
        req.setPosAdminUser(admin);
        req.setPosAdminRemarks(remarks);
        req.setPosAdminActionAt(LocalDateTime.now());

        return requisitionRepository.save(req);
    }

    public Page<RollPaperRequisition> searchBranchReceiveRequisitions(Long branchId, String search, Pageable pageable) {
        String cleanSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        return requisitionRepository.searchBranchReceiveRequisitions(
                branchId,
                java.util.List.of(RequisitionStatus.DISPATCHED, RequisitionStatus.DELIVERED),
                cleanSearch,
                pageable);
    }

    public long getDispatchedCount(Long branchId) {
        return requisitionRepository.countByBranchAndStatus(branchId, RequisitionStatus.DISPATCHED);
    }

    @Transactional
    public RollPaperRequisition dispatchRequisition(Long requisitionId, String username) {
        RollPaperRequisition req = requisitionRepository.findById(requisitionId)
                .orElseThrow(() -> new IllegalArgumentException("Requisition not found: " + requisitionId));

        if (req.getStatus() != RequisitionStatus.APPROVED) {
            throw new IllegalStateException("Only approved requisitions can be dispatched");
        }

        req.setStatus(RequisitionStatus.DISPATCHED);
        return requisitionRepository.save(req);
    }

    @Transactional
    public RollPaperRequisition confirmDeliveryByBranch(Long requisitionId, String username) {
        RollPaperRequisition req = requisitionRepository.findById(requisitionId)
                .orElseThrow(() -> new IllegalArgumentException("Requisition not found: " + requisitionId));

        User receiver = userRepository.findByEmployeeId(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        if (receiver.isBranchScoped()) {
            if (receiver.getBranch() == null || req.getBranch() == null
                    || receiver.getBranch().getId() != req.getBranch().getId()) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "You can only receive roll paper requisitions belonging to your assigned branch.");
            }
        }

        if (req.getStatus() != RequisitionStatus.DISPATCHED) {
            throw new IllegalStateException("Only dispatched requisitions can be confirmed as received");
        }

        req.setStatus(RequisitionStatus.DELIVERED);
        req.setCheckerUser(receiver);
        req.setCheckerActionAt(LocalDateTime.now());
        return requisitionRepository.save(req);
    }

    @Transactional
    public RollPaperRequisition rejectRequisition(Long requisitionId, String remarks, String username) {
        RollPaperRequisition req = requisitionRepository.findById(requisitionId)
                .orElseThrow(() -> new IllegalArgumentException("Requisition not found: " + requisitionId));

        User admin = userRepository.findByEmployeeId(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        req.setStatus(RequisitionStatus.REJECTED);
        req.setPosAdminUser(admin);
        req.setPosAdminRemarks(remarks);
        req.setPosAdminActionAt(LocalDateTime.now());

        return requisitionRepository.save(req);
    }

    public java.util.List<com.uttarabank.bqrmerchantacquisition.requisition.dto.MerchantSuggestionDto> searchMerchantSuggestions(String query, Long branchId) {
        if (query == null || query.trim().length() < 1) {
            return java.util.Collections.emptyList();
        }
        var pageable = org.springframework.data.domain.PageRequest.of(0, 10);
        return applicationRepository.searchMerchantsByName(query.trim(), branchId, pageable)
                .stream()
                .map(app -> com.uttarabank.bqrmerchantacquisition.requisition.dto.MerchantSuggestionDto.builder()
                        .applicationId(app.getId())
                        .applicationNo(app.getApplicationNo())
                        .merchantName(app.getMerchantName())
                        .branchName(app.getBranch() != null ? app.getBranch().getBranchName() : "")
                        .branchId(app.getBranch() != null ? app.getBranch().getId() : null)
                        .build())
                .toList();
    }
}