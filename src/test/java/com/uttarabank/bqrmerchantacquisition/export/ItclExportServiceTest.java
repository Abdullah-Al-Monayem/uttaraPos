package com.uttarabank.bqrmerchantacquisition.export;

import com.uttarabank.bqrmerchantacquisition.application.repository.ApplicationRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.BusinessTypeRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.PaymentModeRepository;
import com.uttarabank.bqrmerchantacquisition.application.repository.TerminalTypeRepository;
import com.uttarabank.bqrmerchantacquisition.application.workflow.ApplicationWorkflowService;
import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.ApplicationStatus;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.application.TerminalStatus;
import com.uttarabank.bqrmerchantacquisition.export.domain.ItclExportBatch;
import com.uttarabank.bqrmerchantacquisition.export.domain.ItclExportBatchItem;
import com.uttarabank.bqrmerchantacquisition.export.repository.ItclExportBatchRepository;
import com.uttarabank.bqrmerchantacquisition.export.service.ItclExportServiceImpl;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItclExportServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private BusinessTypeRepository businessTypeRepository;

    @Mock
    private PaymentModeRepository paymentModeRepository;

    @Mock
    private TerminalTypeRepository terminalTypeRepository;

    @Mock
    private ItclExportBatchRepository itclExportBatchRepository;

    @Mock
    private ApplicationWorkflowService workflowService;

    @Mock
    private AuditService auditService;

    @Mock
    private org.thymeleaf.TemplateEngine templateEngine;

    @Mock
    private com.uttarabank.bqrmerchantacquisition.application.repository.BqrApplicationStatusHistoryRepository statusHistoryRepository;

    @InjectMocks
    private ItclExportServiceImpl itclExportService;

    @Test
    @DisplayName("1. Verify sequential MERCHANT_ID (1,2,3,4,5) and Text formatting for columns 37 & 38")
    void testSequentialMerchantIdAndTextLimits() throws Exception {
        ItclExportBatch batch = ItclExportBatch.builder()
                .id(100L)
                .fileId("QR2026090701")
                .exportDate(LocalDate.now())
                .sequenceNo(1)
                .status("PROCESSING")
                .build();

        List<ItclExportBatchItem> items = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Application app = Application.builder()
                    .id((long) i)
                    .applicationNo("BQR_20260907_0" + i)
                    .merchantName("Merchant " + i)
                    .ownerName("Owner " + i)
                    .contactNo("0171100000" + i)
                    .dailyLimit(new BigDecimal("500000"))
                    .monthlyLimit(new BigDecimal("10000000"))
                    .status(ApplicationStatus.APPROVED)
                    .terminals(new ArrayList<>())
                    .build();

            Terminal term = Terminal.builder()
                    .id((long) (i * 10))
                    .terminalName("POS-" + i)
                    .terminalMobileNo("0171100000" + i)
                    .status(TerminalStatus.APPROVED)
                    .application(app)
                    .build();
            app.getTerminals().add(term);

            items.add(ItclExportBatchItem.builder()
                    .id((long) i)
                    .batch(batch)
                    .application(app)
                    .terminal(term)
                    .build());
        }
        batch.setItems(items);

        when(itclExportBatchRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(batch));

        ByteArrayInputStream in = itclExportService.downloadBatchExcel(100L);
        assertNotNull(in);

        try (Workbook workbook = new XSSFWorkbook(in)) {
            Sheet sheet = workbook.getSheet("ITCL_BQR_Acquisition");
            assertNotNull(sheet);

            // Row 0 is Header, rows 1..5 are data
            assertEquals(5, sheet.getLastRowNum());

            for (int r = 1; r <= 5; r++) {
                Row row = sheet.getRow(r);
                assertNotNull(row);

                // Col 0: File ID
                assertEquals("QR2026090701", row.getCell(0).getStringCellValue());

                // Col 1: MERCHANT_ID should be sequential integer 1, 2, 3, 4, 5
                Cell merchantIdCell = row.getCell(1);
                assertEquals(CellType.NUMERIC, merchantIdCell.getCellType());
                assertEquals(r, (int) merchantIdCell.getNumericCellValue());

                // Col 11 (DAILY_LIMIT) & Col 12 (MONTHLY_LIMIT) are numeric
                assertEquals(CellType.NUMERIC, row.getCell(11).getCellType());
                assertEquals(500000.0, row.getCell(11).getNumericCellValue());
                assertEquals(CellType.NUMERIC, row.getCell(12).getCellType());
                assertEquals(10000000.0, row.getCell(12).getNumericCellValue());

                // Col 37 (T_DAILY_LIMIT) & Col 38 (T_MONTHLY_LIMIT) must be String/Text cell type
                Cell tDailyLimitCell = row.getCell(37);
                assertEquals(CellType.STRING, tDailyLimitCell.getCellType());
                assertEquals("500000", tDailyLimitCell.getStringCellValue());

                Cell tMonthlyLimitCell = row.getCell(38);
                assertEquals(CellType.STRING, tMonthlyLimitCell.getCellType());
                assertEquals("10000000", tMonthlyLimitCell.getStringCellValue());
            }
        }
    }

    @Test
    @DisplayName("2. Single application batch starts MERCHANT_ID with 1")
    void testSingleApplicationBatchMerchantIdIsOne() throws Exception {
        ItclExportBatch batch = ItclExportBatch.builder()
                .id(200L)
                .fileId("QR2026090702")
                .exportDate(LocalDate.now())
                .sequenceNo(2)
                .status("PROCESSING")
                .build();

        Application app = Application.builder()
                .id(1L)
                .applicationNo("BQR_20260907_99")
                .merchantName("Solo Merchant")
                .dailyLimit(new BigDecimal("250000"))
                .monthlyLimit(new BigDecimal("5000000"))
                .status(ApplicationStatus.APPROVED)
                .terminals(new ArrayList<>())
                .build();

        Terminal term = Terminal.builder()
                .id(10L)
                .terminalName("POS-01")
                .status(TerminalStatus.APPROVED)
                .application(app)
                .build();
        app.getTerminals().add(term);

        List<ItclExportBatchItem> items = List.of(ItclExportBatchItem.builder()
                .id(1L)
                .batch(batch)
                .application(app)
                .terminal(term)
                .build());
        batch.setItems(items);

        when(itclExportBatchRepository.findByIdWithDetails(200L)).thenReturn(Optional.of(batch));

        ByteArrayInputStream in = itclExportService.downloadBatchExcel(200L);
        assertNotNull(in);

        try (Workbook workbook = new XSSFWorkbook(in)) {
            Sheet sheet = workbook.getSheet("ITCL_BQR_Acquisition");
            Row row = sheet.getRow(1);
            assertNotNull(row);

            Cell merchantIdCell = row.getCell(1);
            assertEquals(1, (int) merchantIdCell.getNumericCellValue());
            assertEquals("250000", row.getCell(37).getStringCellValue());
            assertEquals("5000000", row.getCell(38).getStringCellValue());
        }
    }

    @Test
    @DisplayName("3. Verify ITCL configuration form DTO mapping with full merchant and terminal details")
    void testItclConfigurationFormDataMapping() {
        Application app = Application.builder()
                .id(55L)
                .applicationNo("BQR-20261108-0055")
                .merchantName("Uttara Mega Store")
                .outletName("Uttara Mega Store Outlet 1")
                .outletAddress("House 10, Road 5, Uttara")
                .district("Dhaka")
                .postalCode("1230")
                .contactNo("01711000000")
                .email("store@example.com")
                .ownerName("Al-Amin Hossain")
                .merchantCategoryCode("5411")
                .settlementAccount("1234567890123")
                .accountName("Uttara Mega Store")
                .status(ApplicationStatus.APPROVED)
                .onUsMdrAccount(new BigDecimal("1.5000"))
                .terminals(new ArrayList<>())
                .build();

        Terminal term = Terminal.builder()
                .id(1L)
                .terminalName("POS-01")
                .location("House 10, Road 5, Uttara")
                .status(TerminalStatus.APPROVED)
                .mcc("5411")
                .application(app)
                .build();
        app.getTerminals().add(term);

        when(applicationRepository.findById(55L)).thenReturn(Optional.of(app));

        var dto = itclExportService.getItclConfigurationFormData(55L);

        assertNotNull(dto);
        assertEquals("Uttara Bank PLC", dto.getBankName());
        assertEquals("Uttara Mega Store", dto.getMerchantName());
        assertEquals("House 10, Road 5, Uttara", dto.getMerchantAddress());
        assertEquals("Dhaka", dto.getCity());
        assertEquals("1230", dto.getPostalCode());
        assertEquals("01711000000", dto.getTelephoneMobile());
        assertEquals("store@example.com", dto.getEmail());
        assertEquals("Al-Amin Hossain", dto.getOwnerName());
        assertEquals("5411", dto.getMccCode());
        assertEquals("1.5", dto.getMdrPercent());
        assertTrue(dto.isTerminalTypeBdt());
        assertTrue(dto.isNetworkOnus());
        assertTrue(dto.isNetworkQcash());
        assertTrue(dto.isNetworkVisa());
        assertTrue(dto.isNetworkMc());
        assertTrue(dto.isCapContactless());
        assertTrue(dto.isPinAndWithoutPin());
        assertEquals("WIZAR", dto.getTerminalBrand());
    }
}
