package com.uttarabank.bqrmerchantacquisition.export;

import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.BqrApplicationStatusHistoryRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.RoleRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.branch.repository.BranchRepository;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.BqrApplicationStatusHistory;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.domain.branch.Branch;
import com.uttarabank.bqrmerchantacquisition.domain.role.Role;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.export.service.ItclExportService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Disabled("Export template removed in commit 0862e99")
class ItclFormPdfGenerationTest {

    @Autowired
    private ItclExportService itclExportService;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private BqrApplicationStatusHistoryRepository statusHistoryRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Test
    @DisplayName("Verify 4-page ITCL Configuration Form PDF generation and text layout")
    void testItclPdfGenerationFullFourPages() throws Exception {
        Role defaultRole = roleRepository.findAll().stream().findFirst().orElseGet(() ->
                roleRepository.save(Role.builder().name("ROLE_BRANCH_MAKER").build()));

        Branch branch = branchRepository.save(Branch.builder()
                .branchCode("0127")
                .branchName("Uttara Branch")
                .status(true)
                .build());

        User maker = userRepository.save(User.builder()
                .employeeId("M001")
                .fullName("Kamal Maker")
                .password("pass")
                .role(defaultRole)
                .branch(branch)
                .build());

        User checker = userRepository.save(User.builder()
                .employeeId("C001")
                .fullName("Rahim Checker")
                .password("pass")
                .role(defaultRole)
                .branch(branch)
                .build());

        User approver = userRepository.save(User.builder()
                .employeeId("A001")
                .fullName("Nazmul Admin")
                .password("pass")
                .role(defaultRole)
                .build());

        Application app = Application.builder()
                .applicationNo("BQR-20261108-9999")
                .agreementDate(LocalDate.of(2026, 11, 8))
                .branch(branch)
                .createdBy(maker)
                .merchantName("Uttara Smart Electronics Ltd")
                .outletName("Uttara Smart Outlet - Sector 3")
                .outletAddress("Plot 12, Sector 3, Uttara")
                .contactAddress("Plot 12, Sector 3, Uttara")
                .companyAddress("Plot 12, Sector 3, Uttara")
                .district("Dhaka")
                .postalCode("1230")
                .contactNo("01712345678")
                .email("smart@uttara.com")
                .ownerName("Enamul Haque")
                .contactPersonName("Jamil Ahmed")
                .contactPersonPhone("01812345678")
                .businessType("Private Limited Company")
                .merchantCategoryCode("5732")
                .settlementAccount("0127123456789")
                .accountName("Uttara Smart Electronics Ltd")
                .paymentMethod("Real-Time")
                .routingNo("240270123")
                .bankBranch("Uttara Branch")
                .onUsMdrAccount(new BigDecimal("1.2500"))
                .onUsMdrCredit(new BigDecimal("1.5000"))
                .otherMdrAccount(new BigDecimal("1.7500"))
                .otherMdrCredit(new BigDecimal("2.0000"))
                .dailyLimit(new BigDecimal("500000.00"))
                .monthlyLimit(new BigDecimal("10000000.00"))
                .status(ApplicationStatus.APPROVED)
                .terminals(new ArrayList<>())
                .build();

        Terminal terminal = Terminal.builder()
                .terminalName("POS-01")
                .location("Sector 3 Outlet")
                .mcc("5732")
                .status(TerminalStatus.APPROVED)
                .application(app)
                .build();
        app.getTerminals().add(terminal);

        app = applicationRepository.save(app);

        // Record branch authorization history
        BqrApplicationStatusHistory authHistory = BqrApplicationStatusHistory.builder()
                .application(app)
                .fromStatus("SUBMITTED")
                .toStatus("AUTHORIZED_BY_BRANCH")
                .action("AUTHORIZE_BRANCH")
                .remarks("Branch Checker Authorized")
                .changedBy(checker)
                .changedAt(LocalDateTime.of(2026, 11, 8, 11, 30))
                .build();
        statusHistoryRepository.save(authHistory);

        // Record CD approval history
        BqrApplicationStatusHistory approveHistory = BqrApplicationStatusHistory.builder()
                .application(app)
                .fromStatus("AUTHORIZED_BY_BRANCH")
                .toStatus("APPROVED")
                .action("APPROVE")
                .remarks("Card Division Approved")
                .changedBy(approver)
                .changedAt(LocalDateTime.of(2026, 11, 8, 14, 45))
                .build();
        statusHistoryRepository.save(approveHistory);

        // Generate PDF
        ByteArrayInputStream pdfStream = itclExportService.generateItclConfigurationFormPdf(app.getId());
        assertNotNull(pdfStream, "PDF output stream should not be null");

        byte[] pdfBytes = pdfStream.readAllBytes();
        assertTrue(pdfBytes.length > 5000, "PDF should contain valid rendered content");

        // Verify with PDFBox
        try (PDDocument doc = PDDocument.load(new ByteArrayInputStream(pdfBytes))) {
            assertEquals(4, doc.getNumberOfPages(), "ITCL POS Configuration Form must have exactly 4 pages");

            PDFTextStripper stripper = new PDFTextStripper();

            // Page 1
            stripper.setStartPage(1);
            stripper.setEndPage(1);
            String p1Text = stripper.getText(doc);
            assertTrue(p1Text.contains("MERCHANT INFORMATION:POS ACQUIRING"));
            assertTrue(p1Text.contains("1. Merchant Information:"));
            assertTrue(p1Text.contains("Uttara Bank PLC"));
            assertTrue(p1Text.contains("Uttara Smart Electronics Ltd"));
            assertTrue(p1Text.contains("2. Terminal Information:"));
            assertTrue(p1Text.contains("5732"));
            assertTrue(p1Text.contains("WIZAR"));

            // Page 2
            stripper.setStartPage(2);
            stripper.setEndPage(2);
            String p2Text = stripper.getText(doc);
            assertTrue(p2Text.contains("3. Network Access:"));
            assertTrue(p2Text.contains("ONUS"));
            assertTrue(p2Text.contains("Q-CASH"));
            assertTrue(p2Text.contains("VISA"));
            assertTrue(p2Text.contains("MC"));
            assertTrue(p2Text.contains("NPSB"));
            assertTrue(p2Text.contains("4. Terminal Capability:"));
            assertTrue(p2Text.contains("Magnetic Stripe"));
            assertTrue(p2Text.contains("Chip Reader"));
            assertTrue(p2Text.contains("Contactless"));
            assertTrue(p2Text.contains("5. PIN Capability:"));
            assertTrue(p2Text.contains("6. Deployment Date:"));

            // Page 3
            stripper.setStartPage(3);
            stripper.setEndPage(3);
            String p3Text = stripper.getText(doc);
            assertTrue(p3Text.contains("Parameter Authorization by:"));
            assertTrue(p3Text.contains("For Bank Use:"));
            assertTrue(p3Text.contains("Rahim Checker"));
            assertTrue(p3Text.contains("Nazmul Admin"));

            // Page 4
            stripper.setStartPage(4);
            stripper.setEndPage(4);
            String p4Text = stripper.getText(doc);
            assertTrue(p4Text.contains("For Technology Internal Use:"));
            assertTrue(p4Text.contains("Manager"));
            assertTrue(p4Text.contains("Chief Technology Officer"));
            assertTrue(p4Text.contains("Implementation Date:"));
        }
    }
}
