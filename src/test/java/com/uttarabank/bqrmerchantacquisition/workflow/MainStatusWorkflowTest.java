package com.uttarabank.bqrmerchantacquisition.workflow;

import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFilterDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationResponseDto;
import com.uttarabank.bqrmerchantacquisition.application.mapper.ApplicationMapper;
import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationDocumentRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationFormRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.BqrApplicationStatusHistoryRepository;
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
import com.uttarabank.bqrmerchantacquisition.domain.application.BqrApplicationStatusHistory;
import com.uttarabank.bqrmerchantacquisition.domain.application.MainApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.ProcessingSubStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.location.DistrictRepository;
import com.uttarabank.bqrmerchantacquisition.domain.role.Role;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MainStatusWorkflowTest {

    @Mock private ApplicationRepository applicationRepository;
    @Mock private BranchRepository branchRepository;
    @Mock private DistrictRepository districtRepository;
    @Mock private AuditService auditService;
    @Mock private ApplicationFormRepository applicationFormRepository;
    @Mock private ApplicationDocumentRepository applicationDocumentRepository;
    @Mock private TerminalRepository terminalRepository;
    @Mock private SystemConfigurationService systemConfigurationService;
    @Mock private BusinessTypeRepository businessTypeRepository;
    @Mock private TerminalTypeRepository terminalTypeRepository;
    @Mock private PaymentModeRepository paymentModeRepository;
    @Mock private BqrApplicationStatusHistoryRepository statusHistoryRepository;

    private ApplicationWorkflowService workflowService;
    private ApplicationMapper applicationMapper;
    private ApplicationServiceImpl applicationService;

    private Branch branch;
    private User maker;
    private User checker;
    private User posAdmin;
    private Application application;
    private Terminal terminal;

    @BeforeEach
    void setUp() {
        workflowService = new ApplicationWorkflowService(statusHistoryRepository, auditService);
        applicationMapper = new ApplicationMapper();
        applicationService = new ApplicationServiceImpl(
                applicationRepository,
                branchRepository,
                districtRepository,
                applicationMapper,
                workflowService,
                auditService,
                applicationFormRepository,
                applicationDocumentRepository,
                terminalRepository,
                systemConfigurationService,
                businessTypeRepository,
                terminalTypeRepository,
                paymentModeRepository,
                statusHistoryRepository
        );

        branch = Branch.builder().id(10L).branchCode("0042").branchName("Motijheel Branch").build();

        Role makerRole = Role.builder().id(1L).name("ROLE_BRANCH_MAKER").build();
        Role checkerRole = Role.builder().id(2L).name("ROLE_BRANCH_CHECKER").build();
        Role posAdminRole = Role.builder().id(3L).name("ROLE_CD_ADMIN").build();

        maker = User.builder().id(101L).employeeId("maker01").fullName("Branch Maker").role(makerRole).branch(branch).build();
        checker = User.builder().id(102L).employeeId("checker01").fullName("Branch Checker").role(checkerRole).branch(branch).build();
        posAdmin = User.builder().id(103L).employeeId("posadmin01").fullName("POS Admin HO").role(posAdminRole).build();

        terminal = Terminal.builder()
                .id(1L)
                .terminalName("POS-COUNTER-01")
                .location("DHAKA")
                .status(TerminalStatus.PENDING_APPROVAL)
                .build();

        List<Terminal> terminals = new ArrayList<>();
        terminals.add(terminal);

        application = Application.builder()
                .id(700L)
                .applicationNo("UBPOS-261203-1")
                .merchantName("APEX FOOTWEAR LTD")
                .ownerName("SYED NASIM MANZUR")
                .settlementAccount("1234567890123")
                .contactNo("01711000001")
                .branch(branch)
                .status(ApplicationStatus.DRAFT)
                .createdBy(maker)
                .terminals(terminals)
                .build();
        terminal.setApplication(application);
    }

    @Test
    @DisplayName("1. MainApplicationStatus.resolve & resolveSubStatusLabel map all 11 legacy statuses into 7 main statuses")
    void testResolveAllLegacyStatuses() {
        assertEquals(MainApplicationStatus.DRAFT, MainApplicationStatus.resolve(null, null));
        assertEquals(MainApplicationStatus.DRAFT, MainApplicationStatus.resolve(ApplicationStatus.DRAFT, null));
        assertEquals("Saved as Draft", MainApplicationStatus.resolveSubStatusLabel(ApplicationStatus.DRAFT, null));

        assertEquals(MainApplicationStatus.PENDING_BRANCH_AUTHORIZATION, MainApplicationStatus.resolve(ApplicationStatus.SUBMITTED, null));
        assertEquals("Awaiting Branch Checker", MainApplicationStatus.resolveSubStatusLabel(ApplicationStatus.SUBMITTED, null));

        assertEquals(MainApplicationStatus.PENDING_ADMIN_AUTHORIZATION, MainApplicationStatus.resolve(ApplicationStatus.AUTHORIZED_BY_BRANCH, null));
        assertEquals("Authorized by Branch · Awaiting POS Admin",
                MainApplicationStatus.resolveSubStatusLabel(ApplicationStatus.AUTHORIZED_BY_BRANCH, null));

        assertEquals(MainApplicationStatus.APPROVED, MainApplicationStatus.resolve(ApplicationStatus.APPROVED, null));
        assertEquals("Eligible for Processing", MainApplicationStatus.resolveSubStatusLabel(ApplicationStatus.APPROVED, null));

        assertEquals(MainApplicationStatus.PROCESSING,
                MainApplicationStatus.resolve(ApplicationStatus.APPROVED, ProcessingSubStatus.ITCL_FORM_GENERATED));
        assertEquals("Step 1/6 · ITCL Form Generated",
                MainApplicationStatus.resolveSubStatusLabel(ApplicationStatus.APPROVED, ProcessingSubStatus.ITCL_FORM_GENERATED));

        assertEquals(MainApplicationStatus.DECLINED, MainApplicationStatus.resolve(ApplicationStatus.REJECTED, null));
        assertEquals("Returned to Maker · Edit & Resubmit", MainApplicationStatus.resolveSubStatusLabel(ApplicationStatus.REJECTED, null));

        assertEquals(MainApplicationStatus.PROCESSING, MainApplicationStatus.resolve(ApplicationStatus.SENT_TO_VENDOR, null));
        assertEquals("Step 2/6 · Request Sent to ITCL", MainApplicationStatus.resolveSubStatusLabel(ApplicationStatus.SENT_TO_VENDOR, null));

        assertEquals(MainApplicationStatus.PROCESSING, MainApplicationStatus.resolve(ApplicationStatus.DISPATCHED, null));
        assertEquals("Step 5/6 · Machine Dispatched to Branch", MainApplicationStatus.resolveSubStatusLabel(ApplicationStatus.DISPATCHED, null));

        assertEquals(MainApplicationStatus.PROCESSING, MainApplicationStatus.resolve(ApplicationStatus.RECEIVED_BY_BRANCH, null));
        assertEquals("Step 6/6 · Awaiting Acknowledgement from Branch",
                MainApplicationStatus.resolveSubStatusLabel(ApplicationStatus.RECEIVED_BY_BRANCH, null));

        assertEquals(MainApplicationStatus.PROCESSING, MainApplicationStatus.resolve(ApplicationStatus.QR_CODE_UPLOADED, null));
        assertEquals("Step 6/6 · Awaiting Acknowledgement from Branch",
                MainApplicationStatus.resolveSubStatusLabel(ApplicationStatus.QR_CODE_UPLOADED, null));

        assertEquals(MainApplicationStatus.COMPLETED, MainApplicationStatus.resolve(ApplicationStatus.ACKNOWLEDGMENT_UPLOADED, null));
        assertEquals("Signed Acknowledgement Uploaded · Pending Activation",
                MainApplicationStatus.resolveSubStatusLabel(ApplicationStatus.ACKNOWLEDGMENT_UPLOADED, null));

        assertEquals(MainApplicationStatus.COMPLETED, MainApplicationStatus.resolve(ApplicationStatus.QR_CODE_DOWNLOADED, null));
        assertEquals("Signed Acknowledgement Verified · Active",
                MainApplicationStatus.resolveSubStatusLabel(ApplicationStatus.QR_CODE_DOWNLOADED, null));
    }

    @Test
    @DisplayName("2. ProcessingSubStatus monotonic max() and resolveEffective() never regress")
    void testProcessingSubStatusMonotonicProgression() {
        assertNull(ProcessingSubStatus.max(null, null));
        assertEquals(ProcessingSubStatus.ITCL_FORM_GENERATED, ProcessingSubStatus.max(ProcessingSubStatus.ITCL_FORM_GENERATED, null));
        assertEquals(ProcessingSubStatus.ITCL_FORM_GENERATED, ProcessingSubStatus.max(null, ProcessingSubStatus.ITCL_FORM_GENERATED));
        assertEquals(ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL,
                ProcessingSubStatus.max(ProcessingSubStatus.ITCL_FORM_GENERATED, ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL));
        assertEquals(ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL,
                ProcessingSubStatus.max(ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL, ProcessingSubStatus.REQUEST_SENT_TO_ITCL));

        // Legacy DISPATCHED implies step 5 even if recorded sub-status is null or step 3
        assertEquals(ProcessingSubStatus.MACHINE_DISPATCHED_TO_BRANCH,
                ProcessingSubStatus.resolveEffective(ApplicationStatus.DISPATCHED, ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL));

        // Step 4 recorded on SENT_TO_VENDOR (implied step 2) preserves step 4
        assertEquals(ProcessingSubStatus.FORWARDING_LETTER_GENERATED,
                ProcessingSubStatus.resolveEffective(ApplicationStatus.SENT_TO_VENDOR, ProcessingSubStatus.FORWARDING_LETTER_GENERATED));
    }

    @Test
    @DisplayName("3. Full 7-status + 6 processing sub-status lifecycle end-to-end")
    void testEndToEndSixStatusAndSubStatusLifecycle() {
        assertEquals(MainApplicationStatus.DRAFT, application.getMainStatus());

        // Step 1: Maker submits draft -> PENDING_BRANCH_AUTHORIZATION (Awaiting Branch Checker)
        workflowService.submitDraft(application, maker);
        assertEquals(ApplicationStatus.SUBMITTED, application.getStatus());
        assertEquals(MainApplicationStatus.PENDING_BRANCH_AUTHORIZATION, application.getMainStatus());

        // Step 2: Branch Checker authorizes -> PENDING_ADMIN_AUTHORIZATION (Awaiting POS Admin)
        workflowService.authorizeByBranch(application, checker);
        assertEquals(ApplicationStatus.AUTHORIZED_BY_BRANCH, application.getStatus());
        assertEquals(MainApplicationStatus.PENDING_ADMIN_AUTHORIZATION, application.getMainStatus());

        // Step 3: POS Admin approves -> APPROVED (no sub-status yet)
        workflowService.approve(application, posAdmin);
        assertEquals(ApplicationStatus.APPROVED, application.getStatus());
        assertNull(application.getProcessingSubStatus());
        assertEquals(MainApplicationStatus.APPROVED, application.getMainStatus());

        // Processing Sub-status 1: ITCL Form Generated -> main status becomes PROCESSING
        assertTrue(workflowService.advanceProcessingSubStatusIfEligible(
                application, ProcessingSubStatus.ITCL_FORM_GENERATED, "ITCL PDF generated", posAdmin));
        assertEquals(ProcessingSubStatus.ITCL_FORM_GENERATED, application.getEffectiveProcessingSubStatus());
        assertEquals(MainApplicationStatus.PROCESSING, application.getMainStatus());

        // Processing Sub-status 2: Request Sent to ITCL via markSentToVendor
        workflowService.markSentToVendor(application, List.of(terminal), posAdmin);
        assertEquals(ApplicationStatus.SENT_TO_VENDOR, application.getStatus());
        assertEquals(ProcessingSubStatus.REQUEST_SENT_TO_ITCL, application.getEffectiveProcessingSubStatus());
        assertEquals(MainApplicationStatus.PROCESSING, application.getMainStatus());

        // Attempting to auto-advance backwards to step 1 must return false and not regress
        assertFalse(workflowService.advanceProcessingSubStatusIfEligible(
                application, ProcessingSubStatus.ITCL_FORM_GENERATED, "Should not regress", posAdmin));
        assertEquals(ProcessingSubStatus.REQUEST_SENT_TO_ITCL, application.getEffectiveProcessingSubStatus());

        // Processing Sub-status 3: Machine Received from ITCL (manual step)
        workflowService.setProcessingSubStatusManual(
                application, ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL, "Received 1 unit at HO", posAdmin);
        assertEquals(ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL, application.getEffectiveProcessingSubStatus());
        assertEquals(MainApplicationStatus.PROCESSING, application.getMainStatus());

        // Processing Sub-status 4: Forwarding Letter Generated
        assertTrue(workflowService.advanceProcessingSubStatusIfEligible(
                application, ProcessingSubStatus.FORWARDING_LETTER_GENERATED, "Forwarding slip printed", posAdmin));
        assertEquals(ProcessingSubStatus.FORWARDING_LETTER_GENERATED, application.getEffectiveProcessingSubStatus());

        // Processing Sub-status 5: Machine Dispatched to Branch
        terminal.setStatus(TerminalStatus.DISPATCHED);
        workflowService.recomputeApplicationStatus(application);
        assertTrue(workflowService.advanceProcessingSubStatusIfEligible(
                application, ProcessingSubStatus.MACHINE_DISPATCHED_TO_BRANCH, "Dispatched via courier", posAdmin));
        assertEquals(ProcessingSubStatus.MACHINE_DISPATCHED_TO_BRANCH, application.getEffectiveProcessingSubStatus());
        assertEquals(MainApplicationStatus.PROCESSING, application.getMainStatus());

        // Processing Sub-status 6: Awaiting Branch Acknowledgement
        terminal.setStatus(TerminalStatus.RECEIVED_BY_BRANCH);
        workflowService.recomputeApplicationStatus(application);
        assertTrue(workflowService.advanceProcessingSubStatusIfEligible(
                application, ProcessingSubStatus.AWAITING_BRANCH_ACKNOWLEDGEMENT, "Received at branch", maker));
        assertEquals(ProcessingSubStatus.AWAITING_BRANCH_ACKNOWLEDGEMENT, application.getEffectiveProcessingSubStatus());
        assertEquals(MainApplicationStatus.PROCESSING, application.getMainStatus());

        // Final Step: Signed Acknowledgement Uploaded -> COMPLETED
        terminal.setStatus(TerminalStatus.ACKNOWLEDGMENT_UPLOADED);
        workflowService.recomputeApplicationStatus(application);
        assertEquals(ApplicationStatus.ACKNOWLEDGMENT_UPLOADED, application.getStatus());
        assertEquals(MainApplicationStatus.COMPLETED, application.getMainStatus());
    }

    @Test
    @DisplayName("4. Processing step cannot be set before approval and rejectionReason/sub-status clear on Declined -> Resubmit")
    void testProcessingGuardAndDeclineResubmitReset() {
        application.setStatus(ApplicationStatus.SUBMITTED);
        assertFalse(workflowService.advanceProcessingSubStatusIfEligible(
                application, ProcessingSubStatus.ITCL_FORM_GENERATED, "Too early", posAdmin));
        assertThrows(BusinessException.class, () ->
                workflowService.setProcessingSubStatusManual(
                        application, ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL, "Too early", posAdmin));

        // Authorize -> Reject (Declined) -> Resubmit
        workflowService.authorizeByBranch(application, checker);
        workflowService.reject(application, "Missing trade license copy", posAdmin);
        assertEquals(ApplicationStatus.REJECTED, application.getStatus());
        assertEquals("Missing trade license copy", application.getRejectionReason());
        assertEquals(MainApplicationStatus.DECLINED, application.getMainStatus());

        // Simulate stale sub-status before resubmit and ensure resubmit clears it and rejectionReason
        application.setProcessingSubStatus(ProcessingSubStatus.ITCL_FORM_GENERATED);
        application.setProcessingSubStatusAt(LocalDateTime.now());
        application.setProcessingSubStatusBy("Admin");

        workflowService.resubmit(application, maker);
        assertEquals(ApplicationStatus.SUBMITTED, application.getStatus());
        assertEquals(MainApplicationStatus.PENDING_BRANCH_AUTHORIZATION, application.getMainStatus());
        assertNull(application.getRejectionReason());
        assertNull(application.getProcessingSubStatus());
        assertNull(application.getProcessingSubStatusAt());
        assertNull(application.getProcessingSubStatusBy());
    }

    @Test
    @DisplayName("5. ApplicationFilterDto resolves split auth statuses, legacy PENDING_AUTHORIZATION, and legacy statuses")
    void testApplicationFilterResolution() {
        ApplicationFilterDto branchAuthFilter = ApplicationFilterDto.builder().status("pending_branch_authorization").build();
        assertEquals(MainApplicationStatus.PENDING_BRANCH_AUTHORIZATION, branchAuthFilter.resolveMainStatus());
        assertNull(branchAuthFilter.resolveLegacyStatus());

        ApplicationFilterDto adminAuthFilter = ApplicationFilterDto.builder().status("pending_admin_authorization").build();
        assertEquals(MainApplicationStatus.PENDING_ADMIN_AUTHORIZATION, adminAuthFilter.resolveMainStatus());
        assertNull(adminAuthFilter.resolveLegacyStatus());

        ApplicationFilterDto legacyCombinedFilter = ApplicationFilterDto.builder().status("pending_authorization").build();
        assertTrue(legacyCombinedFilter.isLegacyPendingAuthorizationFilter());
        assertNull(legacyCombinedFilter.resolveMainStatus());
        assertNull(legacyCombinedFilter.resolveLegacyStatus());

        ApplicationFilterDto sharedNameFilter = ApplicationFilterDto.builder().status("APPROVED").build();
        assertEquals(MainApplicationStatus.APPROVED, sharedNameFilter.resolveMainStatus());
        assertEquals(ApplicationStatus.APPROVED, sharedNameFilter.resolveLegacyStatus());

        ApplicationFilterDto legacyFilter = ApplicationFilterDto.builder().status("SENT_TO_VENDOR").build();
        assertNull(legacyFilter.resolveMainStatus());
        assertEquals(ApplicationStatus.SENT_TO_VENDOR, legacyFilter.resolveLegacyStatus());

        ApplicationFilterDto emptyFilter = ApplicationFilterDto.builder().status("  ").build();
        assertNull(emptyFilter.resolveMainStatus());
        assertNull(emptyFilter.resolveLegacyStatus());
    }

    @Test
    @DisplayName("6. ApplicationServiceImpl.getStatistics computes split branch & admin auth buckets accurately")
    void testGetStatisticsSixBuckets() {
        List<Object[]> sampleRows = List.of(
                new Object[]{ApplicationStatus.DRAFT, false, 2L},
                new Object[]{ApplicationStatus.SUBMITTED, false, 3L},
                new Object[]{ApplicationStatus.AUTHORIZED_BY_BRANCH, false, 4L},
                new Object[]{ApplicationStatus.APPROVED, false, 5L},      // Pure Approved
                new Object[]{ApplicationStatus.APPROVED, true, 1L},       // Processing (ITCL Form Generated)
                new Object[]{ApplicationStatus.SENT_TO_VENDOR, true, 2L},
                new Object[]{ApplicationStatus.DISPATCHED, true, 1L},
                new Object[]{ApplicationStatus.RECEIVED_BY_BRANCH, true, 1L},
                new Object[]{ApplicationStatus.QR_CODE_UPLOADED, true, 1L},
                new Object[]{ApplicationStatus.ACKNOWLEDGMENT_UPLOADED, true, 2L},
                new Object[]{ApplicationStatus.QR_CODE_DOWNLOADED, true, 3L},
                new Object[]{ApplicationStatus.REJECTED, false, 2L}
        );

        when(applicationRepository.countGroupedByMainStatusComponentsAndBranchId(branch.getId())).thenReturn(sampleRows);
        Map<String, Long> branchStats = applicationService.getStatistics(maker);
        assertEquals(2L, branchStats.get("draft"));
        assertEquals(7L, branchStats.get("pendingAuthorization"));
        assertEquals(3L, branchStats.get("pendingBranchAuthorization"));
        assertEquals(4L, branchStats.get("pendingAdminAuthorization"));
        assertEquals(3L, branchStats.get("awaitingChecker"));
        assertEquals(4L, branchStats.get("awaitingPosAdmin"));
        assertEquals(5L, branchStats.get("approved"));
        assertEquals(6L, branchStats.get("processing")); // 1 + 2 + 1 + 1 + 1
        assertEquals(5L, branchStats.get("completed"));  // 2 + 3
        assertEquals(2L, branchStats.get("declined"));
        assertEquals(27L, branchStats.get("total"));

        // HO/Central Operations (non-admin, non-branch) excludes draft and submitted
        when(applicationRepository.countGroupedByMainStatusComponents()).thenReturn(sampleRows);
        Map<String, Long> hoStats = applicationService.getStatistics(posAdmin);
        assertEquals(0L, hoStats.get("draft"));
        assertEquals(4L, hoStats.get("pendingAuthorization")); // only AUTHORIZED_BY_BRANCH
        assertEquals(0L, hoStats.get("pendingBranchAuthorization"));
        assertEquals(4L, hoStats.get("pendingAdminAuthorization"));
        assertEquals(0L, hoStats.get("awaitingChecker"));
        assertEquals(4L, hoStats.get("awaitingPosAdmin"));
        assertEquals(5L, hoStats.get("approved"));
        assertEquals(6L, hoStats.get("processing"));
        assertEquals(5L, hoStats.get("completed"));
        assertEquals(2L, hoStats.get("declined"));
        assertEquals(22L, hoStats.get("total"));
    }

    @Test
    @DisplayName("7. ApplicationServiceImpl.getApplicationById builds 6 processing steps & activity logs")
    void testGetApplicationByIdBuildsStepsAndActivityLogs() {
        application.setStatus(ApplicationStatus.SENT_TO_VENDOR);
        application.setProcessingSubStatus(ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL);
        application.setProcessingSubStatusAt(LocalDateTime.now());
        application.setProcessingSubStatusBy("POS Admin HO");

        BqrApplicationStatusHistory h1 = BqrApplicationStatusHistory.builder()
                .application(application)
                .fromStatus("AUTHORIZED_BY_BRANCH")
                .toStatus("APPROVED")
                .action("APPROVE")
                .remarks("Approved 1 terminal(s)")
                .changedBy(posAdmin)
                .changedAt(LocalDateTime.now().minusHours(2))
                .build();
        BqrApplicationStatusHistory h2 = BqrApplicationStatusHistory.builder()
                .application(application)
                .fromStatus("SENT_TO_VENDOR")
                .toStatus("SENT_TO_VENDOR")
                .action("PROCESSING_STEP_MACHINE_RECEIVED_FROM_ITCL")
                .remarks("Received machine from ITCL")
                .changedBy(posAdmin)
                .changedAt(LocalDateTime.now().minusMinutes(30))
                .build();

        when(applicationRepository.findById(application.getId())).thenReturn(Optional.of(application));
        when(statusHistoryRepository.findFirstByApplicationIdAndActionOrderByChangedAtDesc(application.getId(), "AUTHORIZE_BRANCH"))
                .thenReturn(null);
        when(statusHistoryRepository.findFirstByApplicationIdAndActionOrderByChangedAtDesc(application.getId(), "APPROVE"))
                .thenReturn(h1);
        when(statusHistoryRepository.findByApplicationIdOrderByChangedAtDesc(application.getId()))
                .thenReturn(List.of(h2, h1));
        when(applicationFormRepository.findByApplicationId(application.getId())).thenReturn(Optional.empty());

        ApplicationResponseDto dto = applicationService.getApplicationById(application.getId(), posAdmin);

        assertEquals(MainApplicationStatus.PROCESSING, dto.getResolvedMainStatus());
        assertEquals(ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL, dto.getResolvedProcessingSubStatus());
        assertEquals(ProcessingSubStatus.FORWARDING_LETTER_GENERATED, dto.getNextProcessingStep());
        assertNotNull(dto.getProcessingSteps());
        assertEquals(6, dto.getProcessingSteps().size());
        // Steps 1..3 completed, Step 4 current, Steps 5..6 pending
        assertTrue(dto.getProcessingSteps().get(0).isCompleted());
        assertTrue(dto.getProcessingSteps().get(1).isCompleted());
        assertTrue(dto.getProcessingSteps().get(2).isCompleted());
        assertTrue(dto.getProcessingSteps().get(3).isCurrent());
        assertFalse(dto.getProcessingSteps().get(4).isCompleted());
        assertFalse(dto.getProcessingSteps().get(5).isCompleted());

        assertNotNull(dto.getActivityLogs());
        assertEquals(2, dto.getActivityLogs().size());
        assertEquals("Processing · Machine Received from ITCL", dto.getActivityLogs().get(0).getTitle());
        assertEquals("Approved by POS Admin", dto.getActivityLogs().get(1).getTitle());
    }

    @Test
    @DisplayName("8. Machine Received from ITCL stays manual Done/Undone and does not auto-complete on later steps")
    void testMachineReceivedFromItclManualToggleDoneAndUndone() {
        // Case A: Even when application is DISPATCHED (step 5), step 3 remains Undone until manually confirmed
        application.setStatus(ApplicationStatus.DISPATCHED);
        application.setProcessingSubStatus(ProcessingSubStatus.MACHINE_DISPATCHED_TO_BRANCH);
        when(applicationRepository.findById(application.getId())).thenReturn(Optional.of(application));
        when(statusHistoryRepository.findByApplicationIdOrderByChangedAtDesc(application.getId())).thenReturn(List.of());
        when(applicationFormRepository.findByApplicationId(application.getId())).thenReturn(Optional.empty());

        ApplicationResponseDto dispatchedDto = applicationService.getApplicationById(application.getId(), posAdmin);
        assertFalse(dispatchedDto.isMachineReceivedFromItcl());
        assertTrue(dispatchedDto.getProcessingSteps().get(2).isManualToggleable());
        assertFalse(dispatchedDto.getProcessingSteps().get(2).isCompleted());
        assertNull(dispatchedDto.getProcessingSteps().get(2).getCompletedAt());
        assertEquals(4, dispatchedDto.getProcessingStepIndex()); // Steps 1, 2, 4, 5 done; Step 3 still pending

        // Case B: Toggle Machine Received from ITCL -> Done (on SENT_TO_VENDOR)
        application.setStatus(ApplicationStatus.SENT_TO_VENDOR);
        application.setProcessingSubStatus(ProcessingSubStatus.REQUEST_SENT_TO_ITCL);
        applicationService.toggleMachineReceivedFromItcl(application.getId(), true, "2 units arrived at HO", posAdmin);

        assertTrue(application.isMachineReceivedFromItclConfirmed());
        assertNotNull(application.getMachineReceivedFromItclAt());
        assertEquals("POS Admin HO", application.getMachineReceivedFromItclBy());
        assertEquals(ProcessingSubStatus.MACHINE_RECEIVED_FROM_ITCL, application.getProcessingSubStatus());

        ApplicationResponseDto receivedDto = applicationService.getApplicationById(application.getId(), posAdmin);
        assertTrue(receivedDto.isMachineReceivedFromItcl());
        assertTrue(receivedDto.getProcessingSteps().get(2).isCompleted());
        assertEquals(3, receivedDto.getProcessingStepIndex());

        // Case C: Toggle Machine Received from ITCL -> Undone rolls back sub-status cleanly
        applicationService.toggleMachineReceivedFromItcl(application.getId(), false, "Wrong batch marked", posAdmin);
        assertFalse(application.isMachineReceivedFromItclConfirmed());
        assertNull(application.getMachineReceivedFromItclAt());
        assertNull(application.getMachineReceivedFromItclBy());
        assertEquals(ProcessingSubStatus.REQUEST_SENT_TO_ITCL, application.getProcessingSubStatus());

        ApplicationResponseDto undoneDto = applicationService.getApplicationById(application.getId(), posAdmin);
        assertFalse(undoneDto.isMachineReceivedFromItcl());
        assertFalse(undoneDto.getProcessingSteps().get(2).isCompleted());
        assertEquals(2, undoneDto.getProcessingStepIndex());

        // Case D: On APPROVED (before batch export), Done -> Processing, Undone -> Approved
        application.setStatus(ApplicationStatus.APPROVED);
        application.setProcessingSubStatus(null);
        application.setMachineReceivedFromItcl(null);
        applicationService.toggleMachineReceivedFromItcl(application.getId(), true, null, posAdmin);
        assertEquals(MainApplicationStatus.PROCESSING, application.getMainStatus());

        applicationService.toggleMachineReceivedFromItcl(application.getId(), false, null, posAdmin);
        assertEquals(MainApplicationStatus.APPROVED, application.getMainStatus());
        assertNull(application.getProcessingSubStatus());
    }

    @Test
    @DisplayName("9. Branch Maker and Checker (own branch) can toggle Machine Received from ITCL; cross-branch is blocked")
    void testBranchMakerAndCheckerCanToggleMachineReceived() throws NoSuchMethodException {
        application.setStatus(ApplicationStatus.SENT_TO_VENDOR);
        application.setProcessingSubStatus(ProcessingSubStatus.REQUEST_SENT_TO_ITCL);
        when(applicationRepository.findById(application.getId())).thenReturn(Optional.of(application));

        // Maker of the owning branch marks Done
        applicationService.toggleMachineReceivedFromItcl(application.getId(), true, "Confirmed by branch maker", maker);
        assertTrue(application.isMachineReceivedFromItclConfirmed());
        assertEquals("Branch Maker", application.getMachineReceivedFromItclBy());

        // Checker of the owning branch can Undo
        applicationService.toggleMachineReceivedFromItcl(application.getId(), false, "Reverted by branch checker", checker);
        assertFalse(application.isMachineReceivedFromItclConfirmed());
        assertNull(application.getMachineReceivedFromItclBy());

        // Maker from another branch is denied
        Branch otherBranch = Branch.builder().id(99L).branchCode("0099").branchName("Other Branch").build();
        User otherMaker = User.builder().id(201L).employeeId("other").fullName("Other Maker")
                .role(Role.builder().id(1L).name("BRANCH_MAKER").build()).branch(otherBranch).build();
        assertThrows(BusinessException.class,
                () -> applicationService.toggleMachineReceivedFromItcl(application.getId(), true, null, otherMaker));

        // Verify controller endpoint @PreAuthorize allows Branch Maker/Checker as well as POS Admin
        var method = com.uttarabank.bqrmerchantacquisition.application.controller.ApplicationController.class
                .getDeclaredMethod("toggleMachineReceived", Long.class, boolean.class, String.class,
                        org.springframework.web.servlet.mvc.support.RedirectAttributes.class);
        var preAuth = method.getAnnotation(org.springframework.security.access.prepost.PreAuthorize.class);
        assertNotNull(preAuth);
        assertTrue(preAuth.value().contains("BRANCH_MAKER"));
        assertTrue(preAuth.value().contains("BRANCH_CHECKER"));
        assertTrue(preAuth.value().contains("POS_ADMIN"));
    }

    @Test
    @DisplayName("10. Branch & POS Admin authorization/rejection roles are strictly separated and POS Admin rejection details populate for Maker")
    void testStageSeparationAndPosAdminRejectionAttribution() {
        when(applicationRepository.findById(application.getId())).thenReturn(Optional.of(application));

        // At SUBMITTED: POS Admin cannot authorize branch stage or reject at branch stage
        application.setStatus(ApplicationStatus.SUBMITTED);
        assertThrows(BusinessException.class, () -> applicationService.authorizeByBranch(application.getId(), posAdmin));
        assertThrows(BusinessException.class, () -> applicationService.rejectApplication(application.getId(), "Cannot reject here", posAdmin));
        assertThrows(BusinessException.class, () -> applicationService.approveApplication(application.getId(), posAdmin));

        // Branch Checker authorizes SUBMITTED -> AUTHORIZED_BY_BRANCH
        applicationService.authorizeByBranch(application.getId(), checker);
        assertEquals(ApplicationStatus.AUTHORIZED_BY_BRANCH, application.getStatus());

        // At AUTHORIZED_BY_BRANCH: Branch Checker cannot approve or reject at POS Admin stage
        assertThrows(BusinessException.class, () -> applicationService.approveApplication(application.getId(), checker));
        assertThrows(BusinessException.class, () -> applicationService.rejectApplication(application.getId(), "Too late for checker", checker));

        // POS Admin rejects at AUTHORIZED_BY_BRANCH -> REJECTED (returned to Maker)
        applicationService.rejectApplication(application.getId(), "TIN certificate mismatch", posAdmin);
        assertEquals(ApplicationStatus.REJECTED, application.getStatus());
        assertEquals("TIN certificate mismatch", application.getRejectionReason());

        BqrApplicationStatusHistory rejectHistory = BqrApplicationStatusHistory.builder()
                .application(application)
                .fromStatus(ApplicationStatus.AUTHORIZED_BY_BRANCH.name())
                .toStatus(ApplicationStatus.REJECTED.name())
                .action("REJECT")
                .remarks("[POS Admin] TIN certificate mismatch")
                .changedBy(posAdmin)
                .changedAt(LocalDateTime.now())
                .build();

        when(statusHistoryRepository.findFirstByApplicationIdAndActionOrderByChangedAtDesc(application.getId(), "AUTHORIZE_BRANCH"))
                .thenReturn(null);
        when(statusHistoryRepository.findFirstByApplicationIdAndActionOrderByChangedAtDesc(application.getId(), "APPROVE"))
                .thenReturn(null);
        when(statusHistoryRepository.findFirstByApplicationIdAndActionOrderByChangedAtDesc(application.getId(), "REJECT"))
                .thenReturn(rejectHistory);
        when(statusHistoryRepository.findByApplicationIdOrderByChangedAtDesc(application.getId()))
                .thenReturn(List.of(rejectHistory));
        when(applicationFormRepository.findByApplicationId(application.getId())).thenReturn(Optional.empty());

        ApplicationResponseDto rejectedDto = applicationService.getApplicationById(application.getId(), maker);
        assertEquals(MainApplicationStatus.DECLINED, rejectedDto.getResolvedMainStatus());
        assertEquals("POS Admin HO", rejectedDto.getRejectedByFullName());
        assertEquals("POS Admin", rejectedDto.getRejectedByStage());
        assertEquals("Rejected by POS Admin (Returned to Maker)", rejectedDto.getActivityLogs().get(0).getTitle());
    }
}

