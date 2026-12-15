package com.uttarabank.bqrmerchantacquisition.application.controller;

import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFilterDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFormDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationResponseDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.TerminalFormDto;
import com.uttarabank.bqrmerchantacquisition.application.mapper.ApplicationMapper;
import com.uttarabank.bqrmerchantacquisition.application.repository.BusinessTypeRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalTypeRepository;
import com.uttarabank.bqrmerchantacquisition.application.service.ApplicationService;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.dashboard.service.DashboardService;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.reference.MccCodeRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.MainApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.ProcessingSubStatus;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.ErrorMessageUtil;
import com.uttarabank.bqrmerchantacquisition.validation.groups.SubmitGroup;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationFormRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationFormDocument;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.exception.ResourceNotFoundException;
import java.nio.file.Paths;

import com.uttarabank.bqrmerchantacquisition.application.repository.PaymentModeRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationDocumentRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationDocument;
import com.uttarabank.bqrmerchantacquisition.domain.location.DistrictRepository;
import com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService;

@Controller
@RequestMapping("/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final ApplicationDocumentRepository applicationDocumentRepository;
    private final BranchRepository branchRepository;
    private final DistrictRepository districtRepository;
    private final DashboardService dashboardService;
    private final ApplicationMapper applicationMapper;
    private final BusinessTypeRepository businessTypeRepository;
    private final TerminalTypeRepository terminalTypeRepository;
    private final PaymentModeRepository paymentModeRepository;
    private final MccCodeRepository mccCodeRepository;
    private final ApplicationFormRepository applicationFormRepository;
    private final SystemConfigurationService systemConfigurationService;
    private final com.uttarabank.bqrmerchantacquisition.application.repository.TerminalRepository terminalRepository;
    private final com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository applicationRepository;
    private final com.uttarabank.bqrmerchantacquisition.export.service.ItclExportService itclExportService;
    private final com.uttarabank.bqrmerchantacquisition.inventory.service.InventoryService inventoryService;
    private final com.uttarabank.bqrmerchantacquisition.zone.repository.ZoneRepository zoneRepository;
    private final com.uttarabank.bqrmerchantacquisition.application.service.PosAcknowledgementSlipPdfService posAcknowledgementSlipPdfService;

    public ApplicationController(ApplicationService applicationService,
            BranchRepository branchRepository,
            DistrictRepository districtRepository,
            DashboardService dashboardService,
            ApplicationMapper applicationMapper,
            BusinessTypeRepository businessTypeRepository,
            TerminalTypeRepository terminalTypeRepository,
            PaymentModeRepository paymentModeRepository,
            MccCodeRepository mccCodeRepository,
            ApplicationFormRepository applicationFormRepository,
            ApplicationDocumentRepository applicationDocumentRepository,
            SystemConfigurationService systemConfigurationService,
            com.uttarabank.bqrmerchantacquisition.application.repository.TerminalRepository terminalRepository,
            com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository applicationRepository,
            com.uttarabank.bqrmerchantacquisition.export.service.ItclExportService itclExportService,
            com.uttarabank.bqrmerchantacquisition.inventory.service.InventoryService inventoryService,
            com.uttarabank.bqrmerchantacquisition.zone.repository.ZoneRepository zoneRepository,
            com.uttarabank.bqrmerchantacquisition.application.service.PosAcknowledgementSlipPdfService posAcknowledgementSlipPdfService) {
        this.applicationService = applicationService;
        this.branchRepository = branchRepository;
        this.districtRepository = districtRepository;
        this.dashboardService = dashboardService;
        this.applicationMapper = applicationMapper;
        this.businessTypeRepository = businessTypeRepository;
        this.terminalTypeRepository = terminalTypeRepository;
        this.paymentModeRepository = paymentModeRepository;
        this.mccCodeRepository = mccCodeRepository;
        this.applicationFormRepository = applicationFormRepository;
        this.applicationDocumentRepository = applicationDocumentRepository;
        this.systemConfigurationService = systemConfigurationService;
        this.terminalRepository = terminalRepository;
        this.applicationRepository = applicationRepository;
        this.itclExportService = itclExportService;
        this.inventoryService = inventoryService;
        this.zoneRepository = zoneRepository;
        this.posAcknowledgementSlipPdfService = posAcknowledgementSlipPdfService;
    }

    @ModelAttribute("userBranchCode")
    public String getUserBranchCode() {
        User currentUser = dashboardService.getCurrentUser();
        return (currentUser != null && currentUser.getBranch() != null) ? currentUser.getBranch().getBranchCode() : "";
    }

    @ModelAttribute("isBranchMaker")
    public boolean getIsBranchMaker() {
        User currentUser = dashboardService.getCurrentUser();
        return currentUser != null && currentUser.isBranchMaker();
    }

    @ModelAttribute("isRemoteBranchEnabled")
    public boolean isRemoteBranchEnabled() {
        return checkRemoteBranchEnabled();
    }

    @ModelAttribute("isIbftEnabled")
    public boolean isIbftEnabled() {
        return checkIbftEnabled();
    }

    @ModelAttribute("isMdrEditable")
    public boolean isMdrEditable() {
        return true;
    }

    @ModelAttribute("isOnUsAccountMdrEditable")
    public boolean isOnUsAccountMdrEditable() {
        return true;
    }

    @ModelAttribute("isOnUsCreditMdrEditable")
    public boolean isOnUsCreditMdrEditable() {
        return true;
    }

    @ModelAttribute("isOtherAccountMdrEditable")
    public boolean isOtherAccountMdrEditable() {
        return true;
    }

    @ModelAttribute("isOtherCreditMdrEditable")
    public boolean isOtherCreditMdrEditable() {
        return true;
    }

    @ModelAttribute("appFormMaxFileSizeBytes")
    public long getAppFormMaxFileSizeBytes() {
        return systemConfigurationService.getAppFormMaxFileSizeBytes();
    }

    @ModelAttribute("appFormMaxFileSizeFormatted")
    public String getAppFormMaxFileSizeFormatted() {
        return systemConfigurationService.getAppFormMaxFileSizeFormatted();
    }

    @ModelAttribute("qrMaxFileSizeBytes")
    public long getQrMaxFileSizeBytes() {
        return systemConfigurationService.getQrMaxFileSizeBytes();
    }

    @ModelAttribute("qrMaxFileSizeFormatted")
    public String getQrMaxFileSizeFormatted() {
        return systemConfigurationService.getQrMaxFileSizeFormatted();
    }

    private java.math.BigDecimal getDefaultMdrRate(String key) {
        String defaultFallback = key.contains("OTHER") ? "1.00" : "0.50";
        String val = systemConfigurationService.getConfigValue(key, defaultFallback);
        try {
            java.math.BigDecimal res = new java.math.BigDecimal(val != null && !val.isBlank() ? val.trim() : defaultFallback);
            return (res.compareTo(java.math.BigDecimal.ZERO) == 0 && (val == null || val.isBlank() || val.equals("0.00") || val.equals("0")))
                    ? new java.math.BigDecimal(defaultFallback) : res;
        } catch (Exception e) {
            return new java.math.BigDecimal(defaultFallback);
        }
    }

    private void enforceConfiguredMdrIfLocked(ApplicationFormDto formDto) {
        // Unlock MDR: allow branch maker to input custom rates; only fallback if not provided
        if (formDto.getOnUsMdrAccount() == null) {
            formDto.setOnUsMdrAccount(getDefaultMdrRate("MDR_DEFAULT_ON_US_ACCOUNT"));
        }
        if (formDto.getOnUsMdrCredit() == null) {
            formDto.setOnUsMdrCredit(getDefaultMdrRate("MDR_DEFAULT_ON_US_CREDIT"));
        }
        if (formDto.getOtherMdrAccount() == null) {
            formDto.setOtherMdrAccount(getDefaultMdrRate("MDR_DEFAULT_OTHER_ACCOUNT"));
        }
        if (formDto.getOtherMdrCredit() == null) {
            formDto.setOtherMdrCredit(getDefaultMdrRate("MDR_DEFAULT_OTHER_CREDIT"));
        }
    }

    private boolean checkOwnAccountEnabled() {
        return systemConfigurationService.isFeatureEnabled("FEATURE_OWN_ACCOUNT_PAYMENT_METHOD");
    }

    private boolean checkIbftEnabled() {
        return systemConfigurationService.isFeatureEnabled("FEATURE_IBFT_PAYMENT_METHOD")
                || systemConfigurationService.isFeatureEnabled("FEATURE_PAYMENT_METHOD_IBFT")
                || systemConfigurationService.isFeatureEnabled("IBFT_PAYMENT_METHOD")
                || systemConfigurationService.isFeatureEnabled("FEATURE_IBFT")
                || systemConfigurationService.isFeatureEnabled("PAYMENT_METHOD_IBFT")
                || systemConfigurationService.isFeatureEnabled("IBFT");
    }

    private boolean checkRemoteBranchEnabled() {
        return systemConfigurationService.isFeatureEnabled("FEATURE_REMOTE_BRANCH")
                || systemConfigurationService.isFeatureEnabled("FEATURE_ENABLE_REMOTE_BRANCH")
                || systemConfigurationService.isFeatureEnabled("REMOTE_BRANCH")
                || systemConfigurationService.isFeatureEnabled("ENABLE_REMOTE_BRANCH");
    }

    private List<com.uttarabank.bqrmerchantacquisition.domain.application.PaymentMode> getAvailablePaymentModes() {
        List<com.uttarabank.bqrmerchantacquisition.domain.application.PaymentMode> all = paymentModeRepository
                .findAll();
        boolean ownAccountEnabled = checkOwnAccountEnabled();
        boolean ibftEnabled = checkIbftEnabled();

        return all.stream()
                .filter(pm -> {
                    String mode = pm.getPaymentMode() != null ? pm.getPaymentMode().trim() : "";
                    if (mode.equalsIgnoreCase("IBFT")) {
                        return ibftEnabled;
                    }
                    if (mode.equalsIgnoreCase("Own Account")) {
                        return ownAccountEnabled;
                    }
                    return true;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    @GetMapping
    public String listApplications(@ModelAttribute("filter") ApplicationFilterDto filter,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "15") String sizeParam,
            Model model) {
        User currentUser = dashboardService.getCurrentUser();

        int pageSize = 15;
        boolean isAll = false;
        if ("all".equalsIgnoreCase(sizeParam)) {
            pageSize = 5000;
            isAll = true;
        } else {
            try {
                pageSize = Integer.parseInt(sizeParam);
                if (pageSize <= 0)
                    pageSize = 15;
            } catch (NumberFormatException e) {
                pageSize = 15;
            }
        }

        Sort.Direction sortDirection = "oldest".equalsIgnoreCase(filter != null ? filter.getSortOrder() : null)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        int targetPage = Math.max(0, page);
        Pageable pageable = PageRequest.of(targetPage, pageSize,
                Sort.by(sortDirection, "createdAt").and(Sort.by(sortDirection, "id")));
        Page<ApplicationResponseDto> applicationsPage = applicationService.getApplications(filter, pageable,
                currentUser);

        // Fallback to page 0 if current page is out of bounds
        if (targetPage >= applicationsPage.getTotalPages() && applicationsPage.getTotalPages() > 0) {
            targetPage = 0;
            pageable = PageRequest.of(0, pageSize,
                    Sort.by(sortDirection, "createdAt").and(Sort.by(sortDirection, "id")));
            applicationsPage = applicationService.getApplications(filter, pageable, currentUser);
        }

        long totalElements = applicationsPage.getTotalElements();
        long startItem = totalElements == 0 ? 0 : ((long) applicationsPage.getNumber() * pageSize) + 1;
        long endItem = Math.min((long) (applicationsPage.getNumber() + 1) * pageSize, totalElements);

        model.addAttribute("applicationsPage", applicationsPage);
        model.addAttribute("applications", applicationsPage.getContent());
        model.addAttribute("currentPage", applicationsPage.getNumber());
        model.addAttribute("totalPages", applicationsPage.getTotalPages());
        model.addAttribute("totalElements", totalElements);
        model.addAttribute("startItem", startItem);
        model.addAttribute("endItem", endItem);
        model.addAttribute("pageSize", isAll ? "all" : String.valueOf(pageSize));
        model.addAttribute("pageSizeInt", pageSize);
        model.addAttribute("isAll", isAll);
        boolean isSuperAdmin = currentUser != null && currentUser.isAdmin();
        boolean isCdAdmin = currentUser != null && !isSuperAdmin && (currentUser.isCdAdmin()
                || currentUser.hasCentralOperationalPermission() || currentUser.canSelectAcquiringBranch());
        boolean isBranchUser = currentUser != null && !isSuperAdmin && !isCdAdmin && currentUser.isBranchScoped();

        List<MainApplicationStatus> availableStatuses = java.util.Arrays.asList(MainApplicationStatus.values());

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("isSuperAdmin", isSuperAdmin);
        model.addAttribute("isCdAdmin", isCdAdmin);
        model.addAttribute("isBranchUser", isBranchUser);
        String selectedBranchName = "";
        if (filter != null && filter.getBranchId() != null) {
            com.uttarabank.bqrmerchantacquisition.domain.branch.Branch selectedBranch = branchRepository.findById(filter.getBranchId()).orElse(null);
            if (selectedBranch != null) {
                selectedBranchName = selectedBranch.getBranchName() + " (" + selectedBranch.getBranchCode() + ")";
            }
        }
        model.addAttribute("selectedBranchName", selectedBranchName);
        model.addAttribute("zones", zoneRepository.findByStatusTrueOrderByZoneNameAsc());
        model.addAttribute("branches", branchRepository.findAll());
        model.addAttribute("statuses", availableStatuses);
        model.addAttribute("filter", filter);
        model.addAttribute("statistics", applicationService.getStatistics(currentUser));
        model.addAttribute("activeMenu", "applications");
        return "application/index";
    }

    @GetMapping("/export")
    @PreAuthorize("hasAuthority('REPORT_EXPORT')")
    public ResponseEntity<org.springframework.core.io.Resource> exportApplications(
            @ModelAttribute("filter") ApplicationFilterDto filter) {
        User currentUser = dashboardService.getCurrentUser();
        java.io.ByteArrayInputStream in = applicationService.exportApplicationsToExcel(filter, currentUser);
        org.springframework.core.io.InputStreamResource resource = new org.springframework.core.io.InputStreamResource(in);
        String filename = "Merchant_Applications_" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(resource);
    }

    @GetMapping("/check-terminal-mobile")
    @org.springframework.web.bind.annotation.ResponseBody
    public ResponseEntity<java.util.Map<String, Object>> checkTerminalMobile(
            @RequestParam("mobile") String mobile,
            @RequestParam(value = "settlementAccount", required = false) String settlementAccount,
            @RequestParam(value = "terminalId", required = false) Long terminalId,
            @RequestParam(value = "applicationId", required = false) Long applicationId) {

        if (mobile == null || mobile.isBlank()) {
            return ResponseEntity.ok(java.util.Map.of("exists", false, "valid", false));
        }
        String normalized = mobile.trim();
        String targetSettlement = settlementAccount != null && !settlementAccount.isBlank() ? settlementAccount.trim() : null;
        if (targetSettlement == null && applicationId != null && applicationId > 0) {
            targetSettlement = applicationRepository.findById(applicationId)
                    .map(com.uttarabank.bqrmerchantacquisition.domain.application.Application::getSettlementAccount)
                    .orElse(null);
        }

        boolean exists = false;
        if (targetSettlement != null && !targetSettlement.isBlank()) {
            if (terminalId != null && terminalId > 0) {
                exists = terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccountAndIdNot(normalized, targetSettlement, terminalId);
            } else {
                exists = terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccount(normalized, targetSettlement);
            }
        } else if (applicationId != null && applicationId > 0) {
            if (terminalId != null && terminalId > 0) {
                exists = terminalRepository.existsByTerminalMobileNoAndApplication_IdAndIdNot(normalized, applicationId, terminalId);
            } else {
                exists = terminalRepository.existsByTerminalMobileNoAndApplication_Id(normalized, applicationId);
            }
        }

        return ResponseEntity.ok(java.util.Map.of(
                "exists", exists,
                "message",
                exists ? "This mobile number is already in use under this settlement account."
                        : "Available"));
    }

    @GetMapping("/check-settlement-account")
    @org.springframework.web.bind.annotation.ResponseBody
    public ResponseEntity<java.util.Map<String, Object>> checkSettlementAccount(
            @RequestParam("account") String account,
            @RequestParam(value = "applicationId", required = false) Long applicationId) {

        if (account == null || account.trim().isBlank()) {
            return ResponseEntity.ok(java.util.Map.of("exists", false, "valid", false));
        }

        String normalized = account.trim();
        boolean exists;
        if (applicationId != null && applicationId > 0) {
            exists = applicationRepository.existsBySettlementAccountAndIdNot(normalized, applicationId);
        } else {
            exists = applicationRepository.existsBySettlementAccount(normalized);
        }

        return ResponseEntity.ok(java.util.Map.of(
                "exists", exists,
                "account", normalized,
                "message", exists ? "Settlement account already exists in another application."
                        : "Account number is available."));
    }

    @GetMapping("/create")
    public String createForm(Model model, HttpSession session) {
        // Clear any old retained file on fresh page visit
        session.removeAttribute("BQR_RETAINED_APPLICATION_FILE");

        User currentUser = dashboardService.getCurrentUser();
        ApplicationFormDto formDto = new ApplicationFormDto();
        formDto.setAgreementDate(java.time.LocalDate.now());
        // Only auto-bind branchId for local branch makers (branch-scoped users)
        if (currentUser != null && currentUser.isBranchScoped() && currentUser.getBranch() != null) {
            formDto.setBranchId(currentUser.getBranch().getId());
        } else {
            formDto.setBranchId(null);
        }
        List<com.uttarabank.bqrmerchantacquisition.domain.application.PaymentMode> availablePaymentModes = getAvailablePaymentModes();
        if (formDto.getPaymentMethod() == null || formDto.getPaymentMethod().isBlank()) {
            boolean hasOwnAccount = availablePaymentModes.stream()
                    .anyMatch(m -> m.getPaymentMode() != null
                            && "Own Account".equalsIgnoreCase(m.getPaymentMode().trim()));
            if (hasOwnAccount) {
                formDto.setPaymentMethod("Own Account");
            } else if (!availablePaymentModes.isEmpty()) {
                formDto.setPaymentMethod(availablePaymentModes.get(0).getPaymentMode());
            } else {
                formDto.setPaymentMethod("");
            }
        }

        formDto.setOnUsMdrAccount(getDefaultMdrRate("MDR_DEFAULT_ON_US_ACCOUNT"));
        formDto.setOnUsMdrCredit(getDefaultMdrRate("MDR_DEFAULT_ON_US_CREDIT"));
        formDto.setOtherMdrAccount(getDefaultMdrRate("MDR_DEFAULT_OTHER_ACCOUNT"));
        formDto.setOtherMdrCredit(getDefaultMdrRate("MDR_DEFAULT_OTHER_CREDIT"));

        // Generate and bind Idempotency Token
        String formToken = UUID.randomUUID().toString();
        session.setAttribute("BQR_CREATE_FORM_TOKEN", formToken);

        model.addAttribute("applicationForm", formDto);
        model.addAttribute("formToken", formToken);
        model.addAttribute("branches", branchRepository.findAll());
        model.addAttribute("districts", districtRepository.findAllByOrderByDistrictNameAsc());
        model.addAttribute("businessTypes", businessTypeRepository.findAll());
        model.addAttribute("terminalTypes", terminalTypeRepository.findAll());
        model.addAttribute("paymentModes", availablePaymentModes);
        model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
        model.addAttribute("activeMenu", "create-application");
        return "application/create";
    }

    @PostMapping("/create")
    public String createApplication(
            @Validated({Default.class, SubmitGroup.class}) @ModelAttribute("applicationForm") ApplicationFormDto formDto,
            BindingResult bindingResult,
            @RequestParam(value = "formToken", required = false) String formToken,
            @RequestParam(value = "clearRetainedFile", required = false) Boolean clearRetainedFile,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        enforceConfiguredMdrIfLocked(formDto);

        // Handle explicit file clear request
        if (Boolean.TRUE.equals(clearRetainedFile)) {
            session.removeAttribute("BQR_RETAINED_APPLICATION_FILE");
        }

        // Cache or restore uploaded application form file across validation failures
        if (formDto.getApplicationFormFile() != null && !formDto.getApplicationFormFile().isEmpty()) {
            com.uttarabank.bqrmerchantacquisition.util.RetainedMultipartFile retained = com.uttarabank.bqrmerchantacquisition.util.RetainedMultipartFile
                    .from(formDto.getApplicationFormFile());
            if (retained != null) {
                session.setAttribute("BQR_RETAINED_APPLICATION_FILE", retained);
                formDto.setApplicationFormFile(retained);
            }
        } else {
            com.uttarabank.bqrmerchantacquisition.util.RetainedMultipartFile retained = (com.uttarabank.bqrmerchantacquisition.util.RetainedMultipartFile) session
                    .getAttribute("BQR_RETAINED_APPLICATION_FILE");
            if (retained != null && !retained.isEmpty()) {
                formDto.setApplicationFormFile(retained);
            }
        }

        // 1. Idempotency Token Validation (Prevent Double Submission)
        String sessionToken = (String) session.getAttribute("BQR_CREATE_FORM_TOKEN");
        if (formToken == null || sessionToken == null || !formToken.equals(sessionToken)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Duplicate submission prevented: This application has already been processed or submitted.");
            return "redirect:/applications";
        }

        if (bindingResult.hasErrors()) {
            // Re-generate token so user can fix validation errors and submit
            String newToken = UUID.randomUUID().toString();
            session.setAttribute("BQR_CREATE_FORM_TOKEN", newToken);

            populateRetainedFileModel(session, model);
            model.addAttribute("formToken", newToken);
            model.addAttribute("branches", branchRepository.findAll());
            model.addAttribute("districts", districtRepository.findAllByOrderByDistrictNameAsc());
            model.addAttribute("businessTypes", businessTypeRepository.findAll());
            model.addAttribute("terminalTypes", terminalTypeRepository.findAll());
            model.addAttribute("paymentModes", getAvailablePaymentModes());
            model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
            model.addAttribute("activeMenu", "create-application");
            return "application/create";
        }

        // Consume token atomically before creating
        session.removeAttribute("BQR_CREATE_FORM_TOKEN");

        try {
            User currentUser = dashboardService.getCurrentUser();
            ApplicationResponseDto created = applicationService.createApplication(formDto, currentUser);
            session.removeAttribute("BQR_RETAINED_APPLICATION_FILE");
            redirectAttributes.addFlashAttribute("successMessage",
                    "Application " + created.getApplicationNo() + " created and submitted successfully!");
            return "redirect:/applications";
        } catch (Exception e) {
            // Restore token in case of business/database failure
            String newToken = UUID.randomUUID().toString();
            session.setAttribute("BQR_CREATE_FORM_TOKEN", newToken);

            populateRetainedFileModel(session, model);
            model.addAttribute("formToken", newToken);
            model.addAttribute("branches", branchRepository.findAll());
            model.addAttribute("districts", districtRepository.findAllByOrderByDistrictNameAsc());
            model.addAttribute("businessTypes", businessTypeRepository.findAll());
            model.addAttribute("terminalTypes", terminalTypeRepository.findAll());
            model.addAttribute("paymentModes", getAvailablePaymentModes());
            model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
            model.addAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            model.addAttribute("activeMenu", "create-application");
            return "application/create";
        }
    }

    @PostMapping("/draft")
    public String createDraftApplication(@Valid @ModelAttribute("applicationForm") ApplicationFormDto formDto,
            BindingResult bindingResult,
            @RequestParam(value = "formToken", required = false) String formToken,
            @RequestParam(value = "clearRetainedFile", required = false) Boolean clearRetainedFile,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        enforceConfiguredMdrIfLocked(formDto);

        if (Boolean.TRUE.equals(clearRetainedFile)) {
            session.removeAttribute("BQR_RETAINED_APPLICATION_FILE");
        }

        if (formDto.getApplicationFormFile() != null && !formDto.getApplicationFormFile().isEmpty()) {
            com.uttarabank.bqrmerchantacquisition.util.RetainedMultipartFile retained = com.uttarabank.bqrmerchantacquisition.util.RetainedMultipartFile
                    .from(formDto.getApplicationFormFile());
            if (retained != null) {
                session.setAttribute("BQR_RETAINED_APPLICATION_FILE", retained);
                formDto.setApplicationFormFile(retained);
            }
        } else {
            com.uttarabank.bqrmerchantacquisition.util.RetainedMultipartFile retained = (com.uttarabank.bqrmerchantacquisition.util.RetainedMultipartFile) session
                    .getAttribute("BQR_RETAINED_APPLICATION_FILE");
            if (retained != null && !retained.isEmpty()) {
                formDto.setApplicationFormFile(retained);
            }
        }

        String sessionToken = (String) session.getAttribute("BQR_CREATE_FORM_TOKEN");
        if (formToken == null || sessionToken == null || !formToken.equals(sessionToken)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Duplicate submission prevented: This application has already been processed or submitted.");
            return "redirect:/applications";
        }

        if (bindingResult.hasErrors()) {
            String newToken = UUID.randomUUID().toString();
            session.setAttribute("BQR_CREATE_FORM_TOKEN", newToken);

            populateRetainedFileModel(session, model);
            model.addAttribute("formToken", newToken);
            model.addAttribute("branches", branchRepository.findAll());
            model.addAttribute("districts", districtRepository.findAllByOrderByDistrictNameAsc());
            model.addAttribute("businessTypes", businessTypeRepository.findAll());
            model.addAttribute("terminalTypes", terminalTypeRepository.findAll());
            model.addAttribute("paymentModes", getAvailablePaymentModes());
            model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
            model.addAttribute("activeMenu", "create-application");
            return "application/create";
        }

        session.removeAttribute("BQR_CREATE_FORM_TOKEN");

        try {
            User currentUser = dashboardService.getCurrentUser();
            ApplicationResponseDto created = applicationService.createDraftApplication(formDto, currentUser);
            session.removeAttribute("BQR_RETAINED_APPLICATION_FILE");
            redirectAttributes.addFlashAttribute("successMessage",
                    "Application " + created.getApplicationNo() + " saved as draft.");
            return "redirect:/applications?status=DRAFT";
        } catch (Exception e) {
            String newToken = UUID.randomUUID().toString();
            session.setAttribute("BQR_CREATE_FORM_TOKEN", newToken);

            populateRetainedFileModel(session, model);
            model.addAttribute("formToken", newToken);
            model.addAttribute("branches", branchRepository.findAll());
            model.addAttribute("districts", districtRepository.findAllByOrderByDistrictNameAsc());
            model.addAttribute("businessTypes", businessTypeRepository.findAll());
            model.addAttribute("terminalTypes", terminalTypeRepository.findAll());
            model.addAttribute("paymentModes", getAvailablePaymentModes());
            model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
            model.addAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            model.addAttribute("activeMenu", "create-application");
            return "application/create";
        }
    }

    private void populateRetainedFileModel(HttpSession session, Model model) {
        com.uttarabank.bqrmerchantacquisition.util.RetainedMultipartFile retained = (com.uttarabank.bqrmerchantacquisition.util.RetainedMultipartFile) session
                .getAttribute("BQR_RETAINED_APPLICATION_FILE");
        if (retained != null && !retained.isEmpty()) {
            model.addAttribute("retainedFileName", retained.getOriginalFilename());
            long kb = Math.max(1, retained.getSize() / 1024);
            model.addAttribute("retainedFileSize", kb + " KB");
        }
    }

    @GetMapping("/{id}")
    public String viewApplication(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            ApplicationResponseDto application = applicationService.getApplicationById(id, currentUser);
            model.addAttribute("app", application);
            model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
            model.addAttribute("availableMachines", inventoryService.getAvailableMachines());
            model.addAttribute("activeMenu", "applications");
            return "application/view";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/applications";
        }
    }

    @GetMapping("/{id}/document")
    public Object viewDocument(@PathVariable("id") Long id, Model model) {
        User currentUser = dashboardService.getCurrentUser();
        try {
            Resource file = applicationService.getApplicationDocument(id, currentUser);
            String filename = file.getFilename();
            String contentType = "application/octet-stream";

            if (filename != null) {
                if (filename.toLowerCase().endsWith(".pdf")) {
                    contentType = "application/pdf";
                } else if (filename.toLowerCase().endsWith(".jpg") || filename.toLowerCase().endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else if (filename.toLowerCase().endsWith(".png")) {
                    contentType = "image/png";
                }
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .body(file);
        } catch (BusinessException e) {
            ModelAndView mav = new ModelAndView("error/document-error");
            mav.setStatus(HttpStatus.FORBIDDEN);
            mav.addObject("errorCode", "403");
            mav.addObject("errorTitle", "Unauthorized Document Access");
            mav.addObject("errorMessage", e.getMessage() != null ? e.getMessage()
                    : "Access Denied: You are not authorized to view or access documents belonging to another branch.");
            mav.addObject("applicationId", id);
            return mav;
        } catch (ResourceNotFoundException e) {
            ModelAndView mav = new ModelAndView("error/document-error");
            mav.setStatus(HttpStatus.NOT_FOUND);
            mav.addObject("errorCode", "404");
            mav.addObject("errorTitle", "Document Not Found");
            mav.addObject("errorMessage", "The requested application or attached document file does not exist.");
            mav.addObject("applicationId", id);
            return mav;
        } catch (Exception e) {
            ModelAndView mav = new ModelAndView("error/document-error");
            mav.setStatus(HttpStatus.FORBIDDEN);
            mav.addObject("errorCode", "403");
            mav.addObject("errorTitle", "Document Access Restricted");
            mav.addObject("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            mav.addObject("applicationId", id);
            return mav;
        }
    }

    private Map<String, String> getUploadedDocumentsMap(Long applicationId) {
        Map<String, String> map = new HashMap<>();
        if (applicationId != null && applicationDocumentRepository != null) {
            List<ApplicationDocument> docs = applicationDocumentRepository.findByApplicationId(applicationId);
            if (docs != null) {
                docs.forEach(d -> {
                    if (d.getDocumentType() != null && d.getFileName() != null) {
                        map.put(d.getDocumentType(), d.getFileName());
                    }
                });
            }
        }
        return map;
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyAuthority('APP_EDIT', 'BRANCH_MAKER', 'ROLE_BRANCH_MAKER', 'ADMIN', 'ROLE_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN') and !hasAnyAuthority('BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')")
    public String editForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            Application application = applicationService.getApplicationEntity(id, currentUser);
            ApplicationFormDto formDto = applicationMapper.toFormDto(application);

            ApplicationFormDocument doc = applicationFormRepository.findByApplicationId(id).orElse(null);
            boolean hasDoc = (doc != null && doc.getFilePath() != null);
            String docFileName = hasDoc ? Paths.get(doc.getFilePath()).getFileName().toString() : null;

            model.addAttribute("applicationForm", formDto);
            model.addAttribute("hasExistingDocument", hasDoc);
            model.addAttribute("existingDocumentFilename", docFileName);
            model.addAttribute("uploadedDocuments", getUploadedDocumentsMap(id));
            model.addAttribute("branches", branchRepository.findAll());
            model.addAttribute("districts", districtRepository.findAllByOrderByDistrictNameAsc());
            model.addAttribute("businessTypes", businessTypeRepository.findAll());
            model.addAttribute("terminalTypes", terminalTypeRepository.findAll());
            model.addAttribute("paymentModes", getAvailablePaymentModes());
            model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
            model.addAttribute("appStatus", application.getStatus());
            model.addAttribute("rejectionReason",
                    application.getRejectionReason() != null ? application.getRejectionReason()
                            : (application.getStatus() == ApplicationStatus.REJECTED ? application.getRemarks() : null));
            model.addAttribute("activeMenu", "applications");
            return "application/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/applications";
        }
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("hasAnyAuthority('APP_EDIT', 'BRANCH_MAKER', 'ROLE_BRANCH_MAKER', 'ADMIN', 'ROLE_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN') and !hasAnyAuthority('BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')")
    public String updateApplication(@PathVariable("id") Long id,
            @Validated({Default.class, SubmitGroup.class}) @ModelAttribute("applicationForm") ApplicationFormDto formDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        enforceConfiguredMdrIfLocked(formDto);

        ApplicationFormDocument doc = applicationFormRepository.findByApplicationId(id).orElse(null);
        boolean hasDoc = (doc != null && doc.getFilePath() != null);
        String docFileName = hasDoc ? Paths.get(doc.getFilePath()).getFileName().toString() : null;

        if (bindingResult.hasErrors()) {
            model.addAttribute("hasExistingDocument", hasDoc);
            model.addAttribute("existingDocumentFilename", docFileName);
            model.addAttribute("uploadedDocuments", getUploadedDocumentsMap(id));
            model.addAttribute("branches", branchRepository.findAll());
            model.addAttribute("districts", districtRepository.findAllByOrderByDistrictNameAsc());
            model.addAttribute("businessTypes", businessTypeRepository.findAll());
            model.addAttribute("terminalTypes", terminalTypeRepository.findAll());
            model.addAttribute("paymentModes", getAvailablePaymentModes());
            model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
            applicationRepository.findById(id).ifPresent(a -> {
                model.addAttribute("appStatus", a.getStatus());
                model.addAttribute("rejectionReason",
                        a.getRejectionReason() != null ? a.getRejectionReason()
                                : (a.getStatus() == ApplicationStatus.REJECTED ? a.getRemarks() : null));
            });
            model.addAttribute("activeMenu", "applications");
            return "application/edit";
        }

        try {
            User currentUser = dashboardService.getCurrentUser();
            ApplicationResponseDto updated = applicationService.updateApplication(id, formDto, currentUser);
            String message = updated.getStatus() == ApplicationStatus.SUBMITTED
                    ? "Application " + updated.getApplicationNo() + " submitted successfully!"
                    : "Application " + updated.getApplicationNo() + " updated successfully!";
            redirectAttributes.addFlashAttribute("successMessage", message);
            return "redirect:/applications/" + id;
        } catch (Exception e) {
            model.addAttribute("hasExistingDocument", hasDoc);
            model.addAttribute("existingDocumentFilename", docFileName);
            model.addAttribute("uploadedDocuments", getUploadedDocumentsMap(id));
            model.addAttribute("branches", branchRepository.findAll());
            model.addAttribute("districts", districtRepository.findAllByOrderByDistrictNameAsc());
            model.addAttribute("businessTypes", businessTypeRepository.findAll());
            model.addAttribute("terminalTypes", terminalTypeRepository.findAll());
            model.addAttribute("paymentModes", getAvailablePaymentModes());
            model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
            applicationRepository.findById(id).ifPresent(a -> {
                model.addAttribute("appStatus", a.getStatus());
                model.addAttribute("rejectionReason",
                        a.getRejectionReason() != null ? a.getRejectionReason()
                                : (a.getStatus() == ApplicationStatus.REJECTED ? a.getRemarks() : null));
            });
            model.addAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            model.addAttribute("activeMenu", "applications");
            return "application/edit";
        }
    }

    @PostMapping("/{id}/draft")
    @PreAuthorize("hasAnyAuthority('APP_EDIT', 'APP_DRAFT', 'BRANCH_MAKER', 'ROLE_BRANCH_MAKER', 'ADMIN', 'ROLE_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN') and !hasAnyAuthority('BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')")
    public String updateDraftApplication(@PathVariable("id") Long id,
            @Valid @ModelAttribute("applicationForm") ApplicationFormDto formDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        enforceConfiguredMdrIfLocked(formDto);

        ApplicationFormDocument doc = applicationFormRepository.findByApplicationId(id).orElse(null);
        boolean hasDoc = (doc != null && doc.getFilePath() != null);
        String docFileName = hasDoc ? Paths.get(doc.getFilePath()).getFileName().toString() : null;

        if (bindingResult.hasErrors()) {
            model.addAttribute("hasExistingDocument", hasDoc);
            model.addAttribute("existingDocumentFilename", docFileName);
            model.addAttribute("uploadedDocuments", getUploadedDocumentsMap(id));
            model.addAttribute("branches", branchRepository.findAll());
            model.addAttribute("districts", districtRepository.findAllByOrderByDistrictNameAsc());
            model.addAttribute("businessTypes", businessTypeRepository.findAll());
            model.addAttribute("terminalTypes", terminalTypeRepository.findAll());
            model.addAttribute("paymentModes", getAvailablePaymentModes());
            model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
            applicationRepository.findById(id).ifPresent(a -> model.addAttribute("appStatus", a.getStatus()));
            model.addAttribute("activeMenu", "applications");
            return "application/edit";
        }

        try {
            User currentUser = dashboardService.getCurrentUser();
            ApplicationResponseDto updated = applicationService.updateDraftApplication(id, formDto, currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Draft application " + updated.getApplicationNo() + " updated successfully!");
            return "redirect:/applications?status=DRAFT";
        } catch (Exception e) {
            model.addAttribute("hasExistingDocument", hasDoc);
            model.addAttribute("existingDocumentFilename", docFileName);
            model.addAttribute("uploadedDocuments", getUploadedDocumentsMap(id));
            model.addAttribute("branches", branchRepository.findAll());
            model.addAttribute("districts", districtRepository.findAllByOrderByDistrictNameAsc());
            model.addAttribute("businessTypes", businessTypeRepository.findAll());
            model.addAttribute("terminalTypes", terminalTypeRepository.findAll());
            model.addAttribute("paymentModes", getAvailablePaymentModes());
            model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
            applicationRepository.findById(id).ifPresent(a -> model.addAttribute("appStatus", a.getStatus()));
            model.addAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            model.addAttribute("activeMenu", "applications");
            return "application/edit";
        }
    }

    @PostMapping("/{id}/submit-draft")
    @PreAuthorize("hasAnyAuthority('APP_EDIT', 'APP_CREATE', 'BRANCH_MAKER', 'ROLE_BRANCH_MAKER', 'ADMIN', 'ROLE_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN') and !hasAnyAuthority('BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')")
    public String submitDraftApplication(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.submitDraftApplication(id, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Draft application submitted successfully!");
            return "redirect:/applications/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/applications?status=DRAFT";
        }
    }

    @PostMapping("/{id}/resubmit")
    @PreAuthorize("hasAnyAuthority('APP_EDIT', 'BRANCH_MAKER', 'ROLE_BRANCH_MAKER', 'ADMIN', 'ROLE_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN') and !hasAnyAuthority('BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')")
    public String resubmitApplication(@PathVariable("id") Long id,
            @Validated({Default.class, SubmitGroup.class}) @ModelAttribute("applicationForm") ApplicationFormDto formDto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        enforceConfiguredMdrIfLocked(formDto);

        ApplicationFormDocument doc = applicationFormRepository.findByApplicationId(id).orElse(null);
        boolean hasDoc = (doc != null && doc.getFilePath() != null);
        String docFileName = hasDoc ? Paths.get(doc.getFilePath()).getFileName().toString() : null;

        if (bindingResult.hasErrors()) {
            model.addAttribute("hasExistingDocument", hasDoc);
            model.addAttribute("existingDocumentFilename", docFileName);
            model.addAttribute("uploadedDocuments", getUploadedDocumentsMap(id));
            model.addAttribute("branches", branchRepository.findAll());
            model.addAttribute("districts", districtRepository.findAllByOrderByDistrictNameAsc());
            model.addAttribute("businessTypes", businessTypeRepository.findAll());
            model.addAttribute("terminalTypes", terminalTypeRepository.findAll());
            model.addAttribute("paymentModes", getAvailablePaymentModes());
            model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
            model.addAttribute("appStatus", ApplicationStatus.REJECTED);
            applicationRepository.findById(id).ifPresent(a -> model.addAttribute("rejectionReason",
                    a.getRejectionReason() != null ? a.getRejectionReason() : a.getRemarks()));
            model.addAttribute("activeMenu", "applications");
            return "application/edit";
        }

        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.resubmitApplication(id, formDto, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Application resubmitted successfully!");
            return "redirect:/applications/" + id;
        } catch (Exception e) {
            model.addAttribute("hasExistingDocument", hasDoc);
            model.addAttribute("existingDocumentFilename", docFileName);
            model.addAttribute("uploadedDocuments", getUploadedDocumentsMap(id));
            model.addAttribute("branches", branchRepository.findAll());
            model.addAttribute("districts", districtRepository.findAllByOrderByDistrictNameAsc());
            model.addAttribute("businessTypes", businessTypeRepository.findAll());
            model.addAttribute("terminalTypes", terminalTypeRepository.findAll());
            model.addAttribute("paymentModes", getAvailablePaymentModes());
            model.addAttribute("mccCodes", mccCodeRepository.findAllByOrderByCodeAsc());
            model.addAttribute("appStatus", ApplicationStatus.REJECTED);
            applicationRepository.findById(id).ifPresent(a -> model.addAttribute("rejectionReason",
                    a.getRejectionReason() != null ? a.getRejectionReason() : a.getRemarks()));
            model.addAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            model.addAttribute("activeMenu", "applications");
            return "application/edit";
        }
    }

    @PostMapping("/{id}/terminals")
    @PreAuthorize("hasAnyAuthority('APP_CREATE', 'APP_EDIT', 'BRANCH_MAKER', 'ROLE_BRANCH_MAKER', 'ADMIN', 'ROLE_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN') and !hasAnyAuthority('BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')")
    public String addTerminal(@PathVariable("id") Long id,
            @Valid @ModelAttribute("newTerminal") TerminalFormDto formDto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            String firstError = bindingResult.getFieldErrors().stream()
                    .findFirst()
                    .map(fieldError -> fieldError.getDefaultMessage())
                    .orElse("Please fix the terminal details and try again.");
            redirectAttributes.addFlashAttribute("errorMessage", firstError);
            return "redirect:/applications/" + id;
        }

        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.addTerminal(id, formDto, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "New terminal added and submitted for approval.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
        }
        return "redirect:/applications/" + id;
    }

    @PostMapping("/{id}/terminals/{terminalId}/edit")
    @PreAuthorize("hasAnyAuthority('APP_EDIT', 'BRANCH_MAKER', 'ROLE_BRANCH_MAKER', 'ADMIN', 'ROLE_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN') and !hasAnyAuthority('BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')")
    public String editTerminal(@PathVariable("id") Long id,
                               @PathVariable("terminalId") Long terminalId,
                               @Valid @ModelAttribute("terminalForm") TerminalFormDto formDto,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            String firstError = bindingResult.getFieldErrors().stream()
                    .findFirst()
                    .map(fe -> fe.getDefaultMessage())
                    .orElse("Validation failed on terminal data.");
            redirectAttributes.addFlashAttribute("errorMessage", firstError);
            return "redirect:/applications/" + id;
        }

        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.updateTerminal(id, terminalId, formDto, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Terminal updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
        }
        return "redirect:/applications/" + id;
    }

    @PostMapping("/{id}/terminals/{terminalId}/delete")
    @PreAuthorize("hasAnyAuthority('APP_DELETE', 'APP_EDIT', 'BRANCH_MAKER', 'ROLE_BRANCH_MAKER', 'ADMIN', 'ROLE_ADMIN', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN') and !hasAnyAuthority('BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')")
    public String deleteTerminal(@PathVariable("id") Long id,
                                 @PathVariable("terminalId") Long terminalId,
                                 RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.deleteTerminal(id, terminalId, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Pending terminal deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
        }
        return "redirect:/applications/" + id;
    }

    @PostMapping("/{id}/terminals/{terminalId}/reject")
    @PreAuthorize("hasAnyAuthority('APP_CHECK', 'BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER', 'APP_APPROVE', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String rejectTerminal(@PathVariable("id") Long id,
                                 @PathVariable("terminalId") Long terminalId,
                                 @RequestParam("reason") String reason,
                                 RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.rejectTerminal(id, terminalId, reason, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Terminal rejected successfully. The parent application remains active.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
        }
        return "redirect:/applications/" + id;
    }

    @PostMapping("/{id}/authorize-branch")
    @PreAuthorize("hasAnyAuthority('APP_CHECK', 'BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN') and !hasAnyAuthority('POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN')")
    public String authorizeByBranch(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.authorizeByBranch(id, currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Application authorized by branch checker successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
        }
        return "redirect:/applications/" + id;
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyAuthority('APP_APPROVE', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN') and !hasAnyAuthority('BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')")
    public String approveApplication(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.approveApplication(id, currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Application approved successfully by Card Division!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
        }
        return "redirect:/applications/" + id;
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyAuthority('APP_CHECK', 'BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER', 'APP_APPROVE', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String rejectApplication(@PathVariable("id") Long id,
            @RequestParam("reason") String reason,
            RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.rejectApplication(id, reason, currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Application returned/rejected with reason provided.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
        }
        return "redirect:/applications/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteApplication(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.deleteApplication(id, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Application deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
        }
        return "redirect:/applications";
    }

    @GetMapping("/{id}/print")
    public String printApplication(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            ApplicationResponseDto application = applicationService.getApplicationById(id, currentUser);
            model.addAttribute("app", application);
            return "application/print";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/applications";
        }
    }

    @GetMapping("/{id}/documents/{docType}")
    public ResponseEntity<Resource> downloadSupportingDocument(
            @PathVariable Long id,
            @PathVariable String docType) {
        User currentUser = dashboardService.getCurrentUser();
        Resource resource = applicationService.getApplicationSupportingDocument(id, docType, currentUser);
        String filename = applicationService.getSupportingDocumentFileName(id, docType);

        String contentType = "application/octet-stream";
        String lower = filename.toLowerCase();
        if (lower.endsWith(".pdf")) {
            contentType = "application/pdf";
        } else if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            contentType = "image/jpeg";
        } else if (lower.endsWith(".png")) {
            contentType = "image/png";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }

    @PostMapping("/{id}/processing-step")
    @PreAuthorize("hasAnyAuthority('APP_APPROVE', 'ITCL_EXPORT', 'TERMINAL_MANAGE', 'INVENTORY_MANAGE', 'POS_ACTIVATE', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String recordProcessingStep(
            @PathVariable("id") Long id,
            @RequestParam("step") ProcessingSubStatus step,
            @RequestParam(value = "remarks", required = false) String remarks,
            RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.recordProcessingStep(id, step, remarks, currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Processing activity updated: " + step.getDisplayName());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
        }
        return "redirect:/applications/" + id;
    }

    @PostMapping("/{id}/machine-received")
    @PreAuthorize("hasAnyAuthority('APP_APPROVE', 'ITCL_EXPORT', 'TERMINAL_MANAGE', 'INVENTORY_MANAGE', 'POS_ACTIVATE', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN', 'APP_CREATE', 'APP_EDIT', 'APP_CHECK', 'BRANCH_MAKER', 'ROLE_BRANCH_MAKER', 'BRANCH_CHECKER', 'ROLE_BRANCH_CHECKER')")
    public String toggleMachineReceived(
            @PathVariable("id") Long id,
            @RequestParam("received") boolean received,
            @RequestParam(value = "remarks", required = false) String remarks,
            RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.toggleMachineReceivedFromItcl(id, received, remarks, currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    received ? "Marked 'Machine Received from ITCL' as Done."
                             : "Marked 'Machine Received from ITCL' as Undone.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
        }
        return "redirect:/applications/" + id;
    }

    @GetMapping("/{id}/itcl-form")
    @PreAuthorize("hasAnyAuthority('ITCL_EXPORT', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public ResponseEntity<Resource> downloadItclConfigurationForm(@PathVariable("id") Long id) {
        User currentUser = dashboardService.getCurrentUser();
        // Validates branch access and existence
        ApplicationResponseDto appDto = applicationService.getApplicationById(id, currentUser);

        java.io.ByteArrayInputStream stream = itclExportService.generateItclConfigurationFormPdf(id);
        applicationService.recordProcessingStepIfEligible(
                id,
                ProcessingSubStatus.ITCL_FORM_GENERATED,
                "ITCL POS Configuration Form PDF generated",
                currentUser);
        String filename = "ITCL_POS_Configuration_Form_" + appDto.getApplicationNo() + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(new org.springframework.core.io.InputStreamResource(stream));
    }

    @GetMapping("/{id}/itcl-form/data")
    @PreAuthorize("hasAnyAuthority('ITCL_EXPORT', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    @org.springframework.web.bind.annotation.ResponseBody
    public ResponseEntity<com.uttarabank.bqrmerchantacquisition.export.dto.ItclConfigurationFormDto> getItclConfigurationFormData(
            @PathVariable("id") Long id) {
        User currentUser = dashboardService.getCurrentUser();
        applicationService.getApplicationById(id, currentUser);
        return ResponseEntity.ok(itclExportService.getItclConfigurationFormData(id));
    }

    @GetMapping("/{id}/itcl-form/edit")
    @PreAuthorize("hasAnyAuthority('ITCL_EXPORT', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String editItclConfigurationFormPage(
            @PathVariable("id") Long id,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            // Validates branch access and existence
            ApplicationResponseDto application = applicationService.getApplicationById(id, currentUser);
            model.addAttribute("app", application);
            model.addAttribute("itcl", itclExportService.getItclConfigurationFormData(id));
            model.addAttribute("activeMenu", "applications");
            return "application/itcl-edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/applications/" + id;
        }
    }

    @PostMapping("/{id}/itcl-form")
    @PreAuthorize("hasAnyAuthority('ITCL_EXPORT', 'POS_ADMIN', 'ROLE_POS_ADMIN', 'CD_ADMIN', 'ROLE_CD_ADMIN', 'ADMIN', 'ROLE_ADMIN', 'SUPER_ADMIN', 'ROLE_SUPER_ADMIN')")
    public String updateItclConfigurationForm(
            @PathVariable("id") Long id,
            @ModelAttribute com.uttarabank.bqrmerchantacquisition.export.dto.ItclConfigurationFormDto formDto,
            RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            applicationService.getApplicationById(id, currentUser);
            itclExportService.saveItclConfigurationFormEdits(id, formDto, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "ITCL Configuration Form updated successfully.");
            return "redirect:/applications/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/applications/" + id + "/itcl-form/edit";
        }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
        }
        return "redirect:/applications/" + id;
    }

    @GetMapping("/{id}/terminals/{terminalId}/acknowledgement-slip/pdf")
    public Object downloadAcknowledgementSlipTemplatePdf(
            @PathVariable("id") Long id,
            @PathVariable("terminalId") Long terminalId,
            RedirectAttributes redirectAttributes) {
        try {
            User currentUser = dashboardService.getCurrentUser();
            java.io.ByteArrayInputStream stream = posAcknowledgementSlipPdfService
                    .generateAcknowledgementSlipPdf(id, terminalId, currentUser);
            applicationService.recordProcessingStepIfEligible(
                    id,
                    ProcessingSubStatus.FORWARDING_LETTER_GENERATED,
                    "Forwarding / Acknowledgement Slip PDF generated",
                    currentUser);
            String filename = "POS_Acknowledgement_Slip_App" + id + "_T" + terminalId + ".pdf";
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(new org.springframework.core.io.InputStreamResource(stream));
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", ErrorMessageUtil.toUserFriendlyMessage(e));
            return "redirect:/applications/" + id;
        }
    }
}