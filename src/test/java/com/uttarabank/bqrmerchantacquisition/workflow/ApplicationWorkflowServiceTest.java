package com.uttarabank.bqrmerchantacquisition.workflow;

import com.uttarabank.bqrmerchantacquisition.application.repository.BqrApplicationStatusHistoryRepository;
import com.uttarabank.bqrmerchantacquisition.application.workflow.ApplicationWorkflowService;
import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.role.Role;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ApplicationWorkflowServiceTest {

    @Mock
    private BqrApplicationStatusHistoryRepository historyRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private ApplicationWorkflowService workflowService;

    private User maker;
    private User branchChecker;
    private User cdAdmin;
    private Application application;
    private Terminal terminal;

    @BeforeEach
    void setUp() {
        Role makerRole = Role.builder().id(1L).name("ROLE_BRANCH_MAKER").build();
        Role checkerRole = Role.builder().id(2L).name("ROLE_BRANCH_CHECKER").build();
        Role cdAdminRole = Role.builder().id(3L).name("ROLE_CD_ADMIN").build();

        maker = User.builder().id(101L).employeeId("maker01").fullName("Maker 01").role(makerRole).build();
        branchChecker = User.builder().id(102L).employeeId("checker01").fullName("Checker 01").role(checkerRole).build();
        cdAdmin = User.builder().id(103L).employeeId("cdadmin01").fullName("CD Admin 01").role(cdAdminRole).build();

        terminal = Terminal.builder()
                .id(1L)
                .terminalName("COUNTER-01")
                .location("DHAKA BRANCH")
                .status(TerminalStatus.PENDING_APPROVAL)
                .build();

        List<Terminal> terminals = new ArrayList<>();
        terminals.add(terminal);

        application = Application.builder()
                .id(501L)
                .applicationNo("BQR-20260902-0001")
                .merchantName("TECH BAZAAR")
                .status(ApplicationStatus.DRAFT)
                .createdBy(maker)
                .terminals(terminals)
                .build();
        terminal.setApplication(application);
    }

    @Test
    @DisplayName("1. Maker submits draft -> status changes to SUBMITTED")
    void testSubmitDraft() {
        workflowService.submitDraft(application, maker);

        assertEquals(ApplicationStatus.SUBMITTED, application.getStatus());
        assertEquals(maker, application.getUpdatedBy());
        verify(historyRepository).save(any());
    }

    @Test
    @DisplayName("2. Branch Checker authorises submitted application -> status changes to AUTHORIZED_BY_BRANCH and preserves maker remarks")
    void testAuthorizeByBranch() {
        application.setStatus(ApplicationStatus.SUBMITTED);
        application.setRemarks("Maker note");
        terminal.setStatus(TerminalStatus.PENDING_APPROVAL);

        workflowService.authorizeByBranch(application, branchChecker);

        assertEquals(ApplicationStatus.AUTHORIZED_BY_BRANCH, application.getStatus());
        assertEquals(TerminalStatus.AUTHORIZED_BY_BRANCH, terminal.getStatus());
        assertEquals("Maker note", application.getRemarks());
        assertEquals(branchChecker, application.getUpdatedBy());
        verify(historyRepository).save(any());
    }

    @Test
    @DisplayName("3. Card Division approves authorized application -> status changes to APPROVED and preserves maker remarks")
    void testCdAdminApprove() {
        application.setStatus(ApplicationStatus.AUTHORIZED_BY_BRANCH);
        application.setRemarks("Maker note");
        terminal.setStatus(TerminalStatus.AUTHORIZED_BY_BRANCH);

        workflowService.approve(application, cdAdmin);

        assertEquals(ApplicationStatus.APPROVED, application.getStatus());
        assertEquals(TerminalStatus.APPROVED, terminal.getStatus());
        assertEquals("Maker note", application.getRemarks());
        assertEquals(cdAdmin, application.getUpdatedBy());
        verify(historyRepository).save(any());
    }

    @Test
    @DisplayName("4. Branch Checker rejects submitted application -> status changes to REJECTED with reason")
    void testBranchCheckerReject() {
        application.setStatus(ApplicationStatus.SUBMITTED);

        workflowService.reject(application, "NID document is blurry", branchChecker);

        assertEquals(ApplicationStatus.REJECTED, application.getStatus());
        assertEquals("NID document is blurry", application.getRejectionReason());
        assertEquals(branchChecker, application.getUpdatedBy());
        verify(historyRepository).save(any());
    }

    @Test
    @DisplayName("5. CD Admin rejects authorized application -> status changes to REJECTED with reason")
    void testCdAdminReject() {
        application.setStatus(ApplicationStatus.AUTHORIZED_BY_BRANCH);

        workflowService.reject(application, "Trade license expired", cdAdmin);

        assertEquals(ApplicationStatus.REJECTED, application.getStatus());
        assertEquals("Trade license expired", application.getRejectionReason());
        assertEquals(cdAdmin, application.getUpdatedBy());
        verify(historyRepository).save(any());
    }

    @Test
    @DisplayName("6. Maker resubmits rejected application -> status resets to SUBMITTED for Branch Checker")
    void testMakerResubmit() {
        application.setStatus(ApplicationStatus.REJECTED);
        application.setRemarks("Trade license expired");
        terminal.setStatus(TerminalStatus.AUTHORIZED_BY_BRANCH);

        workflowService.resubmit(application, maker);

        assertEquals(ApplicationStatus.SUBMITTED, application.getStatus());
        assertEquals(TerminalStatus.PENDING_APPROVAL, terminal.getStatus());
        assertEquals(maker, application.getUpdatedBy());
        verify(historyRepository).save(any());
    }

    @Test
    @DisplayName("7. Additional terminal added to SENT_TO_VENDOR application does not demote application status")
    void testAdditionalTerminalPreservesOperationalStatus() {
        terminal.setStatus(TerminalStatus.SENT_TO_VENDOR);
        application.setStatus(ApplicationStatus.SENT_TO_VENDOR);

        Terminal terminal2 = Terminal.builder()
                .id(2L)
                .terminalName("COUNTER-02")
                .location("DHAKA BRANCH")
                .status(TerminalStatus.PENDING_APPROVAL)
                .application(application)
                .build();
        application.getTerminals().add(terminal2);

        workflowService.recomputeApplicationStatus(application);

        // Application status must remain SENT_TO_VENDOR, NOT demoted to SUBMITTED
        assertEquals(ApplicationStatus.SENT_TO_VENDOR, application.getStatus());
        assertEquals(TerminalStatus.SENT_TO_VENDOR, terminal.getStatus());
        assertEquals(TerminalStatus.PENDING_APPROVAL, terminal2.getStatus());
    }

    @Test
    @DisplayName("8. Branch Checker can authorize additional pending terminal while application remains in processing")
    void testAuthorizeAdditionalTerminal() {
        terminal.setStatus(TerminalStatus.SENT_TO_VENDOR);
        application.setStatus(ApplicationStatus.SENT_TO_VENDOR);

        Terminal terminal2 = Terminal.builder()
                .id(2L)
                .terminalName("COUNTER-02")
                .location("DHAKA BRANCH")
                .status(TerminalStatus.PENDING_APPROVAL)
                .application(application)
                .build();
        application.getTerminals().add(terminal2);

        workflowService.authorizeByBranch(application, branchChecker);

        assertEquals(ApplicationStatus.SENT_TO_VENDOR, application.getStatus());
        assertEquals(TerminalStatus.SENT_TO_VENDOR, terminal.getStatus());
        assertEquals(TerminalStatus.AUTHORIZED_BY_BRANCH, terminal2.getStatus());
        verify(historyRepository).save(any());
    }

    @Test
    @DisplayName("9. CD Admin can approve additional authorized terminal while application remains in processing")
    void testApproveAdditionalTerminal() {
        terminal.setStatus(TerminalStatus.SENT_TO_VENDOR);
        application.setStatus(ApplicationStatus.SENT_TO_VENDOR);

        Terminal terminal2 = Terminal.builder()
                .id(2L)
                .terminalName("COUNTER-02")
                .location("DHAKA BRANCH")
                .status(TerminalStatus.AUTHORIZED_BY_BRANCH)
                .application(application)
                .build();
        application.getTerminals().add(terminal2);

        workflowService.approve(application, cdAdmin);

        assertEquals(TerminalStatus.SENT_TO_VENDOR, terminal.getStatus());
        assertEquals(TerminalStatus.APPROVED, terminal2.getStatus());
        verify(historyRepository).save(any());
    }

    @Test
    @DisplayName("10. Rejecting application marks all unapproved terminals as REJECTED with rejection reason")
    void testRejectApplicationUpdatesTerminals() {
        application.setStatus(ApplicationStatus.AUTHORIZED_BY_BRANCH);
        terminal.setStatus(TerminalStatus.AUTHORIZED_BY_BRANCH);

        workflowService.reject(application, "Incorrect merchant trade license", cdAdmin);

        assertEquals(ApplicationStatus.REJECTED, application.getStatus());
        assertEquals("Incorrect merchant trade license", application.getRejectionReason());
        assertEquals(TerminalStatus.REJECTED, terminal.getStatus());
        assertEquals("Incorrect merchant trade license", terminal.getRejectionReason());
        verify(historyRepository).save(any());
    }

    @Test
    @DisplayName("11. Cannot authorize or approve an application in REJECTED status")
    void testCannotAuthorizeOrApproveRejectedApplication() {
        application.setStatus(ApplicationStatus.REJECTED);
        terminal.setStatus(TerminalStatus.REJECTED);

        assertThrows(BusinessException.class, () -> {
            workflowService.authorizeByBranch(application, branchChecker);
        });

        assertThrows(BusinessException.class, () -> {
            workflowService.approve(application, cdAdmin);
        });
    }

    @Test
    @DisplayName("12. POS Admin cannot approve SUBMITTED application directly without Branch Checker authorization")
    void testCannotBypassBranchAuthorization() {
        application.setStatus(ApplicationStatus.SUBMITTED);
        terminal.setStatus(TerminalStatus.PENDING_APPROVAL);

        assertThrows(BusinessException.class, () -> workflowService.approve(application, cdAdmin));
    }

    @Test
    @DisplayName("13. POS Admin rejects -> Maker resubmits (clears reason) -> Branch Checker authorizes -> POS Admin approves")
    void testPosAdminRejectBackToMakerEditAndResubmitFlow() {
        application.setStatus(ApplicationStatus.AUTHORIZED_BY_BRANCH);
        terminal.setStatus(TerminalStatus.AUTHORIZED_BY_BRANCH);

        workflowService.reject(application, "Invalid NID scan", cdAdmin);
        assertEquals(ApplicationStatus.REJECTED, application.getStatus());
        assertEquals("Invalid NID scan", application.getRejectionReason());
        assertEquals(TerminalStatus.REJECTED, terminal.getStatus());
        assertEquals("Invalid NID scan", terminal.getRejectionReason());

        // Maker edits & resubmits -> returns to Branch Checker stage and clears rejection reason
        workflowService.resubmit(application, maker);
        assertEquals(ApplicationStatus.SUBMITTED, application.getStatus());
        assertNull(application.getRejectionReason());
        assertEquals(TerminalStatus.PENDING_APPROVAL, terminal.getStatus());
        assertNull(terminal.getRejectionReason());

        // Branch Checker re-verifies and authorizes
        workflowService.authorizeByBranch(application, branchChecker);
        assertEquals(ApplicationStatus.AUTHORIZED_BY_BRANCH, application.getStatus());
        assertEquals(TerminalStatus.AUTHORIZED_BY_BRANCH, terminal.getStatus());

        // POS Admin finally approves
        workflowService.approve(application, cdAdmin);
        assertEquals(ApplicationStatus.APPROVED, application.getStatus());
        assertEquals(TerminalStatus.APPROVED, terminal.getStatus());
    }
}
