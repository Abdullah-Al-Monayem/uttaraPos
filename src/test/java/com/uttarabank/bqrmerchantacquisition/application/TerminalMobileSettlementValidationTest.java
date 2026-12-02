package com.uttarabank.bqrmerchantacquisition.application;

import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFormDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.TerminalFormDto;
import com.uttarabank.bqrmerchantacquisition.application.mapper.ApplicationMapper;
import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationFormRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalRepository;
import com.uttarabank.bqrmerchantacquisition.application.service.ApplicationServiceImpl;
import com.uttarabank.bqrmerchantacquisition.application.workflow.ApplicationWorkflowService;
import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.location.District;
import com.uttarabank.bqrmerchantacquisition.domain.location.DistrictRepository;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TerminalMobileSettlementValidationTest {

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
    private com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationDocumentRepository applicationDocumentRepository;

    @Mock
    private TerminalRepository terminalRepository;

    @Mock
    private com.uttarabank.bqrmerchantacquisition.application.repository.BusinessTypeRepository businessTypeRepository;

    @Mock
    private com.uttarabank.bqrmerchantacquisition.application.repository.TerminalTypeRepository terminalTypeRepository;

    @Mock
    private com.uttarabank.bqrmerchantacquisition.application.repository.PaymentModeRepository paymentModeRepository;

    @InjectMocks
    private ApplicationServiceImpl applicationService;

    private User testUser;
    private Branch testBranch;
    private District testDistrict;

    @BeforeEach
    void setUp() {
        Role makerRole = Role.builder().id(1L).name("BRANCH_MAKER").build();
        testBranch = Branch.builder().id(1L).branchCode("0127").branchName("Principal Branch").build();
        testUser = User.builder().id(1L).employeeId("testmaker").role(makerRole).branch(testBranch).build();
        testDistrict = District.builder().id(14L).districtName("Dhaka").districtCode("DHA").build();

        org.mockito.Mockito.lenient().when(businessTypeRepository.findByDescriptionIgnoreCase(any()))
                .thenAnswer(inv -> Optional.of(new com.uttarabank.bqrmerchantacquisition.domain.application.BusinessType(1L, inv.getArgument(0))));
        org.mockito.Mockito.lenient().when(terminalTypeRepository.findByMerchantTypeIgnoreCase(any()))
                .thenAnswer(inv -> Optional.of(new com.uttarabank.bqrmerchantacquisition.domain.application.TerminalType(1L, inv.getArgument(0))));
        org.mockito.Mockito.lenient().when(paymentModeRepository.findByPaymentModeIgnoreCase(any()))
                .thenAnswer(inv -> Optional.of(new com.uttarabank.bqrmerchantacquisition.domain.application.PaymentMode(1, inv.getArgument(0))));
    }

    private ApplicationFormDto buildFormWithTerminals(String settlementAccount, List<TerminalFormDto> terminals) {
        return ApplicationFormDto.builder()
                .agreementDate(LocalDate.now())
                .merchantName("Test Merchant")
                .ownerName("Test Owner")
                .businessType("Retail")
                .contactNo("01711234567")
                .companyAddress("Dhaka")
                .contactAddress("Dhaka")
                .districtId(14L)
                .settlementAccount(settlementAccount)
                .accountName("Test Account Name")
                .onUsMdrAccount(BigDecimal.ZERO)
                .onUsMdrCredit(BigDecimal.ZERO)
                .otherMdrAccount(BigDecimal.ZERO)
                .otherMdrCredit(BigDecimal.ZERO)
                .dailyLimit(BigDecimal.valueOf(500000))
                .monthlyLimit(BigDecimal.valueOf(10000000))
                .terminals(new ArrayList<>(terminals))
                .build();
    }

    @Test
    @DisplayName("Duplicate terminal mobile on same form under same settlement account should fail")
    void testDuplicateMobileOnSameFormFails() {
        List<TerminalFormDto> terminals = List.of(
                TerminalFormDto.builder().terminalName("Term A").mcc("5411").location("Loc A").terminalMobileNo("01957575456").build(),
                TerminalFormDto.builder().terminalName("Term B").mcc("5411").location("Loc B").terminalMobileNo("01957575456").build()
        );
        ApplicationFormDto form = buildFormWithTerminals("012711000123456", terminals);

        when(districtRepository.findById(14L)).thenReturn(Optional.of(testDistrict));
        when(applicationRepository.existsBySettlementAccount("012711000123456")).thenReturn(false);

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            applicationService.createApplication(form, testUser);
        });

        assertTrue(ex.getMessage().contains("used by more than one terminal on this form"));
    }

    @Test
    @DisplayName("Terminal mobile already used under SAME settlement account in DB should fail")
    void testMobileAlreadyInSameSettlementAccountFails() {
        List<TerminalFormDto> terminals = List.of(
                TerminalFormDto.builder().terminalName("Term A").mcc("5411").location("Loc A").terminalMobileNo("01957575456").build()
        );
        ApplicationFormDto form = buildFormWithTerminals("012711000123456", terminals);

        when(districtRepository.findById(14L)).thenReturn(Optional.of(testDistrict));
        when(applicationRepository.existsBySettlementAccount("012711000123456")).thenReturn(false);
        when(terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccount("01957575456", "012711000123456"))
                .thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            applicationService.createApplication(form, testUser);
        });

        assertTrue(ex.getMessage().contains("already registered with another terminal under settlement account"));
    }

    @Test
    @DisplayName("Terminal mobile used under DIFFERENT settlement account in DB should SUCCEED")
    void testMobileUsedInDifferentSettlementAccountSucceeds() {
        List<TerminalFormDto> terminals = List.of(
                TerminalFormDto.builder().terminalName("Term A").mcc("5411").location("Loc A").terminalMobileNo("01957575456").build(),
                TerminalFormDto.builder().terminalName("Term B").mcc("5411").location("Loc B").terminalMobileNo("01754543454").build()
        );
        ApplicationFormDto form = buildFormWithTerminals("012722000999999", terminals);

        when(districtRepository.findById(14L)).thenReturn(Optional.of(testDistrict));
        when(applicationRepository.existsBySettlementAccount("012722000999999")).thenReturn(false);
        // Returns FALSE because the numbers do NOT exist under settlement account "012722000999999" (even if they exist in other accounts)
        when(terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccount("01957575456", "012722000999999"))
                .thenReturn(false);
        when(terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccount("01754543454", "012722000999999"))
                .thenReturn(false);

        when(applicationRepository.save(any(Application.class))).thenAnswer(i -> {
            Application app = i.getArgument(0);
            app.setId(100L);
            app.setApplicationNo("APP-100");
            return app;
        });

        assertDoesNotThrow(() -> {
            applicationService.createDraftApplication(form, testUser);
        });
    }

    @Test
    @DisplayName("addTerminal: adding terminal with mobile already in same settlement account should fail")
    void testAddTerminalFailsIfMobileInSameSettlement() {
        Application app = Application.builder()
                .id(10L)
                .applicationNo("APP-10")
                .settlementAccount("012711000123456")
                .status(ApplicationStatus.SUBMITTED)
                .branch(testBranch)
                .terminals(new ArrayList<>())
                .build();

        when(applicationRepository.findById(10L)).thenReturn(Optional.of(app));
        when(terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccount("01957575456", "012711000123456"))
                .thenReturn(true);

        TerminalFormDto dto = TerminalFormDto.builder()
                .terminalName("New Terminal")
                .mcc("5411")
                .location("Loc")
                .terminalMobileNo("01957575456")
                .build();

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            applicationService.addTerminal(10L, dto, testUser);
        });

        assertTrue(ex.getMessage().contains("already registered with another terminal under settlement account"));
    }

    @Test
    @DisplayName("addTerminal: adding terminal with mobile from DIFFERENT settlement account should SUCCEED")
    void testAddTerminalSucceedsIfMobileOnlyInDifferentSettlement() {
        Application app = Application.builder()
                .id(20L)
                .applicationNo("APP-20")
                .settlementAccount("012722000999999")
                .status(ApplicationStatus.SUBMITTED)
                .branch(testBranch)
                .terminals(new ArrayList<>())
                .build();

        when(applicationRepository.findById(20L)).thenReturn(Optional.of(app));
        // Mobile "01957575456" belongs to another settlement account, NOT "012722000999999"
        when(terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccount("01957575456", "012722000999999"))
                .thenReturn(false);

        when(applicationRepository.save(any(Application.class))).thenAnswer(i -> i.getArgument(0));

        TerminalFormDto dto = TerminalFormDto.builder()
                .terminalName("New Terminal")
                .mcc("5411")
                .location("Loc")
                .terminalMobileNo("01957575456")
                .build();

        assertDoesNotThrow(() -> {
            applicationService.addTerminal(20L, dto, testUser);
        });
    }

    @Test
    @DisplayName("updateTerminal: editing pending terminal successfully updates details")
    void testUpdateTerminalSuccess() {
        Terminal t1 = Terminal.builder()
                .id(101L)
                .terminalName("Old Counter")
                .location("Old Loc")
                .terminalMobileNo("01711111111")
                .mcc("5411")
                .status(TerminalStatus.PENDING_APPROVAL)
                .build();

        List<Terminal> terminals = new ArrayList<>();
        terminals.add(t1);

        Application app = Application.builder()
                .id(30L)
                .applicationNo("APP-30")
                .settlementAccount("012722000123456")
                .status(ApplicationStatus.APPROVED)
                .branch(testBranch)
                .terminals(terminals)
                .build();
        t1.setApplication(app);

        when(applicationRepository.findById(30L)).thenReturn(Optional.of(app));
        when(terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccountAndIdNot("01722222222", "012722000123456", 101L))
                .thenReturn(false);
        when(applicationRepository.save(any(Application.class))).thenAnswer(i -> i.getArgument(0));

        TerminalFormDto updateDto = TerminalFormDto.builder()
                .terminalName("Counter-02 Updated")
                .location("2nd Floor Outlet")
                .terminalMobileNo("01722222222")
                .mcc("5411")
                .build();

        assertDoesNotThrow(() -> {
            applicationService.updateTerminal(30L, 101L, updateDto, testUser);
        });

        org.junit.jupiter.api.Assertions.assertEquals("COUNTER-02 UPDATED", t1.getTerminalName());
        org.junit.jupiter.api.Assertions.assertEquals("2ND FLOOR OUTLET", t1.getLocation());
        org.junit.jupiter.api.Assertions.assertEquals("01722222222", t1.getTerminalMobileNo());
    }

    @Test
    @DisplayName("deleteTerminal: deleting pending terminal leaves parent application intact, cannot delete only terminal")
    void testDeleteTerminalRules() {
        Terminal activeTerm = Terminal.builder()
                .id(201L)
                .terminalName("Counter-01")
                .status(TerminalStatus.APPROVED)
                .build();

        Terminal pendingTerm = Terminal.builder()
                .id(202L)
                .terminalName("Counter-02 Typo")
                .terminalMobileNo("01733333333")
                .status(TerminalStatus.PENDING_APPROVAL)
                .build();

        List<Terminal> terminals = new ArrayList<>();
        terminals.add(activeTerm);
        terminals.add(pendingTerm);

        Application app = Application.builder()
                .id(40L)
                .applicationNo("APP-40")
                .settlementAccount("012722000777777")
                .status(ApplicationStatus.APPROVED)
                .branch(testBranch)
                .terminals(terminals)
                .build();
        activeTerm.setApplication(app);
        pendingTerm.setApplication(app);

        when(applicationRepository.findById(40L)).thenReturn(Optional.of(app));
        when(applicationRepository.save(any(Application.class))).thenAnswer(i -> i.getArgument(0));

        // Delete pendingTerm (202L) -> should succeed
        assertDoesNotThrow(() -> {
            applicationService.deleteTerminal(40L, 202L, testUser);
        });

        org.junit.jupiter.api.Assertions.assertEquals(1, app.getTerminals().size());
        org.junit.jupiter.api.Assertions.assertEquals(201L, app.getTerminals().get(0).getId());

        // Attempting to delete the last remaining terminal should fail even if pending
        activeTerm.setStatus(TerminalStatus.PENDING_APPROVAL);
        BusinessException ex = assertThrows(BusinessException.class, () -> {
            applicationService.deleteTerminal(40L, 201L, testUser);
        });
        assertTrue(ex.getMessage().contains("Cannot delete the only terminal"));
    }

    @Test
    @DisplayName("rejectTerminal: rejecting pending terminal by checker preserves parent APPROVED status")
    void testRejectTerminalPreservesParentApproved() {
        Terminal activeTerm = Terminal.builder()
                .id(301L)
                .terminalName("Counter-01 Active")
                .status(TerminalStatus.APPROVED)
                .build();

        Terminal badTerm = Terminal.builder()
                .id(302L)
                .terminalName("Counter-02 Wrong Number")
                .terminalMobileNo("01744444444")
                .status(TerminalStatus.PENDING_APPROVAL)
                .build();

        List<Terminal> terminals = new ArrayList<>();
        terminals.add(activeTerm);
        terminals.add(badTerm);

        Application app = Application.builder()
                .id(50L)
                .applicationNo("APP-50")
                .settlementAccount("012722000888888")
                .status(ApplicationStatus.APPROVED)
                .branch(testBranch)
                .terminals(terminals)
                .build();
        activeTerm.setApplication(app);
        badTerm.setApplication(app);

        when(applicationRepository.findById(50L)).thenReturn(Optional.of(app));
        when(applicationRepository.save(any(Application.class))).thenAnswer(i -> i.getArgument(0));

        assertDoesNotThrow(() -> {
            applicationService.rejectTerminal(50L, 302L, "Mobile number KYC mismatch", testUser);
        });

        // Verify terminal is retained in REJECTED status with reason, and parent application remains APPROVED
        org.junit.jupiter.api.Assertions.assertEquals(2, app.getTerminals().size());
        org.junit.jupiter.api.Assertions.assertEquals(TerminalStatus.REJECTED, badTerm.getStatus());
        org.junit.jupiter.api.Assertions.assertEquals("Mobile number KYC mismatch", badTerm.getRejectionReason());
        org.junit.jupiter.api.Assertions.assertEquals(ApplicationStatus.APPROVED, app.getStatus());

        // Now test Edit & Resubmit of the rejected terminal
        TerminalFormDto editDto = TerminalFormDto.builder()
                .id(302L)
                .terminalName("Counter-02 Corrected")
                .location("2nd Floor Outlet")
                .terminalMobileNo("01799999999")
                .mcc("5411")
                .build();

        when(terminalRepository.existsByTerminalMobileNoAndApplication_SettlementAccountAndIdNot(eq("01799999999"), eq("012722000888888"), eq(302L)))
                .thenReturn(false);

        assertDoesNotThrow(() -> {
            applicationService.updateTerminal(50L, 302L, editDto, testUser);
        });

        // Resubmission should reset status to PENDING_APPROVAL and clear rejectionReason
        org.junit.jupiter.api.Assertions.assertEquals(TerminalStatus.PENDING_APPROVAL, badTerm.getStatus());
        org.junit.jupiter.api.Assertions.assertNull(badTerm.getRejectionReason());
        org.junit.jupiter.api.Assertions.assertEquals("01799999999", badTerm.getTerminalMobileNo());
        org.junit.jupiter.api.Assertions.assertEquals("COUNTER-02 CORRECTED", badTerm.getTerminalName());
        org.junit.jupiter.api.Assertions.assertEquals(ApplicationStatus.APPROVED, app.getStatus());
    }

    @Test
    @DisplayName("createDraftApplication: multiple MCC-only terminals auto-fill name/location from Business Info and keep mobile null")
    void testMultipleMccOnlyTerminalsAutoFillBusinessInfo() {
        List<TerminalFormDto> terminals = List.of(
                TerminalFormDto.builder().mcc("5411").build(),
                TerminalFormDto.builder().terminalName("").location("").terminalMobileNo("").mcc("5812").build()
        );
        ApplicationFormDto form = buildFormWithTerminals("012722000111222", terminals);
        form.setOutletName("Rahim Outlet");
        form.setOutletAddress("Motijheel C/A, Dhaka");

        when(districtRepository.findById(14L)).thenReturn(Optional.of(testDistrict));
        when(applicationRepository.existsBySettlementAccount("012722000111222")).thenReturn(false);

        final Application[] savedHolder = new Application[1];
        when(applicationRepository.save(any(Application.class))).thenAnswer(i -> {
            Application app = i.getArgument(0);
            app.setId(200L);
            app.setApplicationNo("DRAFT-200");
            savedHolder[0] = app;
            return app;
        });

        assertDoesNotThrow(() -> {
            applicationService.createDraftApplication(form, testUser);
        });

        Application saved = savedHolder[0];
        org.junit.jupiter.api.Assertions.assertEquals(2, saved.getTerminals().size());
        org.junit.jupiter.api.Assertions.assertEquals("RAHIM OUTLET", saved.getTerminals().get(0).getTerminalName());
        org.junit.jupiter.api.Assertions.assertEquals("MOTIJHEEL C/A, DHAKA", saved.getTerminals().get(0).getLocation());
        org.junit.jupiter.api.Assertions.assertNull(saved.getTerminals().get(0).getTerminalMobileNo());
        org.junit.jupiter.api.Assertions.assertEquals("5411", saved.getTerminals().get(0).getMcc());
        org.junit.jupiter.api.Assertions.assertEquals("RAHIM OUTLET", saved.getTerminals().get(1).getTerminalName());
        org.junit.jupiter.api.Assertions.assertEquals("MOTIJHEEL C/A, DHAKA", saved.getTerminals().get(1).getLocation());
        org.junit.jupiter.api.Assertions.assertNull(saved.getTerminals().get(1).getTerminalMobileNo());
        org.junit.jupiter.api.Assertions.assertEquals("5812", saved.getTerminals().get(1).getMcc());
    }
}
