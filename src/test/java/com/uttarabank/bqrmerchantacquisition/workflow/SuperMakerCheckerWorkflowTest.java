package com.uttarabank.bqrmerchantacquisition.workflow;

import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFormDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationResponseDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.TerminalFormDto;
import com.uttarabank.bqrmerchantacquisition.application.mapper.ApplicationMapper;
import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationFormRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.BusinessTypeRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.PaymentModeRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalTypeRepository;
import com.uttarabank.bqrmerchantacquisition.application.service.ApplicationServiceImpl;
import com.uttarabank.bqrmerchantacquisition.application.workflow.ApplicationWorkflowService;
import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.BusinessType;
import com.uttarabank.bqrmerchantacquisition.domain.application.PaymentMode;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalType;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.location.District;
import com.uttarabank.bqrmerchantacquisition.domain.location.DistrictRepository;
import com.uttarabank.bqrmerchantacquisition.domain.role.Permission;
import com.uttarabank.bqrmerchantacquisition.domain.role.Role;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SuperMakerCheckerWorkflowTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private DistrictRepository districtRepository;

    @Mock
    private ApplicationMapper applicationMapper;

    @Mock
    private ApplicationWorkflowService workflowService;

    @Mock
    private AuditService auditService;

    @Mock
    private ApplicationFormRepository applicationFormRepository;

    @Mock
    private TerminalRepository terminalRepository;

    @Mock
    private SystemConfigurationService systemConfigurationService;

    @Mock
    private BusinessTypeRepository businessTypeRepository;

    @Mock
    private TerminalTypeRepository terminalTypeRepository;

    @Mock
    private PaymentModeRepository paymentModeRepository;

    @InjectMocks
    private ApplicationServiceImpl applicationService;

    private Branch branchDhaka;
    private Branch branchChittagong;
    private User superMaker;
    private User superChecker;
    private User cdAdmin;
    private User localBranchMaker;

    @BeforeEach
    void setUp() {
        branchDhaka = Branch.builder().id(1L).branchCode("001").branchName("Dhaka Main Branch").build();
        branchChittagong = Branch.builder().id(2L).branchCode("002").branchName("Agrabad Branch").build();

        Set<Permission> superMakerPerms = new HashSet<>();
        superMakerPerms.add(Permission.builder().code("APP_VIEW").build());
        superMakerPerms.add(Permission.builder().code("APP_CREATE").build());
        superMakerPerms.add(Permission.builder().code("APP_EDIT").build());
        superMakerPerms.add(Permission.builder().code("APP_DELETE").build());
        superMakerPerms.add(Permission.builder().code("BRANCH_VIEW").build());
        superMakerPerms.add(Permission.builder().code("BRANCH_SELECT").build());
        superMakerPerms.add(Permission.builder().code("APP_BRANCH_SELECT").build());

        Role superMakerRole = Role.builder().id(10L).name("SUPER_MAKER").permissions(superMakerPerms).build();
        superMaker = User.builder()
                .id(1L)
                .employeeId("supermaker")
                .fullName("Central Super Maker")
                .role(superMakerRole)
                .branch(branchDhaka)
                .build();

        Set<Permission> superCheckerPerms = new HashSet<>();
        superCheckerPerms.add(Permission.builder().code("APP_VIEW").build());
        superCheckerPerms.add(Permission.builder().code("APP_CHECK").build());
        superCheckerPerms.add(Permission.builder().code("BRANCH_VIEW").build());
        superCheckerPerms.add(Permission.builder().code("BRANCH_SELECT").build());
        superCheckerPerms.add(Permission.builder().code("APP_BRANCH_SELECT").build());

        Role superCheckerRole = Role.builder().id(11L).name("SUPER_CHECKER").permissions(superCheckerPerms).build();
        superChecker = User.builder()
                .id(2L)
                .employeeId("superchecker")
                .fullName("Central Super Checker")
                .role(superCheckerRole)
                .branch(branchDhaka)
                .build();

        Set<Permission> cdAdminPerms = new HashSet<>();
        cdAdminPerms.add(Permission.builder().code("APP_VIEW").build());
        cdAdminPerms.add(Permission.builder().code("APP_APPROVE").build());
        cdAdminPerms.add(Permission.builder().code("ITCL_EXPORT").build());
        cdAdminPerms.add(Permission.builder().code("QR_UPLOAD").build());

        Role cdAdminRole = Role.builder().id(12L).name("CD_ADMIN").permissions(cdAdminPerms).build();
        cdAdmin = User.builder()
                .id(3L)
                .employeeId("cdadmin")
                .fullName("Card Division Admin")
                .role(cdAdminRole)
                .branch(null) // Head office
                .build();

        Set<Permission> branchMakerPerms = new HashSet<>();
        branchMakerPerms.add(Permission.builder().code("APP_VIEW").build());
        branchMakerPerms.add(Permission.builder().code("APP_CREATE").build());
        branchMakerPerms.add(Permission.builder().code("APP_EDIT").build());

        Role branchMakerRole = Role.builder().id(13L).name("BRANCH_MAKER").permissions(branchMakerPerms).build();
        localBranchMaker = User.builder()
                .id(4L)
                .employeeId("bm002")
                .fullName("Agrabad Maker")
                .role(branchMakerRole)
                .branch(branchChittagong)
                .build();
    }

    @Test
    @DisplayName("1. Verify Super Maker and Super Checker role attributes and permissions")
    void testRoleAttributes() {
        assertTrue(superMaker.isSuperMaker());
        assertFalse(superMaker.isSuperChecker());
        assertTrue(superMaker.isBranchMaker());
        assertFalse(superMaker.isBranchChecker());
        assertTrue(superMaker.canSelectAcquiringBranch());
        assertTrue(superMaker.hasAllBranchViewPermission());
        assertFalse(superMaker.isBranchScoped());

        assertTrue(superChecker.isSuperChecker());
        assertFalse(superChecker.isSuperMaker());
        assertTrue(superChecker.isBranchChecker());
        assertFalse(superChecker.isBranchMaker());
        assertTrue(superChecker.canSelectAcquiringBranch());
        assertTrue(superChecker.hasAllBranchViewPermission());
        assertFalse(superChecker.isBranchScoped());

        assertTrue(localBranchMaker.isBranchScoped());
        assertFalse(localBranchMaker.canSelectAcquiringBranch());
    }

    @Test
    @DisplayName("2. Super Maker can create application for any branch (e.g. Agrabad Branch)")
    void testSuperMakerCreateApplicationForAnyBranch() {
        ApplicationFormDto formDto = new ApplicationFormDto();
        formDto.setBranchId(2L); // Selects Agrabad Branch
        formDto.setMerchantName("Chittagong Marine Supplies");
        formDto.setOwnerName("Rahim Uddin");
        formDto.setContactNo("01711223344");
        formDto.setCompanyAddress("Agrabad C/A, Chittagong");
        formDto.setSettlementAccount("1002003004001");
        formDto.setAccountName("Chittagong Marine Supplies");
        formDto.setBusinessType("Retail");
        formDto.setMerchantType("Physical");
        formDto.setPaymentMethod("Own Account");

        TerminalFormDto termDto = new TerminalFormDto();
        termDto.setTerminalName("POS-01");
        termDto.setLocation("Agrabad Counter");
        termDto.setTerminalMobileNo("01711223344");
        termDto.setMcc("5411");
        formDto.setTerminals(List.of(termDto));

        byte[] pdfBytes = "%PDF-1.4 mock pdf content".getBytes();
        org.springframework.mock.web.MockMultipartFile pdfFile = new org.springframework.mock.web.MockMultipartFile(
                "applicationFormFile", "form.pdf", "application/pdf", pdfBytes);
        formDto.setApplicationFormFile(pdfFile);

        when(systemConfigurationService.getAppFormMaxFileSizeBytes()).thenReturn(10 * 1024 * 1024L);
        when(businessTypeRepository.findByDescriptionIgnoreCase(anyString()))
                .thenReturn(Optional.of(new BusinessType(1L, "Retail")));
        when(terminalTypeRepository.findByMerchantTypeIgnoreCase(anyString()))
                .thenReturn(Optional.of(new TerminalType(1L, "Physical")));
        when(paymentModeRepository.findByPaymentModeIgnoreCase(anyString()))
                .thenReturn(Optional.of(PaymentMode.builder().id(1).paymentMode("Own Account").build()));
        when(branchRepository.findById(2L)).thenReturn(Optional.of(branchChittagong));
        when(applicationRepository.existsBySettlementAccount(anyString())).thenReturn(false);
        when(applicationRepository.findLatestApplicationNoByPrefix(anyString())).thenReturn(Optional.empty());
        when(applicationRepository.existsByApplicationNo(anyString())).thenReturn(false);

        Application savedApp = Application.builder()
                .id(100L)
                .applicationNo("BQR_20260907_01")
                .branch(branchChittagong)
                .createdBy(superMaker)
                .merchantName("Chittagong Marine Supplies")
                .status(ApplicationStatus.SUBMITTED)
                .build();
        when(applicationRepository.save(any(Application.class))).thenReturn(savedApp);
        when(applicationMapper.toResponseDto(any(Application.class)))
                .thenReturn(ApplicationResponseDto.builder().id(100L).applicationNo("BQR_20260907_01").build());

        ApplicationResponseDto response = applicationService.createApplication(formDto, superMaker);

        assertNotNull(response);
        assertEquals("BQR_20260907_01", response.getApplicationNo());
        verify(branchRepository).findById(2L);
        verify(applicationRepository).save(any(Application.class));
    }

    @Test
    @DisplayName("3. Super Checker can authorize submitted application from any branch")
    void testSuperCheckerAuthorizeCrossBranch() {
        Application application = Application.builder()
                .id(200L)
                .applicationNo("BQR_20260907_02")
                .branch(branchChittagong)
                .createdBy(superMaker) // Created by superMaker, authorized by superChecker
                .status(ApplicationStatus.SUBMITTED)
                .terminals(new ArrayList<>())
                .build();

        Terminal terminal = Terminal.builder()
                .id(201L)
                .terminalName("POS-01")
                .status(TerminalStatus.PENDING_APPROVAL)
                .application(application)
                .build();
        application.getTerminals().add(terminal);

        when(applicationRepository.findById(200L)).thenReturn(Optional.of(application));

        applicationService.authorizeByBranch(200L, superChecker);

        verify(workflowService).authorizeByBranch(application, superChecker);
        verify(applicationRepository).save(application);
    }

    @Test
    @DisplayName("4. Dual Control Segregation: Super Checker CANNOT self-authorize an application created by themselves")
    void testMakerCheckerDualControlEnforced() {
        Application selfCreatedApplication = Application.builder()
                .id(300L)
                .applicationNo("BQR_20260907_03")
                .branch(branchChittagong)
                .createdBy(superChecker) // Created by superChecker themselves!
                .status(ApplicationStatus.SUBMITTED)
                .terminals(new ArrayList<>())
                .build();

        when(applicationRepository.findById(300L)).thenReturn(Optional.of(selfCreatedApplication));

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            applicationService.authorizeByBranch(300L, superChecker);
        });

        assertTrue(exception.getMessage().contains("Maker-Checker Violation"));
        verify(workflowService, never()).authorizeByBranch(any(), any());
    }

    @Test
    @DisplayName("5. Super Maker and Super Checker can access DRAFT and SUBMITTED applications across all branches")
    void testSuperMakerCheckerCanAccessDraftAndSubmitted() {
        Application submittedApp = Application.builder()
                .id(400L)
                .applicationNo("BQR_20260907_04")
                .branch(branchChittagong)
                .createdBy(localBranchMaker)
                .status(ApplicationStatus.SUBMITTED)
                .build();

        when(applicationRepository.findById(400L)).thenReturn(Optional.of(submittedApp));

        // Super Maker can access
        Application app1 = applicationService.getApplicationEntity(400L, superMaker);
        assertNotNull(app1);

        // Super Checker can access
        Application app2 = applicationService.getApplicationEntity(400L, superChecker);
        assertNotNull(app2);

        // CD Admin cannot access SUBMITTED application (isolated until branch authorized)
        assertThrows(BusinessException.class, () -> {
            applicationService.getApplicationEntity(400L, cdAdmin);
        });
    }

    @Test
    @DisplayName("6. Full Lifecycle: Super Maker -> Super Checker -> CD Admin Final Approval")
    void testFullLifecycleWithSuperRoles() {
        Application application = Application.builder()
                .id(500L)
                .applicationNo("BQR_20260907_05")
                .branch(branchChittagong)
                .createdBy(superMaker)
                .status(ApplicationStatus.AUTHORIZED_BY_BRANCH)
                .terminals(new ArrayList<>())
                .build();

        Terminal terminal = Terminal.builder()
                .id(501L)
                .terminalName("POS-01")
                .status(TerminalStatus.AUTHORIZED_BY_BRANCH)
                .application(application)
                .build();
        application.getTerminals().add(terminal);

        when(applicationRepository.findById(500L)).thenReturn(Optional.of(application));

        // CD Admin can approve application in AUTHORIZED_BY_BRANCH
        applicationService.approveApplication(500L, cdAdmin);

        verify(workflowService).approve(application, cdAdmin);
        verify(applicationRepository).save(application);
    }
}
