package com.uttarabank.bqrmerchantacquisition.application;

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
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationFormDocument;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.FeesType;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.location.District;
import com.uttarabank.bqrmerchantacquisition.domain.location.DistrictRepository;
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
import org.mockito.Spy;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationDraftSubmissionValidationTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private DistrictRepository districtRepository;

    @Spy
    private ApplicationMapper applicationMapper = new ApplicationMapper();

    @Mock
    private ApplicationWorkflowService workflowService;

    @Mock
    private AuditService auditService;

    @Mock
    private ApplicationFormRepository applicationFormRepository;

    @Mock
    private ApplicationDocumentRepository applicationDocumentRepository;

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

    @Mock
    private BqrApplicationStatusHistoryRepository statusHistoryRepository;

    @InjectMocks
    private ApplicationServiceImpl applicationService;

    private User maker;
    private Branch branch;
    private District district;

    @BeforeEach
    void setUp() {
        Role makerRole = Role.builder().id(1L).name("BRANCH_MAKER").build();
        branch = Branch.builder().id(1L).branchCode("0127").branchName("Principal Branch").build();
        maker = User.builder().id(10L).employeeId("maker01").role(makerRole).branch(branch).build();
        district = District.builder().id(14L).districtName("Dhaka").districtCode("DHA").build();
    }

    private Application buildCompleteDraftApplication() {
        Application app = Application.builder()
                .id(101L)
                .applicationNo("DRAFT-261201-1")
                .agreementDate(LocalDate.now())
                .branch(branch)
                .createdBy(maker)
                .merchantName("M/S Rahim Grocery Store")
                .outletName("Rahim Grocery Outlet")
                .outletAddress("Shop #12, Motijheel C/A, Dhaka")
                .contactAddress("Shop #12, Motijheel C/A, Dhaka")
                .districtRef(district)
                .district("Dhaka")
                .postalCode("1000")
                .outletLocation("Urban")
                .tradeLicenseNo("TRAD/DNCC/012345/2026")
                .tin("123456789012")
                .bin("123456789")
                .contactNo("01711234567")
                .smsNotificationMobile("01711234567")
                .businessType("Sole Proprietorship")
                .ownerName("Md. Abdur Rahim")
                .paymentMethod("Own Account")
                .settlementAccount("012712100012345")
                .accountName("MD. RAHIM GROCERY STORE")
                .onUsMdrAccount(new BigDecimal("0.50"))
                .feesType(FeesType.PERCENTAGE)
                .status(ApplicationStatus.DRAFT)
                .terminals(new ArrayList<>())
                .build();

        Terminal terminal = Terminal.builder()
                .id(1L)
                .terminalName("RAHIM GROCERY OUTLET")
                .location("SHOP #12, MOTIJHEEL C/A, DHAKA")
                .mcc("5411")
                .status(TerminalStatus.PENDING_APPROVAL)
                .application(app)
                .build();
        app.setTerminals(new ArrayList<>(List.of(terminal)));
        return app;
    }

    @Test
    @DisplayName("submitDraftApplication rejects incomplete draft missing SubmitGroup required fields")
    void testSubmitDraftRejectsMissingSubmitGroupFields() {
        Application incompleteDraft = buildCompleteDraftApplication();
        incompleteDraft.setTradeLicenseNo("");
        incompleteDraft.setTin(null);
        incompleteDraft.setBin("");

        when(applicationRepository.findById(101L)).thenReturn(Optional.of(incompleteDraft));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> applicationService.submitDraftApplication(101L, maker));

        assertTrue(ex.getMessage().contains("Trade License No. is required"));
        assertTrue(ex.getMessage().contains("TIN/e-TIN is required"));
        assertTrue(ex.getMessage().contains("BIN is required"));
        verify(workflowService, never()).submitDraft(any(), any());
    }

    @Test
    @DisplayName("submitDraftApplication rejects IBFT draft missing bankName, bankBranch, or routingNo")
    void testSubmitDraftRejectsIncompleteIbftDetails() {
        Application ibftDraft = buildCompleteDraftApplication();
        ibftDraft.setPaymentMethod("IBFT");
        ibftDraft.setBankName("");
        ibftDraft.setBankBranch(null);
        ibftDraft.setRoutingNo("");

        when(applicationRepository.findById(101L)).thenReturn(Optional.of(ibftDraft));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> applicationService.submitDraftApplication(101L, maker));

        assertTrue(ex.getMessage().contains("Bank Name is required for IBFT settlement"));
        assertTrue(ex.getMessage().contains("Branch Name is required for IBFT settlement"));
        assertTrue(ex.getMessage().contains("Routing No is required for IBFT settlement"));
        verify(workflowService, never()).submitDraft(any(), any());
    }

    @Test
    @DisplayName("submitDraftApplication rejects draft without uploaded Application Form PDF")
    void testSubmitDraftRejectsMissingApplicationFormPdf() {
        Application draft = buildCompleteDraftApplication();

        when(applicationRepository.findById(101L)).thenReturn(Optional.of(draft));
        when(applicationFormRepository.findByApplicationId(101L)).thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> applicationService.submitDraftApplication(101L, maker));

        assertTrue(ex.getMessage().contains("Application form PDF document is required"));
        verify(workflowService, never()).submitDraft(any(), any());
    }

    @Test
    @DisplayName("submitDraftApplication succeeds when all required fields and Application Form PDF exist")
    void testSubmitDraftSucceedsWhenComplete() {
        Application draft = buildCompleteDraftApplication();
        ApplicationFormDocument doc = ApplicationFormDocument.builder()
                .id(1L)
                .application(draft)
                .filePath("uploads/form/DRAFT-261201-1.pdf")
                .build();

        when(applicationRepository.findById(101L)).thenReturn(Optional.of(draft));
        when(applicationFormRepository.findByApplicationId(101L)).thenReturn(Optional.of(doc));
        when(applicationRepository.findLatestApplicationNoByPrefix(any())).thenReturn(Optional.empty());
        when(applicationRepository.existsByApplicationNo(any())).thenReturn(false);

        assertDoesNotThrow(() -> applicationService.submitDraftApplication(101L, maker));

        verify(workflowService).submitDraft(draft, maker);
        verify(applicationRepository).save(draft);
    }

    @Test
    @DisplayName("getApplicationById sets documentAvailable=true when application form PDF exists on disk")
    void testGetApplicationByIdSetsDocumentAvailableWhenFileExists(@org.junit.jupiter.api.io.TempDir java.nio.file.Path tempDir) throws Exception {
        java.nio.file.Path pdfFile = tempDir.resolve("UBPOS-261201-1.pdf");
        java.nio.file.Files.writeString(pdfFile, "%PDF-1.4\n");

        Application app = buildCompleteDraftApplication();
        app.setApplicationNo("UBPOS-261201-1");
        app.setStatus(ApplicationStatus.SUBMITTED);
        ApplicationFormDocument doc = ApplicationFormDocument.builder()
                .id(1L)
                .application(app)
                .filePath(pdfFile.toString())
                .build();

        when(applicationRepository.findById(101L)).thenReturn(Optional.of(app));
        when(applicationFormRepository.findByApplicationId(101L)).thenReturn(Optional.of(doc));

        var dto = applicationService.getApplicationById(101L, maker);

        assertTrue(dto.isDocumentAvailable());
        org.junit.jupiter.api.Assertions.assertEquals("UBPOS-261201-1.pdf", dto.getApplicationFormFileName());
    }

    @Test
    @DisplayName("getApplicationById keeps documentAvailable=false when application form PDF is missing")
    void testGetApplicationByIdDocumentNotAvailableWhenMissing() {
        Application app = buildCompleteDraftApplication();

        when(applicationRepository.findById(101L)).thenReturn(Optional.of(app));
        when(applicationFormRepository.findByApplicationId(101L)).thenReturn(Optional.empty());

        var dto = applicationService.getApplicationById(101L, maker);

        org.junit.jupiter.api.Assertions.assertFalse(dto.isDocumentAvailable());
    }
}
