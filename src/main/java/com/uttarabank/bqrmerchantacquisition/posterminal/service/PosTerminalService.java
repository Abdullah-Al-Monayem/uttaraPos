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

    public Page<PosTerminalViewDto> searchPosTerminals(Long branchId, TerminalStatus status, String search, Pageable pageable) {
        String cleanSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        Page<Terminal> terminalPage = terminalRepository.searchPosTerminals(branchId, status, cleanSearch, pageable);

        return terminalPage.map(this::mapToViewDto);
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
                .createdAt(terminal.getCreatedAt())
                .build();
    }
}

