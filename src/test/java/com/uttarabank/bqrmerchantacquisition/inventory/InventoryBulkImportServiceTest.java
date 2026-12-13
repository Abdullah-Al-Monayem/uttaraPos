package com.uttarabank.bqrmerchantacquisition.inventory;

import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachine;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachineStatus;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCard;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCardStatus;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.PosMachineBulkPreviewResponseDto;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.SimCardBulkPreviewResponseDto;
import com.uttarabank.bqrmerchantacquisition.inventory.repository.PosMachineRepository;
import com.uttarabank.bqrmerchantacquisition.inventory.repository.SimCardRepository;
import com.uttarabank.bqrmerchantacquisition.inventory.service.InventoryBulkImportService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryBulkImportServiceTest {

    @Mock
    private PosMachineRepository posMachineRepository;
    @Mock
    private SimCardRepository simCardRepository;
    @Mock
    private AuditService auditService;

    private InventoryBulkImportService bulkImportService;

    @BeforeEach
    void setUp() {
        bulkImportService = new InventoryBulkImportService(posMachineRepository, simCardRepository, auditService);
    }

    @Test
    void machineCsvPreviewAndConfirmHandlesNewModifiedDuplicateAndInvalidRows() {
        PosMachine existing = PosMachine.builder()
                .id(10L)
                .serialNumber("SN-EXIST-1")
                .modelName("A920")
                .brand("PAX")
                .posType("ANDROID_POS")
                .status(PosMachineStatus.IN_STOCK)
                .remarks("Old note")
                .build();
        when(posMachineRepository.findAll()).thenReturn(List.of(existing));

        String csv = "\uFEFFserial_number,model_name,brand,pos_type,status,remarks\n"
                + "SN-NEW-100,A920 Pro,PAX,Android Smart POS,IN_STOCK,\"Batch 1, Dhaka\"\n"
                + "SN-EXIST-1,A920 Pro,PAX,ANDROID_POS,IN_STOCK,Updated note\n"
                + "SN-NEW-100,DuplicateRow,PAX,ANDROID_POS,IN_STOCK,\n"
                + ",MissingSerial,PAX,ANDROID_POS,,\n"
                + "SN-BAD-TYPE,Move5000,Ingenico,UNKNOWN_TYPE,,\n";

        MockMultipartFile file = new MockMultipartFile(
                "file", "machines.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));

        PosMachineBulkPreviewResponseDto preview = bulkImportService.previewMachineBulkImport(file);

        assertThat(preview.isSuccess()).isTrue();
        assertThat(preview.getTotalRows()).isEqualTo(5);
        assertThat(preview.getNewCount()).isEqualTo(1);
        assertThat(preview.getExistingCount()).isEqualTo(1);
        assertThat(preview.getExistingChangedCount()).isEqualTo(1);
        assertThat(preview.getInvalidCount()).isEqualTo(3);

        assertThat(preview.getItems().get(0).getRowStatus()).isEqualTo("NEW");
        assertThat(preview.getItems().get(0).getPosType()).isEqualTo("ANDROID_POS");
        assertThat(preview.getItems().get(0).getRemarks()).isEqualTo("Batch 1, Dhaka");
        assertThat(preview.getItems().get(1).getRowStatus()).isEqualTo("EXISTS_IN_DB");
        assertThat(preview.getItems().get(1).isHasChanges()).isTrue();
        assertThat(preview.getItems().get(2).getRowStatus()).isEqualTo("DUPLICATE_IN_FILE");
        assertThat(preview.getItems().get(3).getRowStatus()).isEqualTo("INVALID");
        assertThat(preview.getItems().get(4).getRowStatus()).isEqualTo("INVALID");

        when(posMachineRepository.findBySerialNumber("SN-NEW-100")).thenReturn(Optional.empty());
        when(posMachineRepository.findBySerialNumber("SN-EXIST-1")).thenReturn(Optional.of(existing));

        Map<String, Object> result = bulkImportService.confirmMachineBulkImport(preview.getItems(), true, "posadmin");

        assertThat(result.get("importedCount")).isEqualTo(1);
        assertThat(result.get("updatedCount")).isEqualTo(1);
        verify(posMachineRepository, times(2)).save(any(PosMachine.class));
        verify(auditService).log(eq("posadmin"), eq("POS_MACHINE_BULK_IMPORT"), eq("PosMachine"), eq("BULK"), any());
    }

    @Test
    void machineSampleXlsxRoundTripParsesAllRowsAsNew() {
        when(posMachineRepository.findAll()).thenReturn(List.of());
        byte[] xlsxBytes = bulkImportService.generateMachineSampleTemplate("xlsx");

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "Sample_POS_Machine_Import.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                xlsxBytes);

        PosMachineBulkPreviewResponseDto preview = bulkImportService.previewMachineBulkImport(file);

        assertThat(preview.getTotalRows()).isEqualTo(3);
        assertThat(preview.getNewCount()).isEqualTo(3);
        assertThat(preview.getInvalidCount()).isEqualTo(0);
    }

    @Test
    void simCsvAndXlsxPreviewNormalizesAndDetectsDuplicatesAndPreservesAllocated() throws Exception {
        SimCard allocatedSim = SimCard.builder()
                .id(5L)
                .mobileNumber("01711000099")
                .iccid("8988010000000000099")
                .operator("GRAMEENPHONE")
                .status(SimCardStatus.ALLOCATED)
                .remarks("Old")
                .build();
        when(simCardRepository.findAll()).thenReturn(List.of(allocatedSim));

        String csv = "mobile_number,iccid,operator,status,remarks\n"
                + "1711000001,8988010000000000001,GP,IN_STOCK,Excel stripped zero\n"
                + "01711000099,8988010000000000099,GRAMEENPHONE,SUSPENDED,Updated note\n"
                + "01911000002,8988010000000000001,BL,,Dup ICCID\n"
                + "12345,8988010000000000003,ROBI,,Bad mobile\n";

        MockMultipartFile csvFile = new MockMultipartFile(
                "file", "sims.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));

        SimCardBulkPreviewResponseDto preview = bulkImportService.previewSimBulkImport(csvFile);

        assertThat(preview.getTotalRows()).isEqualTo(4);
        assertThat(preview.getNewCount()).isEqualTo(1);
        assertThat(preview.getExistingCount()).isEqualTo(1);
        assertThat(preview.getInvalidCount()).isEqualTo(2);
        assertThat(preview.getItems().get(0).getMobileNumber()).isEqualTo("01711000001");
        assertThat(preview.getItems().get(0).getOperator()).isEqualTo("GRAMEENPHONE");
        assertThat(preview.getItems().get(2).getRowStatus()).isEqualTo("DUPLICATE_IN_FILE");
        assertThat(preview.getItems().get(3).getRowStatus()).isEqualTo("INVALID");

        when(simCardRepository.findByMobileNumber("01711000001")).thenReturn(Optional.empty());
        when(simCardRepository.findByIccid("8988010000000000001")).thenReturn(Optional.empty());
        when(simCardRepository.findByMobileNumber("01711000099")).thenReturn(Optional.of(allocatedSim));
        when(simCardRepository.findByIccid("8988010000000000099")).thenReturn(Optional.of(allocatedSim));

        bulkImportService.confirmSimBulkImport(preview.getItems(), true, "posadmin");

        ArgumentCaptor<SimCard> captor = ArgumentCaptor.forClass(SimCard.class);
        verify(simCardRepository, times(2)).save(captor.capture());
        SimCard updatedAllocated = captor.getAllValues().stream()
                .filter(s -> "01711000099".equals(s.getMobileNumber()))
                .findFirst()
                .orElseThrow();
        assertThat(updatedAllocated.getStatus()).isEqualTo(SimCardStatus.ALLOCATED);
        assertThat(updatedAllocated.getRemarks()).isEqualTo("Updated note");

        // Also test custom .xlsx file with numeric cells
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("SIM");
            Row h = sheet.createRow(0);
            h.createCell(0).setCellValue("mobile_number");
            h.createCell(1).setCellValue("iccid");
            h.createCell(2).setCellValue("operator");
            Row r1 = sheet.createRow(1);
            r1.createCell(0).setCellValue("01811223344");
            r1.createCell(1).setCellValue("8988020000000000010");
            r1.createCell(2).setCellValue("ROBI");
            wb.write(out);

            MockMultipartFile xlsxFile = new MockMultipartFile(
                    "file", "sims.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    out.toByteArray());
            SimCardBulkPreviewResponseDto xlsxPreview = bulkImportService.previewSimBulkImport(xlsxFile);
            assertThat(xlsxPreview.getNewCount()).isEqualTo(1);
        }
    }

    @Test
    void rejectsUnsupportedFileExtension() {
        MockMultipartFile txt = new MockMultipartFile("file", "machines.txt", "text/plain", "hello".getBytes());
        assertThatThrownBy(() -> bulkImportService.previewMachineBulkImport(txt))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining(".xlsx, .xls, or .csv");
    }
}
