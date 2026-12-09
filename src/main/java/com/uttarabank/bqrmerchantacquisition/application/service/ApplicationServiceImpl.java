package com.uttarabank.bqrmerchantacquisition.application.service;

import java.time.LocalDateTime;

import java.nio.file.StandardOpenOption;

import com.uttarabank.bqrmerchantacquisition.domain.application.FeesType;

import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFilterDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFormDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationResponseDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.TerminalFormDto;
import com.uttarabank.bqrmerchantacquisition.application.mapper.ApplicationMapper;
import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationDocumentRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationFormRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationDocument;
import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.application.workflow.ApplicationWorkflowService;
import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationFormDocument;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.MainApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.ProcessingSubStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.location.District;
import com.uttarabank.bqrmerchantacquisition.domain.location.DistrictRepository;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.exception.ResourceNotFoundException;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalRepository;
import com.uttarabank.bqrmerchantacquisition.validation.groups.SubmitGroup;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.groups.Default;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.core.io.Resource;
import com.uttarabank.bqrmerchantacquisition.application.repository.BusinessTypeRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.PaymentModeRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalTypeRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.BusinessType;
import com.uttarabank.bqrmerchantacquisition.domain.application.PaymentMode;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalType;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final BranchRepository branchRepository;
    private final DistrictRepository districtRepository;
    private final ApplicationMapper applicationMapper;
    private final ApplicationWorkflowService workflowService;
    private final AuditService auditService;
    private final ApplicationFormRepository applicationFormRepository;
    private final ApplicationDocumentRepository applicationDocumentRepository;
    private final TerminalRepository terminalRepository;
    private final com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService systemConfigurationService;
    private final BusinessTypeRepository businessTypeRepository;
    private final TerminalTypeRepository terminalTypeRepository;
    private final PaymentModeRepository paymentModeRepository;
    private final com.uttarabank.bqrmerchantacquisition.application.repository.BqrApplicationStatusHistoryRepository statusHistoryRepository;
    private Validator validator;

    public ApplicationServiceImpl(ApplicationRepository applicationRepository,
            BranchRepository branchRepository,
            DistrictRepository districtRepository,
            ApplicationMapper applicationMapper,
            ApplicationWorkflowService workflowService,
            @org.springframework.context.annotation.Lazy AuditService auditService,
            ApplicationFormRepository applicationFormRepository,
            ApplicationDocumentRepository applicationDocumentRepository,
            TerminalRepository terminalRepository,
            @org.springframework.context.annotation.Lazy com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService systemConfigurationService,
            BusinessTypeRepository businessTypeRepository,
            TerminalTypeRepository terminalTypeRepository,
            PaymentModeRepository paymentModeRepository,
            com.uttarabank.bqrmerchantacquisition.application.repository.BqrApplicationStatusHistoryRepository statusHistoryRepository) {
        this.applicationRepository = applicationRepository;
        this.branchRepository = branchRepository;
        this.districtRepository = districtRepository;
        this.applicationMapper = applicationMapper;
        this.workflowService = workflowService;
        this.auditService = auditService;
        this.applicationFormRepository = applicationFormRepository;
        this.applicationDocumentRepository = applicationDocumentRepository;
        this.terminalRepository = terminalRepository;
        this.systemConfigurationService = systemConfigurationService;
        this.businessTypeRepository = businessTypeRepository;
        this.terminalTypeRepository = terminalTypeRepository;
        this.paymentModeRepository = paymentModeRepository;
        this.statusHistoryRepository = statusHistoryRepository;
    }

    @Autowired(required = false)
    public void setValidator(Validator validator) {
        this.validator = validator;
    }

    private Validator getValidator() {
        if (this.validator == null) {
            this.validator = Validation.buildDefaultValidatorFactory().getValidator();
        }
        return this.validator;
    }

    @Override
    @Transactional
    public ApplicationResponseDto createApplication(ApplicationFormDto formDto, User currentUser) {
        return buildAndSaveNewApplication(formDto, currentUser, ApplicationStatus.SUBMITTED);
    }

    @Override
    @Transactional
    public ApplicationResponseDto createDraftApplication(ApplicationFormDto formDto, User currentUser) {
        return buildAndSaveNewApplication(formDto, currentUser, ApplicationStatus.DRAFT);
    }

    private ApplicationResponseDto buildAndSaveNewApplication(ApplicationFormDto formDto, User currentUser,
            ApplicationStatus status) {
        validateAndNormalizeLookupFields(formDto);

        Branch branch;
        if (currentUser.isBranchScoped()) {
            branch = currentUser.getBranch();
            if (branch == null) {
                throw new BusinessException("Branch User must be assigned to an official branch.");
            }
        } else if (formDto.getBranchId() != null) {
            branch = branchRepository.findById(formDto.getBranchId())
                    .orElseThrow(
                            () -> new ResourceNotFoundException("Branch not found with ID: " + formDto.getBranchId()));
        } else {
            branch = currentUser.getBranch();
            if (branch == null) {
                throw new BusinessException("Please select an acquiring branch for the application.");
            }
        }

        String applicationNo = generateApplicationNumber(status);

        District district = null;
        if (formDto.getDistrictId() != null) {
            district = districtRepository.findById(formDto.getDistrictId()).orElse(null);
        } else if (formDto.getDistrict() != null && !formDto.getDistrict().isBlank()) {
            district = districtRepository.findByDistrictNameIgnoreCase(formDto.getDistrict().trim()).orElse(null);
        }
        String districtName = district != null ? district.getDistrictName()
                : (formDto.getDistrict() != null ? formDto.getDistrict().trim() : "DHAKA");

        String settlementAccount = formDto.getSettlementAccount().trim();
        if (applicationRepository.existsBySettlementAccount(settlementAccount)) {
            throw new BusinessException(
                    "This settlement account is already registered under an existing application. Duplicate merchant applications are not allowed.");
        }

        String outletName = formDto.getOutletName() != null && !formDto.getOutletName().isBlank()
                ? formDto.getOutletName().trim() : formDto.getMerchantName().trim();
        String outletAddress = formDto.getOutletAddress() != null && !formDto.getOutletAddress().isBlank()
                ? formDto.getOutletAddress().trim()
                : (formDto.getContactAddress() != null ? formDto.getContactAddress().trim() : "");
        String headOfficeAddress = formDto.getHeadOfficeAddress() != null && !formDto.getHeadOfficeAddress().isBlank()
                ? formDto.getHeadOfficeAddress().trim()
                : (formDto.getCompanyAddress() != null ? formDto.getCompanyAddress().trim() : "");
        String contactAddress = !outletAddress.isBlank() ? outletAddress : headOfficeAddress;
        String companyAddress = !headOfficeAddress.isBlank() ? headOfficeAddress : outletAddress;

        Application application = Application.builder()
                .applicationNo(applicationNo)
                .agreementDate(formDto.getAgreementDate() != null ? formDto.getAgreementDate() : LocalDate.now())
                .branch(branch)
                .createdBy(currentUser)
                .merchantName(formDto.getMerchantName().trim())
                .outletName(outletName)
                .outletAddress(outletAddress)
                .contactAddress(contactAddress)
                .headOfficeAddress(headOfficeAddress)
                .companyAddress(companyAddress)
                .districtRef(district)
                .district(districtName)
                .postalCode(formDto.getPostalCode() != null ? formDto.getPostalCode().trim() : null)
                .outletLocation(formDto.getOutletLocation() != null ? formDto.getOutletLocation() : "Urban")
                .tradeLicenseNo(formDto.getTradeLicenseNo() != null ? formDto.getTradeLicenseNo().trim() : null)
                .tin(formDto.getTin() != null ? formDto.getTin().trim() : null)
                .bin(formDto.getBin() != null ? formDto.getBin().trim() : null)
                .contactNo(formDto.getContactNo().trim())
                .smsNotificationMobile(formDto.getSmsNotificationMobile() != null && !formDto.getSmsNotificationMobile().isBlank()
                        ? formDto.getSmsNotificationMobile().trim() : formDto.getContactNo().trim())
                .email(formDto.getEmail() != null ? formDto.getEmail().trim() : null)
                .headOfficePhone(formDto.getHeadOfficePhone() != null ? formDto.getHeadOfficePhone().trim() : null)
                .headOfficeEmail(formDto.getHeadOfficeEmail() != null ? formDto.getHeadOfficeEmail().trim() : null)
                .contactPersonName(formDto.getContactPersonName() != null ? formDto.getContactPersonName().trim() : null)
                .contactPersonDesignation(formDto.getContactPersonDesignation() != null ? formDto.getContactPersonDesignation().trim() : null)
                .contactPersonPostLocation(formDto.getContactPersonPostLocation() != null ? formDto.getContactPersonPostLocation().trim() : null)
                .contactPersonPhone(formDto.getContactPersonPhone() != null ? formDto.getContactPersonPhone().trim() : null)
                .contactPersonEmail(formDto.getContactPersonEmail() != null ? formDto.getContactPersonEmail().trim() : null)
                .businessType(formDto.getBusinessType() != null && !formDto.getBusinessType().isBlank()
                        ? formDto.getBusinessType().trim() : "Sole Proprietorship")
                .merchantType(formDto.getMerchantType() != null && !formDto.getMerchantType().isBlank()
                        ? formDto.getMerchantType().trim() : "Regular Merchant")
                .ownerName(formDto.getOwnerName().trim())
                .proprietorAddress(formDto.getProprietorAddress() != null && !formDto.getProprietorAddress().isBlank()
                        ? formDto.getProprietorAddress().trim() : contactAddress)
                .proprietorNid(formDto.getProprietorNid() != null ? formDto.getProprietorNid().trim() : null)
                .proprietorPhone(formDto.getProprietorPhone() != null ? formDto.getProprietorPhone().trim() : null)
                .proprietorEmail(formDto.getProprietorEmail() != null ? formDto.getProprietorEmail().trim() : null)
                .natureOfBusiness(formDto.getNatureOfBusiness() != null ? formDto.getNatureOfBusiness().trim() : null)
                .merchantCategoryCode(formDto.getMerchantCategoryCode() != null ? formDto.getMerchantCategoryCode().trim() : null)
                .floorAreaSqFt(formDto.getFloorAreaSqFt() != null ? formDto.getFloorAreaSqFt().trim() : null)
                .spaceOwnership(formDto.getSpaceOwnership() != null ? formDto.getSpaceOwnership() : "Owned")
                .yearsInBusiness(formDto.getYearsInBusiness())
                .yearsAtPresentAddress(formDto.getYearsAtPresentAddress())
                .monthlyTurnover(formDto.getMonthlyTurnover())
                .otherBankPos(formDto.getOtherBankPos() != null ? formDto.getOtherBankPos() : "No")
                .hasTradeLicenseDoc(formDto.isDocTradeLicense())
                .hasNidDoc(formDto.isDocNationalId())
                .hasPhotoDoc(formDto.isDocPhoto())
                .hasBankProofDoc(formDto.isDocBankProof())
                .hasTinCertDoc(formDto.isDocTinCert())
                .hasBinDoc(formDto.isDocBin())
                .hasPartnershipDeedDoc(formDto.isDocPartnershipDeed())
                .hasOtherDoc(formDto.isDocOther())
                .paymentMethod(formDto.getPaymentMethod() != null && !formDto.getPaymentMethod().isBlank()
                        ? formDto.getPaymentMethod().trim() : "Real-Time")
                .settlementAccount(settlementAccount)
                .accountName(formDto.getAccountName().trim())
                .bankName(formDto.getBankName() != null ? formDto.getBankName().trim() : null)
                .bankBranch(formDto.getBankBranch() != null ? formDto.getBankBranch().trim() : null)
                .routingNo(formDto.getRoutingNo() != null ? formDto.getRoutingNo().trim() : null)
                .onUsMdrAccount(formDto.getOnUsMdrAccount() != null ? formDto.getOnUsMdrAccount() : java.math.BigDecimal.valueOf(0.5))
                .onUsMdrCredit(formDto.getOnUsMdrCredit() != null ? formDto.getOnUsMdrCredit() : java.math.BigDecimal.valueOf(0.5))
                .otherMdrAccount(formDto.getOtherMdrAccount() != null ? formDto.getOtherMdrAccount() : java.math.BigDecimal.valueOf(1.0))
                .otherMdrCredit(formDto.getOtherMdrCredit() != null ? formDto.getOtherMdrCredit() : java.math.BigDecimal.valueOf(1.0))
                .dailyLimit(formDto.getDailyLimit() != null ? formDto.getDailyLimit() : java.math.BigDecimal.valueOf(500000))
                .monthlyLimit(formDto.getMonthlyLimit() != null ? formDto.getMonthlyLimit() : java.math.BigDecimal.valueOf(10000000))
                .feesType(formDto.getFeesType() != null ? formDto.getFeesType() : FeesType.PERCENTAGE)
                .status(status)
                .remarks(formDto.getRemarks())
                .build();

        List<TerminalFormDto> terminalList = formDto.getTerminals();
        if (terminalList != null && !terminalList.isEmpty()) {
            validateUniqueTerminalMobileNumbers(terminalList, settlementAccount, null);
            for (TerminalFormDto terminalDto : terminalList) {
                application.getTerminals().add(buildTerminal(terminalDto, application));
            }
        } else {
            String termMcc = formDto.getMerchantCategoryCode() != null && !formDto.getMerchantCategoryCode().isBlank()
                    ? formDto.getMerchantCategoryCode().trim() : "5411";
            if (termMcc.contains(" - ")) {
                termMcc = termMcc.split(" - ")[0].trim();
            }
            String termName = formDto.getOutletName() != null && !formDto.getOutletName().isBlank()
                    ? formDto.getOutletName().trim().toUpperCase() : formDto.getMerchantName().trim().toUpperCase();
            String termLoc = formDto.getOutletAddress() != null && !formDto.getOutletAddress().isBlank()
                    ? formDto.getOutletAddress().trim().toUpperCase() : (formDto.getContactAddress() != null ? formDto.getContactAddress().trim().toUpperCase() : "MAIN OUTLET");
            Terminal defaultTerminal = Terminal.builder()
                    .terminalName(termName)
                    .location(termLoc)
                    .terminalMobileNo(formDto.getContactNo() != null ? formDto.getContactNo().trim() : null)
                    .mcc(termMcc)
                    .status(TerminalStatus.PENDING_APPROVAL)
                    .application(application)
                    .build();
            application.getTerminals().add(defaultTerminal);
        }

        Application saved = applicationRepository.save(application);

        handleFileUpload(saved, formDto, status != ApplicationStatus.DRAFT);
        handleSupportingDocumentsUpload(saved, formDto);

        String action = status == ApplicationStatus.DRAFT ? "CREATE_DRAFT" : "CREATE_APPLICATION";
        auditService.log(currentUser.getUsername(), action, "Application", saved.getApplicationNo(),
                "Created new application for merchant: " + saved.getMerchantName() + " (Branch: "
                        + branch.getBranchName() + ")");

        return applicationMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public ApplicationResponseDto updateApplication(Long id, ApplicationFormDto formDto, User currentUser) {
        if (currentUser.isBranchChecker() && !currentUser.isAdmin() && !currentUser.isCdAdmin()) {
            throw new BusinessException("Branch Checkers are not permitted to edit applications. Only Branch Makers can edit and submit applications.");
        }

        Application application = getApplicationEntity(id, currentUser);

        if (currentUser.isBranchScoped()) {
            if (application.getStatus() != ApplicationStatus.SUBMITTED &&
                    application.getStatus() != ApplicationStatus.REJECTED &&
                    application.getStatus() != ApplicationStatus.DRAFT) {
                throw new BusinessException(
                        "Access Denied: Application cannot be edited once it is approved or processed.");
            }
        }

        boolean wasDraft = application.getStatus() == ApplicationStatus.DRAFT;

        applyFormFields(application, formDto, currentUser);

        if (wasDraft) {
            boolean hasUploadedNow = formDto.getApplicationFormFile() != null && !formDto.getApplicationFormFile().isEmpty();
            if (!hasUploadedNow && applicationFormRepository.findByApplicationId(application.getId()).isEmpty()) {
                throw new BusinessException("Application form document is required.");
            }
            workflowService.submitDraft(application, currentUser);
            if (application.getApplicationNo() != null && (application.getApplicationNo().startsWith("DRAFT_") || application.getApplicationNo().startsWith("DRAFT-"))) {
                String newAppNo = generateApplicationNumber(ApplicationStatus.SUBMITTED);
                renameDraftDocumentIfExists(application, newAppNo);
                application.setApplicationNo(newAppNo);
            }
        }

        Application updated = applicationRepository.save(application);
        String action = wasDraft ? "SUBMIT_DRAFT" : "UPDATE_APPLICATION";
        String detail = wasDraft ? "Draft submitted for approval" : "Updated application details";
        handleSupportingDocumentsUpload(updated, formDto);
        auditService.log(currentUser.getUsername(), action, "Application", updated.getApplicationNo(), detail);

        return applicationMapper.toResponseDto(updated);
    }

    @Override
    @Transactional
    public ApplicationResponseDto updateDraftApplication(Long id, ApplicationFormDto formDto, User currentUser) {
        if (currentUser.isBranchChecker() && !currentUser.isAdmin() && !currentUser.isCdAdmin()) {
            throw new BusinessException("Branch Checkers are not permitted to edit draft applications.");
        }

        Application application = getApplicationEntity(id, currentUser);

        if (application.getStatus() != ApplicationStatus.DRAFT) {
            throw new BusinessException("Only DRAFT applications can be saved as draft.");
        }

        applyFormFields(application, formDto, currentUser);

        Application updated = applicationRepository.save(application);
        handleSupportingDocumentsUpload(updated, formDto);
        auditService.log(currentUser.getUsername(), "UPDATE_DRAFT", "Application", updated.getApplicationNo(),
                "Updated draft application");

        return applicationMapper.toResponseDto(updated);
    }

    @Override
    @Transactional
    public void submitDraftApplication(Long id, User currentUser) {
        if (currentUser.isBranchChecker() && !currentUser.isAdmin() && !currentUser.isCdAdmin()) {
            throw new BusinessException("Branch Checkers are not permitted to submit draft applications.");
        }

        Application application = getApplicationEntity(id, currentUser);
        if (application.getStatus() != ApplicationStatus.DRAFT) {
            throw new BusinessException("Only DRAFT applications can be submitted.");
        }

        validateApplicationForSubmission(application);

        workflowService.submitDraft(application, currentUser);
        if (application.getApplicationNo() != null && (application.getApplicationNo().startsWith("DRAFT_") || application.getApplicationNo().startsWith("DRAFT-"))) {
            String newAppNo = generateApplicationNumber(ApplicationStatus.SUBMITTED);
            renameDraftDocumentIfExists(application, newAppNo);
            application.setApplicationNo(newAppNo);
        }
        applicationRepository.save(application);
        auditService.log(currentUser.getUsername(), "SUBMIT_DRAFT", "Application", application.getApplicationNo(),
                "Draft submitted for approval");
    }

    private void validateApplicationForSubmission(Application application) {
        ApplicationFormDto mappedDto = applicationMapper.toFormDto(application);
        if (mappedDto != null) {
            Set<ConstraintViolation<ApplicationFormDto>> violations = getValidator()
                    .validate(mappedDto, Default.class, SubmitGroup.class);
            if (!violations.isEmpty()) {
                String details = violations.stream()
                        .map(ConstraintViolation::getMessage)
                        .distinct()
                        .collect(Collectors.joining("; "));
                throw new BusinessException(
                        "Cannot submit draft application until required fields are completed: " + details);
            }
        }
        if (applicationFormRepository.findByApplicationId(application.getId()).isEmpty()) {
            throw new BusinessException("Application form PDF document is required before submitting.");
        }
    }

    @Override
    @Transactional
    public ApplicationResponseDto addTerminal(Long id, TerminalFormDto formDto, User currentUser) {
        if (currentUser.isBranchChecker() && !currentUser.isAdmin() && !currentUser.isCdAdmin()) {
            throw new BusinessException("Branch Checkers are not permitted to add terminals. Only Branch Makers can add terminals.");
        }

        Application application = getApplicationEntity(id, currentUser);

        // Draft/Rejected applications still go through the regular edit form
        // (which already supports adding terminals via reconcileTerminals);
        // this dedicated action is for adding a terminal to an application
        // that's already submitted or further along.
        if (application.getStatus() == ApplicationStatus.DRAFT
                || application.getStatus() == ApplicationStatus.REJECTED) {
            throw new BusinessException(
                    "Use the regular edit form to add terminals while the application is still a Draft or Rejected.");
        }

        validateTerminalMobileNotAlreadyUsed(application, formDto.getTerminalMobileNo());

        Terminal terminal = buildTerminal(formDto, application);
        application.getTerminals().add(terminal);
        application.setUpdatedBy(currentUser);
        workflowService.recomputeApplicationStatus(application);

        Application saved = applicationRepository.save(application);
        auditService.log(currentUser.getUsername(), "ADD_TERMINAL", "Application", saved.getApplicationNo(),
                "Added new terminal '" + terminal.getTerminalName() + "' - pending approval");

        return applicationMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public ApplicationResponseDto updateTerminal(Long applicationId, Long terminalId, TerminalFormDto formDto, User currentUser) {
        if (currentUser.isBranchChecker() && !currentUser.isAdmin() && !currentUser.isCdAdmin()) {
            throw new BusinessException("Branch Checkers are not permitted to edit terminals.");
        }

        Application application = getApplicationEntity(applicationId, currentUser);
        Terminal terminal = application.getTerminals().stream()
                .filter(t -> t.getId().equals(terminalId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Terminal not found with ID: " + terminalId));

        if (terminal.getStatus() != TerminalStatus.PENDING_APPROVAL && terminal.getStatus() != TerminalStatus.REJECTED) {
            throw new BusinessException("Only terminals in 'Pending Approval' or 'Rejected' status can be edited/resubmitted.");
        }

        // Validate terminal mobile format and uniqueness under this settlement account
        String newMobile = formDto.getTerminalMobileNo() != null ? formDto.getTerminalMobileNo().trim() : null;
        if (newMobile != null && !newMobile.isBlank()) {
            if (terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccountAndIdNot(
                    newMobile, application.getSettlementAccount(), terminalId)) {
                throw new BusinessException("Mobile number " + newMobile + " is already used under settlement account " + application.getSettlementAccount() + ".");
            }
            boolean duplicateInApp = application.getTerminals().stream()
                    .anyMatch(t -> !t.getId().equals(terminalId) && newMobile.equalsIgnoreCase(t.getTerminalMobileNo()));
            if (duplicateInApp) {
                throw new BusinessException("Mobile number " + newMobile + " is already used by another terminal in this application.");
            }
        }

        terminal.setTerminalName(formDto.getTerminalName() != null && !formDto.getTerminalName().isBlank()
                ? formDto.getTerminalName().trim().toUpperCase() : terminal.getTerminalName());
        terminal.setLocation(formDto.getLocation() != null && !formDto.getLocation().isBlank()
                ? formDto.getLocation().trim().toUpperCase() : terminal.getLocation());
        terminal.setTerminalMobileNo(newMobile);
        if (formDto.getMcc() != null && !formDto.getMcc().isBlank()) {
            terminal.setMcc(formDto.getMcc().trim());
        }

        // Resubmit terminal: set back to PENDING_APPROVAL and clear rejection reason
        terminal.setStatus(TerminalStatus.PENDING_APPROVAL);
        terminal.setRejectionReason(null);

        application.setUpdatedBy(currentUser);
        workflowService.recomputeApplicationStatus(application);
        Application saved = applicationRepository.save(application);
        auditService.log(currentUser.getUsername(), "UPDATE_TERMINAL", "Application", saved.getApplicationNo(),
                "Updated and resubmitted terminal '" + terminal.getTerminalName() + "' for approval");

        return applicationMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public void deleteTerminal(Long applicationId, Long terminalId, User currentUser) {
        if (currentUser.isBranchChecker() && !currentUser.isAdmin() && !currentUser.isCdAdmin()) {
            throw new BusinessException("Branch Checkers are not permitted to delete terminals.");
        }

        Application application = getApplicationEntity(applicationId, currentUser);
        Terminal terminal = application.getTerminals().stream()
                .filter(t -> t.getId().equals(terminalId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Terminal not found with ID: " + terminalId));

        if (terminal.getStatus() != TerminalStatus.PENDING_APPROVAL
                && terminal.getStatus() != TerminalStatus.AUTHORIZED_BY_BRANCH
                && terminal.getStatus() != TerminalStatus.REJECTED) {
            throw new BusinessException("Only pending, unauthorized, or rejected additional terminals can be deleted/canceled.");
        }

        if (application.getTerminals().size() <= 1) {
            throw new BusinessException("Cannot delete the only terminal of an application. An application must have at least one terminal.");
        }

        String termName = terminal.getTerminalName();
        application.getTerminals().remove(terminal);
        application.setUpdatedBy(currentUser);
        workflowService.recomputeApplicationStatus(application);

        Application saved = applicationRepository.save(application);
        auditService.log(currentUser.getUsername(), "DELETE_TERMINAL", "Application", saved.getApplicationNo(),
                "Deleted pending terminal '" + termName + "'");
    }

    @Override
    @Transactional
    public void rejectTerminal(Long applicationId, Long terminalId, String reason, User currentUser) {
        Application application = getApplicationEntity(applicationId, currentUser);
        Terminal terminal = application.getTerminals().stream()
                .filter(t -> t.getId().equals(terminalId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Terminal not found with ID: " + terminalId));

        if (terminal.getStatus() != TerminalStatus.PENDING_APPROVAL && terminal.getStatus() != TerminalStatus.AUTHORIZED_BY_BRANCH) {
            throw new BusinessException("Only pending or branch-authorized terminals can be rejected.");
        }

        if (application.getTerminals().size() <= 1) {
            throw new BusinessException("Cannot reject individual terminal when it is the only terminal in the application. Use Application Reject instead.");
        }

        if (reason == null || reason.trim().isBlank()) {
            throw new BusinessException("A rejection reason is required.");
        }

        String termName = terminal.getTerminalName();
        String termMobile = terminal.getTerminalMobileNo();

        // Mark terminal as REJECTED with rejection reason so it can be edited & resubmitted
        terminal.setStatus(TerminalStatus.REJECTED);
        terminal.setRejectionReason(reason.trim());
        application.setUpdatedBy(currentUser);
        workflowService.recomputeApplicationStatus(application);

        Application saved = applicationRepository.save(application);

        auditService.log(currentUser.getUsername(), "REJECT_TERMINAL", "Application", saved.getApplicationNo(),
                "Rejected terminal '" + termName + "' (" + (termMobile != null ? termMobile : "No mobile") + "). Reason: " + reason.trim());
    }

    private void applyFormFields(Application application, ApplicationFormDto formDto, User currentUser) {
        validateAndNormalizeLookupFields(formDto);
        application.setUpdatedBy(currentUser);
        if (formDto.getAgreementDate() != null) {
            application.setAgreementDate(formDto.getAgreementDate());
        }
        application.setMerchantName(formDto.getMerchantName().trim());
        application.setOwnerName(formDto.getOwnerName().trim());
        if (formDto.getOutletName() != null && !formDto.getOutletName().isBlank()) {
            application.setOutletName(formDto.getOutletName().trim());
        }
        if (formDto.getOutletAddress() != null && !formDto.getOutletAddress().isBlank()) {
            application.setOutletAddress(formDto.getOutletAddress().trim());
            application.setContactAddress(formDto.getOutletAddress().trim());
        }
        if (formDto.getHeadOfficeAddress() != null && !formDto.getHeadOfficeAddress().isBlank()) {
            application.setHeadOfficeAddress(formDto.getHeadOfficeAddress().trim());
            application.setCompanyAddress(formDto.getHeadOfficeAddress().trim());
        }
        if (formDto.getOutletLocation() != null) {
            application.setOutletLocation(formDto.getOutletLocation());
        }
        application.setTradeLicenseNo(formDto.getTradeLicenseNo() != null ? formDto.getTradeLicenseNo().trim() : null);
        application.setTin(formDto.getTin() != null ? formDto.getTin().trim() : null);
        application.setBin(formDto.getBin() != null ? formDto.getBin().trim() : null);
        application.setSmsNotificationMobile(formDto.getSmsNotificationMobile() != null && !formDto.getSmsNotificationMobile().isBlank()
                ? formDto.getSmsNotificationMobile().trim() : formDto.getContactNo().trim());
        application.setHeadOfficePhone(formDto.getHeadOfficePhone() != null ? formDto.getHeadOfficePhone().trim() : null);
        application.setHeadOfficeEmail(formDto.getHeadOfficeEmail() != null ? formDto.getHeadOfficeEmail().trim() : null);
        application.setContactPersonName(formDto.getContactPersonName() != null ? formDto.getContactPersonName().trim() : null);
        application.setContactPersonDesignation(formDto.getContactPersonDesignation() != null ? formDto.getContactPersonDesignation().trim() : null);
        application.setContactPersonPostLocation(formDto.getContactPersonPostLocation() != null ? formDto.getContactPersonPostLocation().trim() : null);
        application.setContactPersonPhone(formDto.getContactPersonPhone() != null ? formDto.getContactPersonPhone().trim() : null);
        application.setContactPersonEmail(formDto.getContactPersonEmail() != null ? formDto.getContactPersonEmail().trim() : null);
        if (formDto.getProprietorAddress() != null && !formDto.getProprietorAddress().isBlank()) {
            application.setProprietorAddress(formDto.getProprietorAddress().trim());
        }
        application.setProprietorNid(formDto.getProprietorNid() != null ? formDto.getProprietorNid().trim() : null);
        application.setProprietorPhone(formDto.getProprietorPhone() != null ? formDto.getProprietorPhone().trim() : null);
        application.setProprietorEmail(formDto.getProprietorEmail() != null ? formDto.getProprietorEmail().trim() : null);
        application.setNatureOfBusiness(formDto.getNatureOfBusiness() != null ? formDto.getNatureOfBusiness().trim() : null);
        application.setMerchantCategoryCode(formDto.getMerchantCategoryCode() != null ? formDto.getMerchantCategoryCode().trim() : null);
        application.setFloorAreaSqFt(formDto.getFloorAreaSqFt() != null ? formDto.getFloorAreaSqFt().trim() : null);
        if (formDto.getSpaceOwnership() != null) {
            application.setSpaceOwnership(formDto.getSpaceOwnership());
        }
        application.setYearsInBusiness(formDto.getYearsInBusiness());
        application.setYearsAtPresentAddress(formDto.getYearsAtPresentAddress());
        application.setMonthlyTurnover(formDto.getMonthlyTurnover());
        if (formDto.getOtherBankPos() != null) {
            application.setOtherBankPos(formDto.getOtherBankPos());
        }
        application.setHasTradeLicenseDoc(formDto.isDocTradeLicense());
        application.setHasNidDoc(formDto.isDocNationalId());
        application.setHasPhotoDoc(formDto.isDocPhoto());
        application.setHasBankProofDoc(formDto.isDocBankProof());
        application.setHasTinCertDoc(formDto.isDocTinCert());
        application.setHasBinDoc(formDto.isDocBin());
        application.setHasPartnershipDeedDoc(formDto.isDocPartnershipDeed());
        application.setHasOtherDoc(formDto.isDocOther());

        if (formDto.getBusinessType() != null) {
            application.setBusinessType(formDto.getBusinessType().trim());
        }
        if (formDto.getMerchantType() != null) {
            application.setMerchantType(formDto.getMerchantType().trim());
        }
        application.setContactNo(formDto.getContactNo().trim());
        application.setEmail(formDto.getEmail() != null ? formDto.getEmail().trim() : null);
        if (formDto.getCompanyAddress() != null && !formDto.getCompanyAddress().isBlank()) {
            application.setCompanyAddress(formDto.getCompanyAddress().trim());
        }
        if (formDto.getContactAddress() != null && !formDto.getContactAddress().isBlank()) {
            application.setContactAddress(formDto.getContactAddress().trim());
        }
        if (formDto.getDistrictId() != null) {
            District dist = districtRepository.findById(formDto.getDistrictId()).orElse(null);
            if (dist != null) {
                application.setDistrictRef(dist);
                application.setDistrict(dist.getDistrictName());
            }
        } else if (formDto.getDistrict() != null) {
            District dist = districtRepository.findByDistrictNameIgnoreCase(formDto.getDistrict().trim()).orElse(null);
            application.setDistrictRef(dist);
            application.setDistrict(formDto.getDistrict().trim());
        }
        application.setPostalCode(formDto.getPostalCode() != null ? formDto.getPostalCode().trim() : null);
        if (formDto.getPaymentMethod() != null) {
            application.setPaymentMethod(formDto.getPaymentMethod().trim());
        }

        String settlementAccount = formDto.getSettlementAccount().trim();
        if (!settlementAccount.equalsIgnoreCase(application.getSettlementAccount()) &&
                applicationRepository.existsBySettlementAccountAndIdNot(settlementAccount, application.getId())) {
            throw new BusinessException(
                    "This settlement account is already registered under another existing application.");
        }
        application.setSettlementAccount(settlementAccount);
        application.setAccountName(formDto.getAccountName().trim());
        application.setBankName(formDto.getBankName() != null ? formDto.getBankName().trim() : null);
        application.setBankBranch(formDto.getBankBranch() != null ? formDto.getBankBranch().trim() : null);
        application.setRoutingNo(formDto.getRoutingNo() != null ? formDto.getRoutingNo().trim() : null);

        reconcileTerminals(application, formDto.getTerminals());

        if (formDto.getOnUsMdrAccount() != null)
            application.setOnUsMdrAccount(formDto.getOnUsMdrAccount());
        if (formDto.getOnUsMdrCredit() != null)
            application.setOnUsMdrCredit(formDto.getOnUsMdrCredit());
        if (formDto.getOtherMdrAccount() != null)
            application.setOtherMdrAccount(formDto.getOtherMdrAccount());
        if (formDto.getOtherMdrCredit() != null)
            application.setOtherMdrCredit(formDto.getOtherMdrCredit());
        if (formDto.getDailyLimit() != null)
            application.setDailyLimit(formDto.getDailyLimit());
        if (formDto.getMonthlyLimit() != null)
            application.setMonthlyLimit(formDto.getMonthlyLimit());
        if (formDto.getFeesType() != null)
            application.setFeesType(formDto.getFeesType());
        application.setRemarks(formDto.getRemarks());

        // Reassign acquiring branch if user is Admin, CD Maker, or has BRANCH_SELECT
        // permission
        if (currentUser != null
                && (currentUser.isAdmin() || currentUser.canSelectAcquiringBranch()
                        || currentUser.hasPermission("BRANCH_SELECT") || currentUser.hasPermission("APP_BRANCH_SELECT"))
                && formDto.getBranchId() != null) {
            Branch newBranch = branchRepository.findById(formDto.getBranchId())
                    .orElseThrow(
                            () -> new ResourceNotFoundException("Branch not found with ID: " + formDto.getBranchId()));
            application.setBranch(newBranch);
        }

        handleFileUpload(application, formDto, false);
    }

    private void validateAndNormalizeLookupFields(ApplicationFormDto formDto) {
        if (formDto == null) {
            return;
        }

        if (formDto.getBusinessType() != null && !formDto.getBusinessType().isBlank()) {
            String cleanBT = formDto.getBusinessType().trim();
            businessTypeRepository.findByDescriptionIgnoreCase(cleanBT)
                    .ifPresent(bt -> formDto.setBusinessType(bt.getDescription()));
        }

        if (formDto.getMerchantType() != null && !formDto.getMerchantType().isBlank()) {
            String cleanMT = formDto.getMerchantType().trim();
            terminalTypeRepository.findByMerchantTypeIgnoreCase(cleanMT)
                    .ifPresent(tt -> formDto.setMerchantType(tt.getMerchantType()));
        }

        if (formDto.getPaymentMethod() != null && !formDto.getPaymentMethod().isBlank()) {
            String cleanPM = formDto.getPaymentMethod().trim();
            paymentModeRepository.findByPaymentModeIgnoreCase(cleanPM)
                    .ifPresent(pm -> formDto.setPaymentMethod(pm.getPaymentMode()));
        }
    }

    private Terminal buildTerminal(TerminalFormDto dto, Application application) {
        return Terminal.builder()
                .application(application)
                .terminalName(resolveTerminalName(dto.getTerminalName(), application))
                .location(resolveTerminalLocation(dto.getLocation(), application))
                .terminalMobileNo(dto.getTerminalMobileNo() != null && !dto.getTerminalMobileNo().isBlank()
                        ? dto.getTerminalMobileNo().trim()
                        : null)
                .mcc(dto.getMcc() != null ? dto.getMcc().trim() : "")
                .build();
    }

    private String resolveTerminalName(String rawName, Application application) {
        String candidate = null;
        if (rawName != null && !rawName.isBlank()) {
            candidate = rawName.trim().toUpperCase();
        } else if (application != null) {
            if (application.getOutletName() != null && !application.getOutletName().isBlank()) {
                candidate = application.getOutletName().trim().toUpperCase();
            } else if (application.getMerchantName() != null && !application.getMerchantName().isBlank()) {
                candidate = application.getMerchantName().trim().toUpperCase();
            }
        }
        if (candidate == null || candidate.isBlank()) {
            candidate = "MAIN TERMINAL";
        }
        return candidate.length() > 150 ? candidate.substring(0, 150) : candidate;
    }

    private String resolveTerminalLocation(String rawLocation, Application application) {
        String candidate = null;
        if (rawLocation != null && !rawLocation.isBlank()) {
            candidate = rawLocation.trim().toUpperCase();
        } else if (application != null) {
            if (application.getOutletAddress() != null && !application.getOutletAddress().isBlank()) {
                candidate = application.getOutletAddress().trim().toUpperCase();
            } else if (application.getContactAddress() != null && !application.getContactAddress().isBlank()) {
                candidate = application.getContactAddress().trim().toUpperCase();
            }
        }
        if (candidate == null || candidate.isBlank()) {
            candidate = "MAIN OUTLET";
        }
        return candidate.length() > 200 ? candidate.substring(0, 200) : candidate;
    }

    private void validateUniqueTerminalMobileNumbers(List<TerminalFormDto> terminalDtos) {
        validateUniqueTerminalMobileNumbers(terminalDtos, null, null);
    }

    private void validateUniqueTerminalMobileNumbers(List<TerminalFormDto> terminalDtos, Long applicationId) {
        validateUniqueTerminalMobileNumbers(terminalDtos, null, applicationId);
    }

    private void validateUniqueTerminalMobileNumbers(List<TerminalFormDto> terminalDtos, String settlementAccount, Long applicationId) {
        if (terminalDtos == null || terminalDtos.isEmpty()) {
            return;
        }

        String targetSettlement = settlementAccount != null && !settlementAccount.isBlank() ? settlementAccount.trim() : null;
        if (targetSettlement == null && applicationId != null) {
            targetSettlement = applicationRepository.findById(applicationId)
                    .map(Application::getSettlementAccount)
                    .orElse(null);
        }

        java.util.Set<String> seen = new java.util.HashSet<>();
        for (TerminalFormDto dto : terminalDtos) {
            String mobile = dto.getTerminalMobileNo();
            if (mobile == null || mobile.isBlank()) {
                continue;
            }
            String normalized = mobile.trim();
            // 1. Check duplicate within the submitted list
            if (!seen.add(normalized)) {
                throw new BusinessException("Terminal Mobile No. '" + normalized
                        + "' is used by more than one terminal on this form. Each terminal under this settlement account must have a different mobile number.");
            }
            // 2. Check duplicate scoped to settlement account across the database
            boolean exists = false;
            if (targetSettlement != null && !targetSettlement.isBlank()) {
                if (dto.getId() != null) {
                    exists = terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccountAndIdNot(normalized, targetSettlement, dto.getId());
                } else {
                    exists = terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccount(normalized, targetSettlement);
                }
            } else if (applicationId != null) {
                if (dto.getId() != null) {
                    exists = terminalRepository.existsByTerminalMobileNoAndApplication_IdAndIdNot(normalized, applicationId, dto.getId());
                } else {
                    exists = terminalRepository.existsByTerminalMobileNoAndApplication_Id(normalized, applicationId);
                }
            }

            if (exists) {
                throw new BusinessException("Terminal Mobile No. '" + normalized
                        + "' is already registered with another terminal under settlement account " + (targetSettlement != null ? targetSettlement : "") + ".");
            }
        }
    }

    private void validateTerminalMobileNotAlreadyUsed(Application application, String mobileNo) {
        if (mobileNo == null || mobileNo.isBlank()) {
            return;
        }
        String normalized = mobileNo.trim();
        String settlementAccount = application != null ? application.getSettlementAccount() : null;
        boolean alreadyUsed = false;
        if (settlementAccount != null && !settlementAccount.isBlank()) {
            alreadyUsed = terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccount(normalized, settlementAccount.trim());
        } else if (application != null && application.getId() != null) {
            alreadyUsed = terminalRepository.existsByTerminalMobileNoAndApplication_Id(normalized, application.getId());
        }

        if (!alreadyUsed && application != null && application.getTerminals() != null) {
            alreadyUsed = application.getTerminals().stream()
                    .map(Terminal::getTerminalMobileNo)
                    .filter(java.util.Objects::nonNull)
                    .anyMatch(m -> m.trim().equalsIgnoreCase(normalized));
        }

        if (alreadyUsed) {
            throw new BusinessException("Terminal Mobile No. '" + normalized
                    + "' is already registered with another terminal under settlement account "
                    + (settlementAccount != null ? settlementAccount : "") + ".");
        }
    }

    // Reconciles the submitted terminal list against the application's existing
    // terminals in place, preserving already-managed Terminal instances (and
    // therefore their QR code links) rather than deleting and recreating everyone.
    private void reconcileTerminals(Application application, List<TerminalFormDto> terminalDtos) {
        if (terminalDtos != null && !terminalDtos.isEmpty()) {
            validateUniqueTerminalMobileNumbers(terminalDtos,
                    application != null ? application.getSettlementAccount() : null,
                    application != null ? application.getId() : null);

            Map<Long, Terminal> existingById = new HashMap<>();
            for (Terminal terminal : application.getTerminals()) {
                if (terminal.getId() != null) {
                    existingById.put(terminal.getId(), terminal);
                }
            }

            List<Terminal> kept = new java.util.ArrayList<>();
            for (TerminalFormDto dto : terminalDtos) {
                Terminal terminal = dto.getId() != null ? existingById.get(dto.getId()) : null;
                if (terminal == null) {
                    terminal = buildTerminal(dto, application);
                } else {
                    String resolvedName = (dto.getTerminalName() != null && !dto.getTerminalName().isBlank())
                            ? dto.getTerminalName().trim().toUpperCase()
                            : (terminal.getTerminalName() != null && !terminal.getTerminalName().isBlank()
                                    ? terminal.getTerminalName().trim().toUpperCase()
                                    : resolveTerminalName(null, application));
                    String resolvedLocation = (dto.getLocation() != null && !dto.getLocation().isBlank())
                            ? dto.getLocation().trim().toUpperCase()
                            : (terminal.getLocation() != null && !terminal.getLocation().isBlank()
                                    ? terminal.getLocation().trim().toUpperCase()
                                    : resolveTerminalLocation(null, application));
                    terminal.setTerminalName(resolvedName.length() > 150 ? resolvedName.substring(0, 150) : resolvedName);
                    terminal.setLocation(resolvedLocation.length() > 200 ? resolvedLocation.substring(0, 200) : resolvedLocation);
                    terminal.setTerminalMobileNo(dto.getTerminalMobileNo() != null && !dto.getTerminalMobileNo().isBlank()
                            ? dto.getTerminalMobileNo().trim()
                            : null);
                    terminal.setMcc(dto.getMcc() != null ? dto.getMcc().trim() : terminal.getMcc());
                }
                kept.add(terminal);
            }

            // Clearing then re-adding the surviving (same-instance) entities lets
            // orphanRemoval delete only the terminals that were actually dropped.
            application.getTerminals().clear();
            application.getTerminals().addAll(kept);
        } else {
            String termMcc = application.getMerchantCategoryCode() != null && !application.getMerchantCategoryCode().isBlank()
                    ? application.getMerchantCategoryCode().trim() : "5411";
            if (termMcc.contains(" - ")) {
                termMcc = termMcc.split(" - ")[0].trim();
            }
            String termName = application.getOutletName() != null && !application.getOutletName().isBlank()
                    ? application.getOutletName().trim().toUpperCase() : application.getMerchantName().trim().toUpperCase();
            String termLoc = application.getOutletAddress() != null && !application.getOutletAddress().isBlank()
                    ? application.getOutletAddress().trim().toUpperCase() : (application.getContactAddress() != null ? application.getContactAddress().trim().toUpperCase() : "MAIN OUTLET");
            String termMobile = application.getContactNo() != null ? application.getContactNo().trim() : null;

            if (application.getTerminals().isEmpty()) {
                Terminal defaultTerminal = Terminal.builder()
                        .terminalName(termName)
                        .location(termLoc)
                        .terminalMobileNo(termMobile)
                        .mcc(termMcc)
                        .status(TerminalStatus.PENDING_APPROVAL)
                        .application(application)
                        .build();
                application.getTerminals().add(defaultTerminal);
            } else {
                Terminal primary = application.getTerminals().get(0);
                primary.setTerminalName(termName);
                primary.setLocation(termLoc);
                if (termMobile != null) {
                    primary.setTerminalMobileNo(termMobile);
                }
                primary.setMcc(termMcc);
            }
        }
    }

    @Override
    @Transactional
    public void deleteApplication(Long id, User currentUser) {
        Application application = getApplicationEntity(id, currentUser);

        if (currentUser.isAdmin()) {
            // Admin can delete regardless of status
        } else if (currentUser.hasPermission("APP_DELETE") || currentUser.isBranchMaker()) {
            // Users with delete permission may clean up DRAFT or REJECTED applications
            if (application.getStatus() != ApplicationStatus.DRAFT
                    && application.getStatus() != ApplicationStatus.REJECTED) {
                throw new BusinessException("Only DRAFT or REJECTED applications can be deleted.");
            }
        } else {
            throw new BusinessException("You do not have permission to delete applications.");
        }

        applicationRepository.delete(application);
        auditService.log(currentUser.getUsername(), "DELETE_APPLICATION", "Application", application.getApplicationNo(),
                "Deleted application");
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationResponseDto getApplicationById(Long id, User currentUser) {
        Application application = getApplicationEntity(id, currentUser);
        ApplicationResponseDto dto = applicationMapper.toResponseDto(application);

        com.uttarabank.bqrmerchantacquisition.domain.application.BqrApplicationStatusHistory authorization =
                statusHistoryRepository.findFirstByApplicationIdAndActionOrderByChangedAtDesc(id, "AUTHORIZE_BRANCH");
        if (authorization != null && authorization.getChangedBy() != null) {
            dto.setAuthorizedByFullName(authorization.getChangedBy().getFullName());
        }

        com.uttarabank.bqrmerchantacquisition.domain.application.BqrApplicationStatusHistory approval =
                statusHistoryRepository.findFirstByApplicationIdAndActionOrderByChangedAtDesc(id, "APPROVE");
        if (approval != null && approval.getChangedBy() != null) {
            dto.setApprovedByFullName(approval.getChangedBy().getFullName());
        }

        List<com.uttarabank.bqrmerchantacquisition.domain.application.BqrApplicationStatusHistory> historyList =
                statusHistoryRepository.findByApplicationIdOrderByChangedAtDesc(id);
        if (historyList == null) {
            historyList = List.of();
        }
        if (application.getStatus() == ApplicationStatus.REJECTED) {
            com.uttarabank.bqrmerchantacquisition.domain.application.BqrApplicationStatusHistory latestReject =
                    statusHistoryRepository.findFirstByApplicationIdAndActionOrderByChangedAtDesc(id, "REJECT");
            if (latestReject == null) {
                latestReject = historyList.stream()
                        .filter(h -> "REJECT".equals(h.getAction()))
                        .findFirst()
                        .orElse(null);
            }
            if (latestReject != null) {
                if (latestReject.getChangedBy() != null) {
                    dto.setRejectedByFullName(latestReject.getChangedBy().getFullName());
                }
                if (ApplicationStatus.AUTHORIZED_BY_BRANCH.name().equals(latestReject.getFromStatus())) {
                    dto.setRejectedByStage("POS Admin");
                } else if (ApplicationStatus.SUBMITTED.name().equals(latestReject.getFromStatus())) {
                    dto.setRejectedByStage("Branch Checker");
                } else {
                    dto.setRejectedByStage("Reviewer");
                }
            }
        }
        List<ApplicationResponseDto.ProcessingStepDto> builtSteps = buildProcessingSteps(application, historyList);
        dto.setProcessingSteps(builtSteps);
        dto.setProcessingStepIndex((int) builtSteps.stream().filter(ApplicationResponseDto.ProcessingStepDto::isCompleted).count());
        dto.setActivityLogs(buildActivityLogs(application, historyList));

        applicationFormRepository.findByApplicationId(application.getId()).ifPresent(doc -> {
            if (doc.getFilePath() != null && !doc.getFilePath().isBlank()) {
                Path file = Paths.get(doc.getFilePath()).toAbsolutePath().normalize();
                if (Files.exists(file) && Files.isReadable(file)) {
                    dto.setApplicationFormFileName(file.getFileName().toString());
                }
            }
        });

        return dto;
    }

    private List<ApplicationResponseDto.ProcessingStepDto> buildProcessingSteps(
            Application application,
            List<com.uttarabank.bqrmerchantacquisition.domain.application.BqrApplicationStatusHistory> historyList) {
        MainApplicationStatus mainStatus = application.getMainStatus();
        ProcessingSubStatus effectiveSub = application.getEffectiveProcessingSubStatus();
        int effectiveIdx = mainStatus == MainApplicationStatus.COMPLETED
                ? ProcessingSubStatus.values().length + 1
                : (effectiveSub != null ? effectiveSub.getStepNumber() : 0);
        boolean machineReceivedConfirmed = application.isMachineReceivedFromItclConfirmed();

        Map<String, com.uttarabank.bqrmerchantacquisition.domain.application.BqrApplicationStatusHistory> historyByAction = new HashMap<>();
        for (var h : historyList) {
            if (h.getAction() != null) {
                historyByAction.putIfAbsent(h.getAction(), h);
            }
        }

        LocalDateTime firstDispatchedAt = null;
        String firstDispatchedBy = null;
        LocalDateTime firstReceivedAt = null;
        String firstReceivedBy = null;
        LocalDateTime firstAckAt = null;
        String firstAckBy = null;
        if (application.getTerminals() != null) {
            for (Terminal t : application.getTerminals()) {
                if (t.getDispatchedAt() != null && (firstDispatchedAt == null || t.getDispatchedAt().isBefore(firstDispatchedAt))) {
                    firstDispatchedAt = t.getDispatchedAt();
                    firstDispatchedBy = t.getDispatchedBy();
                }
                if (t.getBranchReceivedAt() != null && (firstReceivedAt == null || t.getBranchReceivedAt().isBefore(firstReceivedAt))) {
                    firstReceivedAt = t.getBranchReceivedAt();
                    firstReceivedBy = t.getBranchReceivedBy();
                }
                if (t.getAcknowledgmentUploadedAt() != null && (firstAckAt == null || t.getAcknowledgmentUploadedAt().isBefore(firstAckAt))) {
                    firstAckAt = t.getAcknowledgmentUploadedAt();
                    firstAckBy = t.getAcknowledgmentUploadedBy();
                }
            }
        }

        List<ApplicationResponseDto.ProcessingStepDto> steps = new java.util.ArrayList<>();
        for (ProcessingSubStatus step : ProcessingSubStatus.values()) {
            boolean completed = false;
            boolean current = false;
            boolean manualToggleable = (step == ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL);

            if (step == ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL) {
                completed = machineReceivedConfirmed;
                current = !completed
                        && mainStatus == MainApplicationStatus.PROCESSING
                        && effectiveIdx == ProcessingSubStatus.REQUEST_SENT_TO_ITCL.getStepNumber();
            } else if (mainStatus == MainApplicationStatus.COMPLETED) {
                completed = true;
            } else if (mainStatus == MainApplicationStatus.PROCESSING) {
                if (step == ProcessingSubStatus.AWAITING_BRANCH_ACKNOWLEDGEMENT && effectiveIdx >= step.getStepNumber()) {
                    // Step 6 remains current/awaiting until branch uploads signed acknowledgement (Completed)
                    current = true;
                } else if (step.getStepNumber() <= effectiveIdx) {
                    completed = true;
                } else if (step.getStepNumber() == effectiveIdx + 1) {
                    current = true;
                }
            } else if (mainStatus == MainApplicationStatus.APPROVED && step.getStepNumber() == 1) {
                current = true;
            }

            LocalDateTime completedAt = null;
            String completedBy = null;

            if (step == ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL) {
                if (completed) {
                    completedAt = application.getMachineReceivedFromItclAt();
                    completedBy = application.getMachineReceivedFromItclBy();
                    if (completedAt == null) {
                        var stepHistory = historyByAction.get("PROCESSING_STEP_" + step.name());
                        if (stepHistory != null) {
                            completedAt = stepHistory.getChangedAt();
                            completedBy = stepHistory.getChangedBy() != null ? stepHistory.getChangedBy().getFullName() : null;
                        }
                    }
                    if (completedAt == null && effectiveSub == step) {
                        completedAt = application.getProcessingSubStatusAt();
                        completedBy = application.getProcessingSubStatusBy();
                    }
                }
            } else {
                String actionKey = "PROCESSING_STEP_" + step.name();
                var stepHistory = historyByAction.get(actionKey);
                if (stepHistory != null) {
                    completedAt = stepHistory.getChangedAt();
                    completedBy = stepHistory.getChangedBy() != null ? stepHistory.getChangedBy().getFullName() : null;
                }
                if (step == ProcessingSubStatus.REQUEST_SENT_TO_ITCL && completedAt == null) {
                    var batchHist = historyByAction.get("SENT_TO_VENDOR");
                    if (batchHist != null) {
                        completedAt = batchHist.getChangedAt();
                        completedBy = batchHist.getChangedBy() != null ? batchHist.getChangedBy().getFullName() : null;
                    }
                } else if (step == ProcessingSubStatus.MACHINE_DISPATCHED_TO_BRANCH && completedAt == null) {
                    completedAt = firstDispatchedAt;
                    completedBy = firstDispatchedBy;
                } else if (step == ProcessingSubStatus.AWAITING_BRANCH_ACKNOWLEDGEMENT) {
                    if (mainStatus == MainApplicationStatus.COMPLETED && firstAckAt != null) {
                        completedAt = firstAckAt;
                        completedBy = firstAckBy;
                    } else if (completedAt == null && firstReceivedAt != null) {
                        completedAt = firstReceivedAt;
                        completedBy = firstReceivedBy;
                    }
                }
                if (completedAt == null && effectiveSub == step) {
                    completedAt = application.getProcessingSubStatusAt();
                    completedBy = application.getProcessingSubStatusBy();
                }
            }

            steps.add(ApplicationResponseDto.ProcessingStepDto.builder()
                    .step(step)
                    .stepNumber(step.getStepNumber())
                    .displayName(step.getDisplayName())
                    .description(step.getDescription())
                    .iconClass(step.getIconClass())
                    .completed(completed)
                    .current(current)
                    .manualToggleable(manualToggleable)
                    .completedAt(completedAt)
                    .completedBy(completedBy)
                    .build());
        }
        return steps;
    }

    private List<ApplicationResponseDto.ActivityLogItem> buildActivityLogs(
            Application application,
            List<com.uttarabank.bqrmerchantacquisition.domain.application.BqrApplicationStatusHistory> historyList) {
        List<ApplicationResponseDto.ActivityLogItem> logs = new java.util.ArrayList<>();
        for (var h : historyList) {
            logs.add(ApplicationResponseDto.ActivityLogItem.builder()
                    .action(h.getAction())
                    .title(formatHistoryTitle(h.getAction(), h.getFromStatus()))
                    .remarks(h.getRemarks())
                    .fromStatus(h.getFromStatus())
                    .toStatus(h.getToStatus())
                    .changedBy(h.getChangedBy() != null ? h.getChangedBy().getFullName() : "System")
                    .changedAt(h.getChangedAt())
                    .build());
        }
        if (application.getTerminals() != null) {
            for (Terminal t : application.getTerminals()) {
                if (t.getDispatchedAt() != null) {
                    logs.add(ApplicationResponseDto.ActivityLogItem.builder()
                            .action("POS_DISPATCHED")
                            .title("Machine Dispatched to Branch")
                            .remarks("Terminal " + t.getTerminalName() + " dispatched"
                                    + (t.getPosMachine() != null ? " (S/N: " + t.getPosMachine().getSerialNumber() + ")" : ""))
                            .changedBy(t.getDispatchedBy() != null ? t.getDispatchedBy() : "HO Operations")
                            .changedAt(t.getDispatchedAt())
                            .build());
                }
                if (t.getBranchReceivedAt() != null) {
                    logs.add(ApplicationResponseDto.ActivityLogItem.builder()
                            .action("POS_RECEIVED_AT_BRANCH")
                            .title("Machine Received at Branch")
                            .remarks("Branch confirmed receipt for terminal " + t.getTerminalName() + " (awaiting signed acknowledgement)")
                            .changedBy(t.getBranchReceivedBy() != null ? t.getBranchReceivedBy() : "Branch")
                            .changedAt(t.getBranchReceivedAt())
                            .build());
                }
                if (t.getAcknowledgmentUploadedAt() != null) {
                    logs.add(ApplicationResponseDto.ActivityLogItem.builder()
                            .action("ACKNOWLEDGMENT_UPLOADED")
                            .title("Signed Acknowledgement Uploaded")
                            .remarks("Branch uploaded signed acknowledgement slip for terminal " + t.getTerminalName())
                            .changedBy(t.getAcknowledgmentUploadedBy() != null ? t.getAcknowledgmentUploadedBy() : "Branch")
                            .changedAt(t.getAcknowledgmentUploadedAt())
                            .build());
                }
                if (t.getActivatedAt() != null) {
                    logs.add(ApplicationResponseDto.ActivityLogItem.builder()
                            .action("POS_ACTIVATED")
                            .title("POS Terminal Verified & Activated")
                            .remarks("Terminal " + t.getTerminalName() + " verified and activated")
                            .changedBy(t.getActivatedBy() != null ? t.getActivatedBy() : "POS Admin")
                            .changedAt(t.getActivatedAt())
                            .build());
                }
            }
        }
        logs.sort((a, b) -> {
            if (a.getChangedAt() == null && b.getChangedAt() == null) return 0;
            if (a.getChangedAt() == null) return 1;
            if (b.getChangedAt() == null) return -1;
            return b.getChangedAt().compareTo(a.getChangedAt());
        });
        return logs;
    }

    private String formatHistoryTitle(String action, String fromStatus) {
        if (action == null) {
            return "Status Update";
        }
        if ("REJECT".equals(action)) {
            if (ApplicationStatus.AUTHORIZED_BY_BRANCH.name().equals(fromStatus)) {
                return "Rejected by POS Admin (Returned to Maker)";
            }
            if (ApplicationStatus.SUBMITTED.name().equals(fromStatus)) {
                return "Rejected by Branch Checker (Returned to Maker)";
            }
            return "Declined / Returned to Maker";
        }
        if ("PROCESSING_STEP_MACHINE_RECEIVED_FROM_ITCL_UNDONE".equals(action)) {
            return "Processing · Machine Received from ITCL (Undone)";
        }
        if (action.startsWith("PROCESSING_STEP_")) {
            try {
                ProcessingSubStatus sub = ProcessingSubStatus.valueOf(action.substring("PROCESSING_STEP_".length()));
                return "Processing · " + sub.getDisplayName();
            } catch (IllegalArgumentException ignored) {}
        }
        return switch (action) {
            case "CREATE_APPLICATION", "SUBMIT" -> "Submitted by Maker";
            case "CREATE_DRAFT", "SAVE_DRAFT" -> "Saved as Draft";
            case "SUBMIT_DRAFT" -> "Draft Submitted for Authorization";
            case "AUTHORIZE_BRANCH" -> "Authorized by Branch Checker";
            case "APPROVE" -> "Approved by POS Admin";
            case "RESUBMIT" -> "Resubmitted by Maker";
            case "SENT_TO_VENDOR" -> "Request Sent to ITCL (Batch Export)";
            case "QR_CODE_UPLOADED" -> "Terminal Configured";
            case "QR_CODE_DOWNLOADED" -> "Completed & Activated";
            default -> action.replace("_", " ");
        };
    }

    @Override
    public Application getApplicationEntity(Long id, User currentUser) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + id));

        // Strict Multi-Branch Data Isolation / IDOR Protection
        if (currentUser != null && currentUser.isBranchScoped()) {
            if (currentUser.getBranch() == null || application.getBranch() == null ||
                    !application.getBranch().getId().equals(currentUser.getBranch().getId())) {
                throw new BusinessException(
                        "Access Denied: You are not authorized to view or access applications belonging to another branch.");
            }
        }

        // Head Office / Card Division Stage Isolation:
        // Applications still in DRAFT or SUBMITTED are pending branch-level preparation
        // and branch checker authorization.
        // Card Division can only access applications after they are authorized by the
        // branch checker.
        if (currentUser != null && !currentUser.isAdmin() && !currentUser.isBranchScoped()) {
            if (application.getStatus() == ApplicationStatus.DRAFT
                    || application.getStatus() == ApplicationStatus.SUBMITTED) {
                throw new BusinessException(
                        "Access Denied: This application is currently pending branch-level review and authorization. It will be available to Card Division once authorized by the branch checker.");
            }
        }

        return application;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ApplicationResponseDto> getApplications(ApplicationFilterDto filter, Pageable pageable,
            User currentUser) {
        Specification<Application> spec = buildApplicationSpecification(filter, currentUser);
        return applicationRepository.findAll(spec, pageable).map(applicationMapper::toResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponseDto> getApplications(ApplicationFilterDto filter, User currentUser) {
        Specification<Application> spec = buildApplicationSpecification(filter, currentUser);
        return applicationRepository.findAll(spec).stream()
                .map(applicationMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    private Specification<Application> buildApplicationSpecification(ApplicationFilterDto filter, User currentUser) {
        return (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new java.util.ArrayList<>();

            // 1. Multi-branch Data Isolation
            if (currentUser != null && currentUser.isBranchScoped() && currentUser.getBranch() != null) {
                predicates.add(cb.equal(root.get("branch").get("id"), currentUser.getBranch().getId()));
            } else if (filter != null && filter.getBranchId() != null) {
                predicates.add(cb.equal(root.get("branch").get("id"), filter.getBranchId()));
            }

            // 2. Head Office / Card Division Workflow Stage Isolation:
            // Non-branch users can view all formal applications starting from AUTHORIZED_BY_BRANCH onwards (excluding private drafts & branch pending submissions)
            if (currentUser != null && !currentUser.isAdmin() && !currentUser.isBranchScoped()) {
                predicates.add(root.get("status").in(
                        ApplicationStatus.AUTHORIZED_BY_BRANCH,
                        ApplicationStatus.APPROVED,
                        ApplicationStatus.SENT_TO_VENDOR,
                        ApplicationStatus.DISPATCHED,
                        ApplicationStatus.RECEIVED_BY_BRANCH,
                        ApplicationStatus.ACKNOWLEDGMENT_UPLOADED,
                        ApplicationStatus.QR_CODE_UPLOADED,
                        ApplicationStatus.QR_CODE_DOWNLOADED,
                        ApplicationStatus.REJECTED));
            }

            if (filter == null) {
                return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
            }

            MainApplicationStatus mainStatus = filter.resolveMainStatus();
            if (mainStatus != null) {
                switch (mainStatus) {
                    case DRAFT -> predicates.add(cb.equal(root.get("status"), ApplicationStatus.DRAFT));
                    case PENDING_BRANCH_AUTHORIZATION -> predicates.add(cb.equal(root.get("status"), ApplicationStatus.SUBMITTED));
                    case PENDING_ADMIN_AUTHORIZATION -> predicates.add(cb.equal(root.get("status"), ApplicationStatus.AUTHORIZED_BY_BRANCH));
                    case APPROVED -> predicates.add(cb.and(
                            cb.equal(root.get("status"), ApplicationStatus.APPROVED),
                            cb.isNull(root.get("processingSubStatus"))));
                    case DECLINED -> predicates.add(cb.equal(root.get("status"), ApplicationStatus.REJECTED));
                    case PROCESSING -> predicates.add(cb.or(
                            root.get("status").in(
                                    ApplicationStatus.SENT_TO_VENDOR,
                                    ApplicationStatus.DISPATCHED,
                                    ApplicationStatus.RECEIVED_BY_BRANCH,
                                    ApplicationStatus.QR_CODE_UPLOADED),
                            cb.and(
                                    cb.equal(root.get("status"), ApplicationStatus.APPROVED),
                                    cb.isNotNull(root.get("processingSubStatus")))));
                    case COMPLETED -> predicates.add(root.get("status").in(
                            ApplicationStatus.ACKNOWLEDGMENT_UPLOADED,
                            ApplicationStatus.QR_CODE_DOWNLOADED));
                }
            } else if (filter.isLegacyPendingAuthorizationFilter()) {
                predicates.add(root.get("status").in(
                        ApplicationStatus.SUBMITTED, ApplicationStatus.AUTHORIZED_BY_BRANCH));
            } else {
                ApplicationStatus legacyStatus = filter.resolveLegacyStatus();
                if (legacyStatus != null) {
                    predicates.add(cb.equal(root.get("status"), legacyStatus));
                }
            }

            if (filter.getZoneName() != null && !filter.getZoneName().trim().isBlank()) {
                predicates.add(cb.equal(root.get("branch").get("zoneName"), filter.getZoneName().trim()));
            }

            if (filter.getSearch() != null && !filter.getSearch().trim().isBlank()) {
                String search = "%" + filter.getSearch().trim().toLowerCase() + "%";
                jakarta.persistence.criteria.Predicate appNo = cb.like(cb.lower(root.get("applicationNo")), search);
                jakarta.persistence.criteria.Predicate merchantName = cb.like(cb.lower(root.get("merchantName")),
                        search);
                jakarta.persistence.criteria.Predicate ownerName = cb.like(cb.lower(root.get("ownerName")), search);
                jakarta.persistence.criteria.Predicate contactNo = cb.like(cb.lower(root.get("contactNo")), search);
                jakarta.persistence.criteria.Predicate settlement = cb.like(cb.lower(root.get("settlementAccount")),
                        search);
                predicates.add(cb.or(appNo, merchantName, ownerName, contactNo, settlement));
            }

            if (filter.getDate() != null && !filter.getDate().trim().isBlank()) {
                try {
                    LocalDate parsedDate = LocalDate.parse(filter.getDate().trim());
                    predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), parsedDate.atStartOfDay()));
                    predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), parsedDate.atTime(23, 59, 59)));
                } catch (Exception ignored) {
                }
            } else if (filter.getMonth() != null && !filter.getMonth().trim().isBlank()) {
                try {
                    java.time.YearMonth ym = java.time.YearMonth.parse(filter.getMonth().trim());
                    LocalDate startOfMonth = ym.atDay(1);
                    LocalDate endOfMonth = ym.atEndOfMonth();
                    predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startOfMonth.atStartOfDay()));
                    predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endOfMonth.atTime(23, 59, 59)));
                } catch (Exception ignored) {
                }
            } else {
                if (filter.getFromDate() != null && !filter.getFromDate().isBlank()) {
                    try {
                        LocalDate parsedFrom = LocalDate.parse(filter.getFromDate().trim());
                        predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), parsedFrom.atStartOfDay()));
                    } catch (Exception ignored) {
                    }
                }

                if (filter.getToDate() != null && !filter.getToDate().isBlank()) {
                    try {
                        LocalDate parsedTo = LocalDate.parse(filter.getToDate().trim());
                        predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), parsedTo.atTime(23, 59, 59)));
                    } catch (Exception ignored) {
                    }
                }
            }

            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }

    @Override
    @Transactional
    public void authorizeByBranch(Long id, User currentUser) {
        Application application = getApplicationEntity(id, currentUser);

        // Role Restriction: POS Admin / CD Admin cannot perform Branch Authorization
        if (currentUser != null && currentUser.isCdAdmin() && !currentUser.isAdmin()) {
            throw new BusinessException(
                    "Role Restriction: POS Admin / Card Division cannot authorize at the branch stage. Authorization is for Branch Checkers only.");
        }

        // Maker-Checker Separation Rule (Dual Control)
        if (currentUser != null && application.getCreatedBy() != null && application.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new BusinessException(
                    "Maker-Checker Violation: You cannot authorize an application created by yourself.");
        }

        workflowService.authorizeByBranch(application, currentUser);
        applicationRepository.save(application);
        auditService.log(currentUser.getUsername(), "BRANCH_AUTHORIZE_APPLICATION", "Application",
                application.getApplicationNo(), "Branch checker authorized application (pending POS Admin final approval)");
    }

    @Override
    @Transactional
    public void approveApplication(Long id, User currentUser) {
        Application application = getApplicationEntity(id, currentUser);

        // Role Restriction: Branch Checker cannot perform POS Admin final approval
        if (currentUser != null && currentUser.isBranchChecker()
                && !currentUser.hasPermission("APP_APPROVE")
                && !currentUser.isCdAdmin()
                && !currentUser.isAdmin()) {
            throw new BusinessException(
                    "Role Restriction: Branch Checker cannot perform POS Admin final approval. Only POS Admin / Card Division can approve.");
        }

        // Maker-Checker Separation Rule (Dual Control)
        if (currentUser != null && application.getCreatedBy() != null && application.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new BusinessException(
                    "Maker-Checker Violation: You cannot approve an application created by yourself.");
        }

        workflowService.approve(application, currentUser);
        applicationRepository.save(application);
        auditService.log(currentUser.getUsername(), "APPROVE_APPLICATION", "Application",
                application.getApplicationNo(), "Approved all pending terminals");
    }

    @Override
    @Transactional
    public void rejectApplication(Long id, String reason, User currentUser) {
        Application application = getApplicationEntity(id, currentUser);

        // Role & Stage Separation Rule
        if (currentUser != null && !currentUser.isAdmin()) {
            if (application.getStatus() == ApplicationStatus.SUBMITTED && currentUser.isCdAdmin()) {
                throw new BusinessException(
                        "Role Restriction: POS Admin / Card Division cannot reject at the branch authorization stage.");
            }
            if (application.getStatus() == ApplicationStatus.AUTHORIZED_BY_BRANCH
                    && currentUser.isBranchChecker()
                    && !currentUser.hasPermission("APP_APPROVE")
                    && !currentUser.isCdAdmin()) {
                throw new BusinessException(
                        "Role Restriction: Branch Checker cannot reject an application already authorized by branch.");
            }
        }

        // Maker-Checker Separation Rule (Dual Control)
        if (currentUser != null && application.getCreatedBy() != null && application.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new BusinessException(
                    "Maker-Checker Violation: You cannot reject an application created by yourself.");
        }

        workflowService.reject(application, reason, currentUser);
        applicationRepository.save(application);
        auditService.log(currentUser.getUsername(), "REJECT_APPLICATION", "Application", application.getApplicationNo(),
                "Rejected application: " + reason);
    }

    @Override
    @Transactional
    public void resubmitApplication(Long id, ApplicationFormDto formDto, User currentUser) {
        if (currentUser.isBranchChecker() && !currentUser.isAdmin() && !currentUser.isCdAdmin()) {
            throw new BusinessException("Branch Checkers are not permitted to resubmit applications. Only Branch Makers can edit and resubmit returned applications.");
        }

        Application application = getApplicationEntity(id, currentUser);

        if (application.getStatus() != ApplicationStatus.REJECTED) {
            throw new BusinessException("Only REJECTED applications can be edited and resubmitted.");
        }

        applyFormFields(application, formDto, currentUser);
        workflowService.resubmit(application, currentUser);
        Application updated = applicationRepository.save(application);
        handleSupportingDocumentsUpload(updated, formDto);
        auditService.log(currentUser.getUsername(), "RESUBMIT_APPLICATION", "Application",
                updated.getApplicationNo(), "Application edited and resubmitted by maker");
    }

    @Override
    @Transactional
    public void recordProcessingStep(Long id, ProcessingSubStatus step, String remarks, User currentUser) {
        Application application = getApplicationEntity(id, currentUser);
        workflowService.setProcessingSubStatusManual(application, step, remarks, currentUser);
        applicationRepository.save(application);
    }

    @Override
    @Transactional
    public void recordProcessingStepIfEligible(Long id, ProcessingSubStatus step, String remarks, User currentUser) {
        Application application = getApplicationEntity(id, currentUser);
        if (workflowService.advanceProcessingSubStatusIfEligible(application, step, remarks, currentUser)) {
            applicationRepository.save(application);
        }
    }

    @Override
    @Transactional
    public void toggleMachineReceivedFromItcl(Long id, boolean received, String remarks, User currentUser) {
        Application application = getApplicationEntity(id, currentUser);
        workflowService.setMachineReceivedFromItcl(application, received, remarks, currentUser);
        applicationRepository.save(application);
    }

    private static final Map<ApplicationStatus, String> STATUS_STAT_KEYS = Map.ofEntries(
            Map.entry(ApplicationStatus.DRAFT, "draft"),
            Map.entry(ApplicationStatus.SUBMITTED, "submitted"),
            Map.entry(ApplicationStatus.AUTHORIZED_BY_BRANCH, "authorizedByBranch"),
            Map.entry(ApplicationStatus.APPROVED, "approved"),
            Map.entry(ApplicationStatus.REJECTED, "rejected"),
            Map.entry(ApplicationStatus.SENT_TO_VENDOR, "sentToVendor"),
            Map.entry(ApplicationStatus.DISPATCHED, "dispatched"),
            Map.entry(ApplicationStatus.RECEIVED_BY_BRANCH, "receivedByBranch"),
            Map.entry(ApplicationStatus.ACKNOWLEDGMENT_UPLOADED, "acknowledgmentUploaded"),
            Map.entry(ApplicationStatus.QR_CODE_UPLOADED, "qrUploaded"),
            Map.entry(ApplicationStatus.QR_CODE_DOWNLOADED, "qrDownloaded")
    );

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getStatistics(User currentUser) {
        Long branchId = (currentUser != null && currentUser.isBranchScoped() && currentUser.getBranch() != null)
                ? currentUser.getBranch().getId()
                : null;

        List<Object[]> grouped = branchId != null
                ? applicationRepository.countGroupedByMainStatusComponentsAndBranchId(branchId)
                : applicationRepository.countGroupedByMainStatusComponents();

        Map<String, Long> stats = new HashMap<>();
        STATUS_STAT_KEYS.values().forEach(key -> stats.put(key, 0L));
        stats.put("pendingAuthorization", 0L);
        stats.put("pendingBranchAuthorization", 0L);
        stats.put("pendingAdminAuthorization", 0L);
        stats.put("declined", 0L);
        stats.put("processing", 0L);
        stats.put("completed", 0L);
        stats.put("awaitingChecker", 0L);
        stats.put("awaitingPosAdmin", 0L);

        boolean isCentralOperations = branchId == null && currentUser != null
                && !currentUser.isAdmin();

        long approvedPure = 0L;
        long approvedProcessing = 0L;
        for (Object[] row : grouped) {
            ApplicationStatus status = (ApplicationStatus) row[0];
            boolean hasSubStatus = Boolean.TRUE.equals(row[1]);
            long count = ((Number) row[2]).longValue();

            String key = STATUS_STAT_KEYS.get(status);
            if (key != null) {
                stats.put(key, stats.getOrDefault(key, 0L) + count);
            }
            if (status == ApplicationStatus.APPROVED) {
                if (hasSubStatus) {
                    approvedProcessing += count;
                } else {
                    approvedPure += count;
                }
            }
        }

        if (isCentralOperations) {
            stats.put("draft", 0L);
            stats.put("submitted", 0L);
        }

        long draftCount = stats.getOrDefault("draft", 0L);
        long submittedCount = stats.getOrDefault("submitted", 0L);
        long authorizedCount = stats.getOrDefault("authorizedByBranch", 0L);
        long pendingAuthCount = submittedCount + authorizedCount;
        long declinedCount = stats.getOrDefault("rejected", 0L);
        long processingCount = approvedProcessing
                + stats.getOrDefault("sentToVendor", 0L)
                + stats.getOrDefault("dispatched", 0L)
                + stats.getOrDefault("receivedByBranch", 0L)
                + stats.getOrDefault("qrUploaded", 0L);
        long completedCount = stats.getOrDefault("acknowledgmentUploaded", 0L)
                + stats.getOrDefault("qrDownloaded", 0L);

        stats.put("approved", approvedPure);
        stats.put("pendingAuthorization", pendingAuthCount);
        stats.put("pendingBranchAuthorization", submittedCount);
        stats.put("pendingAdminAuthorization", authorizedCount);
        stats.put("awaitingChecker", submittedCount);
        stats.put("awaitingPosAdmin", authorizedCount);
        stats.put("declined", declinedCount);
        stats.put("processing", processingCount);
        stats.put("completed", completedCount);
        stats.put("total", draftCount + pendingAuthCount + approvedPure + declinedCount + processingCount + completedCount);
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponseDto> getRecentApplications(User currentUser, int limit) {
        List<Application> applications;
        if (currentUser != null && currentUser.isBranchScoped() && currentUser.getBranch() != null) {
            applications = applicationRepository
                    .findTop10ByBranchIdOrderByCreatedAtDesc(currentUser.getBranch().getId());
        } else if (currentUser != null && currentUser.isAdmin()) {
            applications = applicationRepository.findTop10ByStatusNotOrderByCreatedAtDesc(ApplicationStatus.DRAFT);
        } else if (currentUser != null && !currentUser.isAdmin()) {
            // Card Division only sees applications that reached authorized/approved/beyond
            applications = applicationRepository.findTop10ByStatusNotInOrderByCreatedAtDesc(
                    List.of(ApplicationStatus.DRAFT, ApplicationStatus.SUBMITTED));
        } else {
            applications = applicationRepository.findTop10ByStatusNotOrderByCreatedAtDesc(ApplicationStatus.DRAFT);
        }
        return applications.stream()
                .limit(limit)
                .map(applicationMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Resource getApplicationDocument(Long id, User currentUser) {
        // Enforce strict multi-branch data isolation check
        Application application = getApplicationEntity(id, currentUser);

        ApplicationFormDocument document = applicationFormRepository.findByApplicationId(application.getId())
                .orElseThrow(() -> new com.uttarabank.bqrmerchantacquisition.exception.ResourceNotFoundException("No document found for this application"));
        try {
            Path file = Paths.get(document.getFilePath()).toAbsolutePath().normalize();
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new com.uttarabank.bqrmerchantacquisition.exception.ResourceNotFoundException("Could not read document file. The file may have been deleted or moved from the server.");
            }
        } catch (MalformedURLException e) {
            throw new com.uttarabank.bqrmerchantacquisition.exception.ResourceNotFoundException("Error reading document file: " + e.getMessage());
        }
    }

    private synchronized String generateApplicationNumber(ApplicationStatus status) {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        String typePrefix = (status == ApplicationStatus.DRAFT) ? "DRAFT-" : "UBPOS-";
        String prefix = typePrefix + datePart + "-";

        int nextSerial = 1;
        Optional<String> latestAppNoOpt = applicationRepository.findLatestApplicationNoByPrefix(prefix);
        if (latestAppNoOpt.isPresent()) {
            String latestAppNo = latestAppNoOpt.get();
            try {
                int lastDash = Math.max(latestAppNo.lastIndexOf("-"), latestAppNo.lastIndexOf("_"));
                if (lastDash != -1) {
                    String serialStr = latestAppNo.substring(lastDash + 1);
                    nextSerial = Integer.parseInt(serialStr) + 1;
                }
            } catch (NumberFormatException ignored) {
                nextSerial = 1;
            }
        }

        String appNo = String.format("%s%d", prefix, nextSerial);
        while (applicationRepository.existsByApplicationNo(appNo)) {
            nextSerial++;
            appNo = String.format("%s%d", prefix, nextSerial);
        }
        return appNo;
    }

    private void renameDraftDocumentIfExists(Application application, String newAppNo) {
        applicationFormRepository.findByApplicationId(application.getId()).ifPresent(document -> {
            try {
                if (document.getFilePath() != null) {
                    Path oldPath = Paths.get(document.getFilePath());
                    if (Files.exists(oldPath)) {
                        String ext = "";
                        String fileName = oldPath.getFileName().toString();
                        if (fileName.contains(".")) {
                            ext = fileName.substring(fileName.lastIndexOf("."));
                        }
                        Path newPath = oldPath.getParent().resolve(newAppNo + ext);
                        Files.move(oldPath, newPath, StandardCopyOption.REPLACE_EXISTING);
                        document.setFilePath(newPath.toString());
                        applicationFormRepository.save(document);
                    }
                }
            } catch (IOException ignored) {
            }
        });
    }

    private void handleFileUpload(Application application, ApplicationFormDto formDto, boolean isRequired) {
        MultipartFile file = formDto.getApplicationFormFile();
        if (file != null && !file.isEmpty()) {
            // Validate file size dynamically from System Configuration
            long maxSizeBytes = systemConfigurationService.getAppFormMaxFileSizeBytes();
            String maxFormatted = systemConfigurationService.getAppFormMaxFileSizeFormatted();
            if (file.getSize() > maxSizeBytes) {
                throw new BusinessException("Application form file size exceeds the maximum limit of " + maxFormatted + ".");
            }

            String originalFileName = file.getOriginalFilename();
            String ext = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                ext = originalFileName.substring(originalFileName.lastIndexOf(".")).toLowerCase();
            }

            // Validate file format (PDF only)
            if (!".pdf".equals(ext)) {
                throw new BusinessException("Only PDF format (.pdf) is allowed for Application Form upload.");
            }

            // Validate PDF Magic Bytes (Ensures the file is genuinely a PDF document,
            // preventing renamed executables/scripts)
            if (!isValidPdfMagicBytes(file)) {
                throw new BusinessException("Invalid file content. The uploaded file is not a valid PDF document.");
            }

            try {
                Path uploadDir = Paths.get("uploads/form").toAbsolutePath().normalize();
                Files.createDirectories(uploadDir);
                String storedFileName = application.getApplicationNo() + ext;
                Path targetPath = uploadDir.resolve(storedFileName);

                byte[] compressedBytes = com.uttarabank.bqrmerchantacquisition.util.PdfCompressionUtil.compress(file.getBytes());
                Files.write(targetPath, compressedBytes,
                        java.nio.file.StandardOpenOption.CREATE,
                        java.nio.file.StandardOpenOption.TRUNCATE_EXISTING,
                        java.nio.file.StandardOpenOption.WRITE);

                ApplicationFormDocument document = applicationFormRepository.findByApplicationId(application.getId())
                        .orElse(ApplicationFormDocument.builder().application(application).build());
                document.setFilePath(targetPath.toString());
                document.setUploadedAt(java.time.LocalDateTime.now());
                applicationFormRepository.save(document);
            } catch (IOException e) {
                throw new BusinessException("Failed to save application form document: " + e.getMessage());
            }
        } else if (isRequired) {
            throw new BusinessException("Application form document is required.");
        }
    }

    /**
     * Checks if the uploaded file contains the standard PDF magic bytes (%PDF)
     * within the first 1024 bytes (ISO 32000-1).
     */
    private boolean isValidPdfMagicBytes(MultipartFile file) {
        try (InputStream is = file.getInputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead = is.read(buffer, 0, buffer.length);
            if (bytesRead < 4) {
                return false;
            }
            // Standard PDF magic bytes: 0x25 ('%'), 0x50 ('P'), 0x44 ('D'), 0x46 ('F')
            // anywhere in first 1024 bytes
            for (int i = 0; i <= bytesRead - 4; i++) {
                if (buffer[i] == 0x25 && buffer[i + 1] == 0x50 && buffer[i + 2] == 0x44 && buffer[i + 3] == 0x46) {
                    return true;
                }
            }
            return false;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public java.io.ByteArrayInputStream exportApplicationsToExcel(ApplicationFilterDto filter, User currentUser) {
        List<ApplicationResponseDto> applications = getApplications(filter, currentUser);

        try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
             java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {

            org.apache.poi.xssf.usermodel.XSSFSheet sheet = workbook.createSheet("Applications");
            sheet.setDisplayGridlines(true);

            org.apache.poi.xssf.usermodel.XSSFFont headerFont = workbook.createFont();
            headerFont.setFontName("Arial");
            headerFont.setFontHeightInPoints((short) 10);
            headerFont.setBold(true);
            headerFont.setColor(new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte) 255, (byte) 255, (byte) 255}, null));

            org.apache.poi.xssf.usermodel.XSSFCellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte) 0, (byte) 106, (byte) 78}, null));
            headerStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
            headerStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headerStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headerStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            headerStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            org.apache.poi.xssf.usermodel.XSSFCellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
            dataStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

            String[] headers = {"Application No", "Merchant Name", "Owner Name", "Settlement Account", "Mobile No", "Branch", "Status", "Created At"};
            org.apache.poi.xssf.usermodel.XSSFRow headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.xssf.usermodel.XSSFCell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (ApplicationResponseDto app : applications) {
                org.apache.poi.xssf.usermodel.XSSFRow row = sheet.createRow(rowIdx++);
                
                org.apache.poi.xssf.usermodel.XSSFCell c0 = row.createCell(0);
                c0.setCellValue(app.getApplicationNo());
                c0.setCellStyle(dataStyle);

                org.apache.poi.xssf.usermodel.XSSFCell c1 = row.createCell(1);
                c1.setCellValue(app.getMerchantName());
                c1.setCellStyle(dataStyle);

                org.apache.poi.xssf.usermodel.XSSFCell c2 = row.createCell(2);
                c2.setCellValue(app.getOwnerName());
                c2.setCellStyle(dataStyle);

                org.apache.poi.xssf.usermodel.XSSFCell c3 = row.createCell(3);
                c3.setCellValue(app.getSettlementAccount());
                c3.setCellStyle(dataStyle);

                org.apache.poi.xssf.usermodel.XSSFCell c4 = row.createCell(4);
                c4.setCellValue(app.getContactNo());
                c4.setCellStyle(dataStyle);

                org.apache.poi.xssf.usermodel.XSSFCell c5 = row.createCell(5);
                c5.setCellValue(app.getBranchName());
                c5.setCellStyle(dataStyle);

                org.apache.poi.xssf.usermodel.XSSFCell c6 = row.createCell(6);
                String exportStatus = app.getMainStatusDisplayName() != null
                        ? app.getMainStatusDisplayName()
                        : (app.getResolvedMainStatus() != null ? app.getResolvedMainStatus().getDisplayName() : "");
                if (app.getSubStatusDisplayName() != null && !app.getSubStatusDisplayName().isBlank()
                        && (app.getResolvedMainStatus() == MainApplicationStatus.PENDING_BRANCH_AUTHORIZATION
                            || app.getResolvedMainStatus() == MainApplicationStatus.PENDING_ADMIN_AUTHORIZATION
                            || app.getResolvedMainStatus() == MainApplicationStatus.PROCESSING)) {
                    exportStatus = exportStatus + " (" + app.getSubStatusDisplayName() + ")";
                }
                c6.setCellValue(exportStatus);
                c6.setCellStyle(dataStyle);

                org.apache.poi.xssf.usermodel.XSSFCell c7 = row.createCell(7);
                c7.setCellValue(app.getCreatedAt() != null ? app.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                c7.setCellStyle(dataStyle);
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return new java.io.ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            throw new BusinessException("Failed to generate applications Excel export: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Resource getApplicationSupportingDocument(Long id, String docType, User currentUser) {
        Application application = getApplicationEntity(id, currentUser);
        ApplicationDocument doc = applicationDocumentRepository
                .findByApplicationIdAndDocumentType(application.getId(), docType.toUpperCase())
                .orElseThrow(() -> new com.uttarabank.bqrmerchantacquisition.exception.ResourceNotFoundException("No document found of type: " + docType));
        try {
            Path file = Paths.get(doc.getFilePath()).toAbsolutePath().normalize();
            Resource resource = new org.springframework.core.io.UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new com.uttarabank.bqrmerchantacquisition.exception.ResourceNotFoundException("Could not read document file.");
            }
        } catch (java.net.MalformedURLException e) {
            throw new com.uttarabank.bqrmerchantacquisition.exception.ResourceNotFoundException("Error reading document file: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public String getSupportingDocumentFileName(Long id, String docType) {
        return applicationDocumentRepository
                .findByApplicationIdAndDocumentType(id, docType.toUpperCase())
                .map(ApplicationDocument::getFileName)
                .orElse("document");
    }

    private void handleSupportingDocumentsUpload(Application application, ApplicationFormDto formDto) {
        Path uploadDir = Paths.get("uploads/documents").toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new BusinessException("Could not initialize supporting documents directory: " + e.getMessage());
        }

        saveSingleSupportingDoc(application, "TRADE_LICENSE", formDto.getTradeLicenseFile(), formDto.isDocTradeLicense(), uploadDir);
        saveSingleSupportingDoc(application, "NATIONAL_ID", formDto.getNidFile(), formDto.isDocNationalId(), uploadDir);
        saveSingleSupportingDoc(application, "PASSPORT_PHOTO", formDto.getPhotoFile(), formDto.isDocPhoto(), uploadDir);
        saveSingleSupportingDoc(application, "BANK_PROOF", formDto.getBankProofFile(), formDto.isDocBankProof(), uploadDir);
        saveSingleSupportingDoc(application, "TIN_CERTIFICATE", formDto.getTinCertFile(), formDto.isDocTinCert(), uploadDir);
        saveSingleSupportingDoc(application, "BIN", formDto.getBinFile(), formDto.isDocBin(), uploadDir);
        saveSingleSupportingDoc(application, "PARTNERSHIP_DEED", formDto.getPartnershipDeedFile(), formDto.isDocPartnershipDeed(), uploadDir);
        saveSingleSupportingDoc(application, "OTHERS", formDto.getOtherDocFile(), formDto.isDocOther(), uploadDir);
    }

    private void saveSingleSupportingDoc(Application application, String docType, org.springframework.web.multipart.MultipartFile file, boolean isChecked, Path uploadDir) {
        if (file != null && !file.isEmpty()) {
            String originalFilename = file.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            }
            if (!List.of(".pdf", ".jpg", ".jpeg", ".png").contains(ext)) {
                throw new BusinessException("Supporting documents must be in PDF, JPG, or PNG format.");
            }
            if (file.getSize() > 10 * 1024 * 1024) { // 10MB
                throw new BusinessException("Document size exceeds maximum allowed limit of 10MB.");
            }
            try {
                String storedFileName = application.getApplicationNo() + "_" + docType.toLowerCase() + ext;
                Path targetPath = uploadDir.resolve(storedFileName);
                Files.write(targetPath, file.getBytes(),
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);

                ApplicationDocument doc = applicationDocumentRepository
                        .findByApplicationIdAndDocumentType(application.getId(), docType)
                        .orElse(ApplicationDocument.builder()
                                .application(application)
                                .documentType(docType)
                                .build());
                doc.setFileName(originalFilename != null ? originalFilename : storedFileName);
                doc.setFilePath(targetPath.toString());
                doc.setFileSize(file.getSize());
                doc.setContentType(file.getContentType());
                doc.setUploadedAt(LocalDateTime.now());
                applicationDocumentRepository.save(doc);
                setApplicationDocFlag(application, docType, true);
            } catch (IOException e) {
                throw new BusinessException("Failed to save supporting document " + docType + ": " + e.getMessage());
            }
        } else if (isChecked) {
            setApplicationDocFlag(application, docType, true);
        }
    }

    private void setApplicationDocFlag(Application application, String docType, boolean val) {
        switch (docType) {
            case "TRADE_LICENSE" -> application.setHasTradeLicenseDoc(val);
            case "NATIONAL_ID" -> application.setHasNidDoc(val);
            case "PASSPORT_PHOTO" -> application.setHasPhotoDoc(val);
            case "BANK_PROOF" -> application.setHasBankProofDoc(val);
            case "TIN_CERTIFICATE" -> application.setHasTinCertDoc(val);
            case "BIN" -> application.setHasBinDoc(val);
            case "PARTNERSHIP_DEED" -> application.setHasPartnershipDeedDoc(val);
            case "OTHERS" -> application.setHasOtherDoc(val);
        }
    }
}