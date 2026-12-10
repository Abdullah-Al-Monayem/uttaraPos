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
import com.uttarabank.bqrmerchantacquisition.application.service.PosAcknowledgementSlipPdfService;
import com.uttarabank.bqrmerchantacquisition.application.workflow.ApplicationWorkflowService;
import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachine;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachineStatus;
import com.uttarabank.bqrmerchantacquisition.domain.location.DistrictRepository;
import com.uttarabank.bqrmerchantacquisition.domain.role.Permission;
import com.uttarabank.bqrmerchantacquisition.domain.role.Role;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.inventory.repository.PosMachineRepository;
import com.uttarabank.bqrmerchantacquisition.inventory.repository.SimCardRepository;
import com.uttarabank.bqrmerchantacquisition.inventory.service.InventoryService;
import com.uttarabank.bqrmerchantacquisition.posterminal.service.PosTerminalService;
import com.uttarabank.bqrmerchantacquisition.system.service.SystemConfigurationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PosAcknowledgementSlipWorkflowTest {

    @Mock
    private PosMachineRepository posMachineRepository;
    @Mock
    private SimCardRepository simCardRepository;
    @Mock
    private TerminalRepository terminalRepository;
    @Mock
    private ApplicationRepository applicationRepository;
    @Mock
    private BqrApplicationStatusHistoryRepository historyRepository;
    @Mock
    private AuditService auditService;

    private ApplicationWorkflowService workflowService;
    private InventoryService inventoryService;
    private PosTerminalService posTerminalService;
    private ApplicationServiceImpl applicationService;

    private Branch branch;
    private User maker;

    @BeforeEach
    void setUp() {
        workflowService = new ApplicationWorkflowService(historyRepository, auditService);
        inventoryService = new InventoryService(
                posMachineRepository,
                simCardRepository,
                terminalRepository,
                applicationRepository,
                workflowService
        );
        posTerminalService = new PosTerminalService(
                terminalRepository,
                applicationRepository,
                workflowService,
                auditService
        );
        applicationService = new ApplicationServiceImpl(
                applicationRepository,
                mock(BranchRepository.class),
                mock(DistrictRepository.class),
                new ApplicationMapper(),
                workflowService,
                auditService,
                mock(ApplicationFormRepository.class),
                mock(ApplicationDocumentRepository.class),
                terminalRepository,
                mock(SystemConfigurationService.class),
                mock(BusinessTypeRepository.class),
                mock(TerminalTypeRepository.class),
                mock(PaymentModeRepository.class),
                historyRepository
        );

        branch = new Branch();
        branch.setId(2L);
        branch.setBranchCode("1271");
        branch.setBranchName("Local Office, Motijheel");

        Role makerRole = new Role();
        makerRole.setName("BRANCH_MAKER");
        Permission createPerm = new Permission();
        createPerm.setCode("APP_CREATE");
        makerRole.setPermissions(Set.of(createPerm));
        maker = new User();
        maker.setId(10L);
        maker.setUsername("maker01");
        maker.setFullName("Branch Maker User");
        maker.setRole(makerRole);
        maker.setBranch(branch);
    }

    @Test
    void assignPosDispatchesTerminalToBranch() {
        Application app = Application.builder()
                .id(1L)
                .applicationNo("UBPOS-261202-1")
                .branch(branch)
                .status(ApplicationStatus.APPROVED)
                .terminals(new ArrayList<>())
                .build();
        Terminal terminal = Terminal.builder()
                .id(100L)
                .application(app)
                .terminalName("COUNTER-01")
                .location("DHAKA")
                .mcc("5411")
                .status(TerminalStatus.APPROVED)
                .build();
        app.getTerminals().add(terminal);

        PosMachine machine = PosMachine.builder()
                .id(55L)
                .serialNumber("PAX-SN-9001")
                .brand("PAX")
                .modelName("A920 Pro")
                .status(PosMachineStatus.IN_STOCK)
                .build();

        when(terminalRepository.findById(100L)).thenReturn(Optional.of(terminal));
        when(posMachineRepository.findById(55L)).thenReturn(Optional.of(machine));

        inventoryService.assignPosToTerminal(100L, 55L, "posadmin01");

        assertThat(machine.getStatus()).isEqualTo(PosMachineStatus.ALLOCATED);
        assertThat(terminal.getPosMachine()).isSameAs(machine);
        assertThat(terminal.getStatus()).isEqualTo(TerminalStatus.DISPATCHED);
        assertThat(terminal.getDispatchedBy()).isEqualTo("posadmin01");
        assertThat(terminal.getDispatchedAt()).isNotNull();
        assertThat(app.getStatus()).isEqualTo(ApplicationStatus.DISPATCHED);
        verify(applicationRepository).save(app);
    }

    @Test
    void branchConfirmReceiptTransitionsDispatchedToReceivedByBranch() {
        Application app = Application.builder()
                .id(10L)
                .applicationNo("UBPOS-261202-10")
                .branch(branch)
                .status(ApplicationStatus.DISPATCHED)
                .terminals(new ArrayList<>())
                .build();
        Terminal terminal = Terminal.builder()
                .id(110L)
                .application(app)
                .terminalName("COUNTER-10")
                .location("DHAKA")
                .mcc("5411")
                .status(TerminalStatus.DISPATCHED)
                .build();
        app.getTerminals().add(terminal);

        when(terminalRepository.findById(110L)).thenReturn(Optional.of(terminal));

        posTerminalService.confirmReceipt(110L, "maker01");

        assertThat(terminal.getStatus()).isEqualTo(TerminalStatus.RECEIVED_BY_BRANCH);
        assertThat(terminal.getBranchReceivedBy()).isEqualTo("maker01");
        assertThat(terminal.getBranchReceivedAt()).isNotNull();
        assertThat(app.getStatus()).isEqualTo(ApplicationStatus.RECEIVED_BY_BRANCH);
        verify(terminalRepository).save(terminal);
        verify(applicationRepository).save(app);

        assertThatThrownBy(() -> posTerminalService.confirmReceipt(110L, "maker01"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("RECEIVED_BY_BRANCH");
    }

    @Test
    void uploadAcknowledgmentAndActivateCompletesFourStageLifecycle() throws Exception {
        Application app = Application.builder()
                .id(2L)
                .applicationNo("UBPOS-261202-2")
                .branch(branch)
                .status(ApplicationStatus.RECEIVED_BY_BRANCH)
                .terminals(new ArrayList<>())
                .build();
        PosMachine machine = PosMachine.builder()
                .id(77L)
                .serialNumber("PAX-SN-9002")
                .status(PosMachineStatus.ALLOCATED)
                .build();
        Terminal terminal = Terminal.builder()
                .id(200L)
                .application(app)
                .terminalName("COUNTER-02")
                .location("MOTIJHEEL")
                .mcc("5411")
                .status(TerminalStatus.RECEIVED_BY_BRANCH)
                .posMachine(machine)
                .build();
        app.getTerminals().add(terminal);

        when(terminalRepository.findById(200L)).thenReturn(Optional.of(terminal));

        byte[] pdfBytes = "%PDF-1.4\n%MockSignedSlip\n".getBytes(StandardCharsets.US_ASCII);
        MockMultipartFile slipFile = new MockMultipartFile(
                "acknowledgmentFile", "signed-slip.pdf", "application/pdf", pdfBytes);

        try {
            posTerminalService.uploadAcknowledgment(200L, slipFile, "maker01");

            assertThat(terminal.getStatus()).isEqualTo(TerminalStatus.ACKNOWLEDGMENT_UPLOADED);
            assertThat(app.getStatus()).isEqualTo(ApplicationStatus.ACKNOWLEDGMENT_UPLOADED);
            assertThat(terminal.getAcknowledgmentFilePath()).isNotBlank();
            assertThat(terminal.getAcknowledgmentUploadedBy()).isEqualTo("maker01");
            assertThat(terminal.getAcknowledgmentUploadedAt()).isNotNull();

            posTerminalService.activateTerminal(200L, "posadmin01");

            assertThat(terminal.getStatus()).isEqualTo(TerminalStatus.QR_CODE_DOWNLOADED);
            assertThat(app.getStatus()).isEqualTo(ApplicationStatus.QR_CODE_DOWNLOADED);
            assertThat(terminal.getActivatedBy()).isEqualTo("posadmin01");
            assertThat(terminal.getActivatedAt()).isNotNull();
            verify(applicationRepository, org.mockito.Mockito.times(2)).save(app);
        } finally {
            if (terminal.getAcknowledgmentFilePath() != null) {
                Files.deleteIfExists(Path.of(terminal.getAcknowledgmentFilePath()));
            }
        }
    }

    @Test
    void uploadAcknowledgmentRejectsUnsupportedFileExtension() {
        MockMultipartFile invalidFile = new MockMultipartFile(
                "acknowledgmentFile", "malware.exe", "application/octet-stream", "MZ".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> posTerminalService.uploadAcknowledgment(300L, invalidFile, "maker01"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("PDF, JPG, or PNG");
    }

    @Test
    void printableAcknowledgementSlipPdfGeneratesValidPdf() throws Exception {
        Application app = Application.builder()
                .id(4L)
                .applicationNo("UBPOS-261202-4")
                .branch(branch)
                .merchantName("TEST MERCHANT LTD")
                .outletName("TEST OUTLET")
                .outletAddress("120 Motijheel, Dhaka")
                .ownerName("MD. KARIM")
                .contactNo("01711000001")
                .settlementAccount("127112100000001")
                .status(ApplicationStatus.DISPATCHED)
                .terminals(new ArrayList<>())
                .build();
        PosMachine machine = PosMachine.builder()
                .id(99L)
                .serialNumber("PAX-999")
                .brand("PAX")
                .modelName("A920")
                .posType("Android POS")
                .build();
        Terminal terminal = Terminal.builder()
                .id(400L)
                .application(app)
                .terminalName("COUNTER-04")
                .location("MOTIJHEEL")
                .terminalMobileNo("01711000002")
                .mcc("5411")
                .status(TerminalStatus.DISPATCHED)
                .posMachine(machine)
                .build();
        app.getTerminals().add(terminal);

        when(applicationRepository.findById(4L)).thenReturn(Optional.of(app));

        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);

        PosAcknowledgementSlipPdfService pdfService = new PosAcknowledgementSlipPdfService(applicationService, engine);
        byte[] out = pdfService.generateAcknowledgementSlipPdf(4L, 400L, maker).readAllBytes();

        assertThat(new String(out, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");
        assertThat(out.length).isGreaterThan(1500);

        try (org.apache.pdfbox.pdmodel.PDDocument pdfDoc = org.apache.pdfbox.pdmodel.PDDocument.load(out)) {
            assertThat(pdfDoc.getNumberOfPages()).isEqualTo(1);
            String extracted = new org.apache.pdfbox.text.PDFTextStripper().getText(pdfDoc);
            assertThat(extracted).contains("UTTARA BANK PLC.");
            assertThat(extracted).contains("TEST MERCHANT LTD");
            assertThat(extracted).contains("PAX-999");
            assertThat(extracted).contains("127112100000001");
            assertThat(extracted).contains("Help Desk Contact No: 01991144048, +88029578345");
            assertThat(extracted).contains("Acknowledgement Receipt.");
            assertThat(extracted).contains("Card Department, ICT Division");
            assertThat(extracted).contains("Signature of Branch Manager");
        }
    }
}
