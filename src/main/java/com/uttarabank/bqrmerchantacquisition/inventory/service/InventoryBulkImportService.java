package com.uttarabank.bqrmerchantacquisition.inventory.service;

import com.uttarabank.bqrmerchantacquisition.audit.service.AuditService;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachine;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachineStatus;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCard;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCardStatus;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.PosMachineBulkItemDto;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.PosMachineBulkPreviewResponseDto;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.SimCardBulkItemDto;
import com.uttarabank.bqrmerchantacquisition.inventory.dto.SimCardBulkPreviewResponseDto;
import com.uttarabank.bqrmerchantacquisition.inventory.repository.PosMachineRepository;
import com.uttarabank.bqrmerchantacquisition.inventory.repository.SimCardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryBulkImportService {

    private static final Pattern BD_MOBILE_PATTERN = Pattern.compile("^(01[3-9]\\d{8})$");

    private final PosMachineRepository posMachineRepository;
    private final SimCardRepository simCardRepository;
    private final AuditService auditService;

    private record ParsedRow(int rowIndex, List<String> cells) {}

    // =========================================================================
    // POS MACHINE BULK IMPORT
    // =========================================================================

    @Transactional(readOnly = true)
    public PosMachineBulkPreviewResponseDto previewMachineBulkImport(MultipartFile file) {
        List<ParsedRow> rows = parseUploadedFile(file);

        int headerRowIdx = -1;
        int serialCol = -1;
        int modelCol = -1;
        int brandCol = -1;
        int posTypeCol = -1;
        int statusCol = -1;
        int remarksCol = -1;

        int maxScan = Math.min(rows.size(), 15);
        for (int i = 0; i < maxScan; i++) {
            List<String> cells = rows.get(i).cells();
            int tmpSerial = -1, tmpModel = -1, tmpBrand = -1, tmpType = -1, tmpStatus = -1, tmpRemarks = -1;

            for (int c = 0; c < cells.size(); c++) {
                String h = normalizeHeader(cells.get(c));
                if (h.isEmpty()) continue;

                if (h.equals("serialnumber") || h.equals("serialno") || h.equals("serial") || h.equals("posserial") || h.equals("posserialnumber") || h.equals("sn")) {
                    if (tmpSerial == -1) tmpSerial = c;
                } else if (h.equals("modelname") || h.equals("model") || h.equals("posmodel")) {
                    if (tmpModel == -1) tmpModel = c;
                } else if (h.equals("brand") || h.equals("manufacturer") || h.equals("make")) {
                    if (tmpBrand == -1) tmpBrand = c;
                } else if (h.equals("postype") || h.equals("type") || h.equals("devicetype") || h.equals("machinetype")) {
                    if (tmpType == -1) tmpType = c;
                } else if (h.equals("status") || h.equals("machinestatus")) {
                    if (tmpStatus == -1) tmpStatus = c;
                } else if (h.equals("remarks") || h.equals("remark") || h.equals("note") || h.equals("notes")) {
                    if (tmpRemarks == -1) tmpRemarks = c;
                }
            }

            if (tmpSerial != -1 && tmpModel != -1) {
                headerRowIdx = i;
                serialCol = tmpSerial;
                modelCol = tmpModel;
                brandCol = tmpBrand;
                posTypeCol = tmpType;
                statusCol = tmpStatus;
                remarksCol = tmpRemarks;
                break;
            }
        }

        if (headerRowIdx == -1) {
            throw new BusinessException("Could not detect required columns ('serial_number' and 'model_name'). Please download and use the sample template.");
        }

        Map<String, PosMachine> existingMap = new HashMap<>();
        for (PosMachine pm : posMachineRepository.findAll()) {
            if (pm.getSerialNumber() != null) {
                existingMap.put(pm.getSerialNumber().trim().toLowerCase(Locale.ROOT), pm);
            }
        }

        Set<String> seenSerials = new HashSet<>();
        List<PosMachineBulkItemDto> items = new ArrayList<>();

        for (int i = headerRowIdx + 1; i < rows.size(); i++) {
            ParsedRow row = rows.get(i);
            String serialNumber = getCell(row.cells(), serialCol);
            String modelName = getCell(row.cells(), modelCol);
            String brand = getCell(row.cells(), brandCol);
            String rawPosType = getCell(row.cells(), posTypeCol);
            String rawStatus = getCell(row.cells(), statusCol);
            String remarks = getCell(row.cells(), remarksCol);

            if (serialNumber.isBlank() && modelName.isBlank() && brand.isBlank() && rawPosType.isBlank() && remarks.isBlank()) {
                continue;
            }

            String normalizedPosType = normalizePosType(rawPosType);
            String normalizedStatus = normalizeMachineStatus(rawStatus);

            PosMachineBulkItemDto item = PosMachineBulkItemDto.builder()
                    .rowIndex(row.rowIndex())
                    .serialNumber(serialNumber)
                    .modelName(modelName)
                    .brand(brand)
                    .posType(normalizedPosType != null ? normalizedPosType : rawPosType)
                    .status(normalizedStatus != null ? normalizedStatus : (rawStatus.isBlank() ? PosMachineStatus.IN_STOCK.name() : rawStatus))
                    .remarks(remarks)
                    .build();

            String validationError = validateMachineRow(serialNumber, modelName, brand, rawPosType, normalizedPosType, rawStatus, normalizedStatus, remarks);
            String serialKey = serialNumber.toLowerCase(Locale.ROOT);

            if (validationError != null) {
                item.setRowStatus("INVALID");
                item.setMessage(validationError);
            } else if (seenSerials.contains(serialKey)) {
                item.setRowStatus("DUPLICATE_IN_FILE");
                item.setMessage("Duplicate serial number in this upload file");
            } else if (existingMap.containsKey(serialKey)) {
                PosMachine existing = existingMap.get(serialKey);
                item.setRowStatus("EXISTS_IN_DB");
                item.setExistingModelName(safeTrim(existing.getModelName()));
                item.setExistingBrand(safeTrim(existing.getBrand()));
                item.setExistingPosType(safeTrim(existing.getPosType()));
                item.setExistingStatus(existing.getStatus() != null ? existing.getStatus().name() : "");
                item.setExistingRemarks(safeTrim(existing.getRemarks()));

                List<String> diffs = new ArrayList<>();
                if (!Objects.equals(modelName, safeTrim(existing.getModelName()))) {
                    diffs.add("Model");
                }
                if (!Objects.equals(brand, safeTrim(existing.getBrand()))) {
                    diffs.add("Brand");
                }
                if (!Objects.equals(normalizedPosType, safeTrim(existing.getPosType()))) {
                    diffs.add("POS Type");
                }
                if (!Objects.equals(remarks, safeTrim(existing.getRemarks()))) {
                    diffs.add("Remarks");
                }
                boolean statusDiff = !rawStatus.isBlank()
                        && existing.getStatus() != PosMachineStatus.ALLOCATED
                        && !Objects.equals(normalizedStatus, existing.getStatus().name());
                if (statusDiff) {
                    diffs.add("Status");
                }

                if (!diffs.isEmpty()) {
                    item.setHasChanges(true);
                    String note = "Exists with changes (" + String.join(", ", diffs) + ")";
                    if (!rawStatus.isBlank() && existing.getStatus() == PosMachineStatus.ALLOCATED) {
                        note += " — Allocated status preserved";
                    }
                    item.setMessage(note);
                } else {
                    item.setHasChanges(false);
                    item.setMessage("Exists in DB with identical data");
                }
                seenSerials.add(serialKey);
            } else {
                item.setRowStatus("NEW");
                item.setMessage("Ready to import");
                seenSerials.add(serialKey);
            }

            items.add(item);
        }

        if (items.isEmpty()) {
            throw new BusinessException("No data rows found in the uploaded file.");
        }

        int newCount = (int) items.stream().filter(i -> "NEW".equals(i.getRowStatus())).count();
        int existingCount = (int) items.stream().filter(i -> "EXISTS_IN_DB".equals(i.getRowStatus())).count();
        int existingChangedCount = (int) items.stream().filter(i -> "EXISTS_IN_DB".equals(i.getRowStatus()) && i.isHasChanges()).count();
        int existingIdenticalCount = (int) items.stream().filter(i -> "EXISTS_IN_DB".equals(i.getRowStatus()) && !i.isHasChanges()).count();
        int invalidCount = (int) items.stream().filter(i -> "INVALID".equals(i.getRowStatus()) || "DUPLICATE_IN_FILE".equals(i.getRowStatus())).count();

        return PosMachineBulkPreviewResponseDto.builder()
                .success(true)
                .message("File validated successfully")
                .totalRows(items.size())
                .newCount(newCount)
                .existingCount(existingCount)
                .existingChangedCount(existingChangedCount)
                .existingIdenticalCount(existingIdenticalCount)
                .invalidCount(invalidCount)
                .items(items)
                .build();
    }

    @Transactional
    public Map<String, Object> confirmMachineBulkImport(List<PosMachineBulkItemDto> items, boolean overwriteExisting, String username) {
        if (items == null || items.isEmpty()) {
            throw new BusinessException("No POS machine items provided for import.");
        }

        String actor = (username != null && !username.isBlank()) ? username : "SYSTEM";
        int importedCount = 0;
        int updatedCount = 0;
        int skippedCount = 0;
        Set<String> processedSerials = new HashSet<>();

        for (PosMachineBulkItemDto item : items) {
            String serialNumber = safeTrim(item.getSerialNumber());
            String modelName = safeTrim(item.getModelName());
            String brand = safeTrim(item.getBrand());
            String rawPosType = safeTrim(item.getPosType());
            String rawStatus = safeTrim(item.getStatus());
            String remarks = safeTrim(item.getRemarks());

            String normalizedPosType = normalizePosType(rawPosType);
            String normalizedStatus = normalizeMachineStatus(rawStatus);

            if (validateMachineRow(serialNumber, modelName, brand, rawPosType, normalizedPosType, rawStatus, normalizedStatus, remarks) != null) {
                skippedCount++;
                continue;
            }

            String serialKey = serialNumber.toLowerCase(Locale.ROOT);
            if (!processedSerials.add(serialKey)) {
                skippedCount++;
                continue;
            }

            Optional<PosMachine> existingOpt = posMachineRepository.findBySerialNumber(serialNumber);
            if (existingOpt.isEmpty()) {
                PosMachineStatus status = normalizedStatus != null ? PosMachineStatus.valueOf(normalizedStatus) : PosMachineStatus.IN_STOCK;
                PosMachine machine = PosMachine.builder()
                        .serialNumber(serialNumber)
                        .modelName(modelName)
                        .brand(brand.isEmpty() ? null : brand)
                        .posType(normalizedPosType)
                        .status(status)
                        .remarks(remarks.isEmpty() ? null : remarks)
                        .createdBy(actor)
                        .build();
                posMachineRepository.save(machine);
                importedCount++;
            } else if (overwriteExisting) {
                PosMachine existing = existingOpt.get();
                existing.setModelName(modelName);
                existing.setBrand(brand.isEmpty() ? null : brand);
                existing.setPosType(normalizedPosType);
                existing.setRemarks(remarks.isEmpty() ? null : remarks);
                if (normalizedStatus != null && existing.getStatus() != PosMachineStatus.ALLOCATED) {
                    existing.setStatus(PosMachineStatus.valueOf(normalizedStatus));
                }
                existing.setUpdatedBy(actor);
                posMachineRepository.save(existing);
                updatedCount++;
            } else {
                skippedCount++;
            }
        }

        if (importedCount > 0 || updatedCount > 0) {
            auditService.log(actor, "POS_MACHINE_BULK_IMPORT", "PosMachine", "BULK",
                    "Bulk imported " + importedCount + " new POS machine(s) and updated " + updatedCount + " existing POS machine(s)");
        }

        return Map.of(
                "importedCount", importedCount,
                "updatedCount", updatedCount,
                "skippedCount", skippedCount,
                "totalProcessed", importedCount + updatedCount
        );
    }

    public byte[] generateMachineSampleTemplate(String format) {
        String[] headers = {"serial_number", "model_name", "brand", "pos_type", "status", "remarks"};
        String[][] sampleData = {
                {"SN-98234701", "A920 Pro", "PAX", "ANDROID_POS", "IN_STOCK", "Batch Q4-2026"},
                {"SN-98234702", "Move/5000", "Ingenico", "DESKTOP_POS", "IN_STOCK", "Countertop LAN/GPRS"},
                {"SN-98234703", "D180", "PAX", "MPOS", "IN_STOCK", "Bluetooth mPOS"}
        };

        if ("csv".equalsIgnoreCase(format)) {
            return generateCsvBytes(headers, sampleData);
        }
        return generateExcelBytes("POS Machines", headers, sampleData, new int[]{0});
    }

    // =========================================================================
    // SIM CARD BULK IMPORT
    // =========================================================================

    @Transactional(readOnly = true)
    public SimCardBulkPreviewResponseDto previewSimBulkImport(MultipartFile file) {
        List<ParsedRow> rows = parseUploadedFile(file);

        int headerRowIdx = -1;
        int mobileCol = -1;
        int iccidCol = -1;
        int operatorCol = -1;
        int statusCol = -1;
        int remarksCol = -1;

        int maxScan = Math.min(rows.size(), 15);
        for (int i = 0; i < maxScan; i++) {
            List<String> cells = rows.get(i).cells();
            int tmpMobile = -1, tmpIccid = -1, tmpOperator = -1, tmpStatus = -1, tmpRemarks = -1;

            for (int c = 0; c < cells.size(); c++) {
                String h = normalizeHeader(cells.get(c));
                if (h.isEmpty()) continue;

                if (h.equals("mobilenumber") || h.equals("mobileno") || h.equals("mobile") || h.equals("msisdn") || h.equals("phonenumber") || h.equals("phone")) {
                    if (tmpMobile == -1) tmpMobile = c;
                } else if (h.equals("iccid") || h.equals("iccidnumber") || h.equals("iccidno") || h.equals("simserial") || h.equals("simnumber")) {
                    if (tmpIccid == -1) tmpIccid = c;
                } else if (h.equals("operator") || h.equals("telco") || h.equals("carrier") || h.equals("network")) {
                    if (tmpOperator == -1) tmpOperator = c;
                } else if (h.equals("status") || h.equals("simstatus")) {
                    if (tmpStatus == -1) tmpStatus = c;
                } else if (h.equals("remarks") || h.equals("remark") || h.equals("note") || h.equals("notes")) {
                    if (tmpRemarks == -1) tmpRemarks = c;
                }
            }

            if (tmpMobile != -1 && tmpIccid != -1 && tmpOperator != -1) {
                headerRowIdx = i;
                mobileCol = tmpMobile;
                iccidCol = tmpIccid;
                operatorCol = tmpOperator;
                statusCol = tmpStatus;
                remarksCol = tmpRemarks;
                break;
            }
        }

        if (headerRowIdx == -1) {
            throw new BusinessException("Could not detect required columns ('mobile_number', 'iccid', and 'operator'). Please download and use the sample template.");
        }

        Map<String, SimCard> existingByMobile = new HashMap<>();
        Map<String, SimCard> existingByIccid = new HashMap<>();
        for (SimCard sim : simCardRepository.findAll()) {
            if (sim.getMobileNumber() != null) {
                existingByMobile.put(sim.getMobileNumber().trim(), sim);
            }
            if (sim.getIccid() != null) {
                existingByIccid.put(sim.getIccid().trim().toLowerCase(Locale.ROOT), sim);
            }
        }

        Set<String> seenMobiles = new HashSet<>();
        Set<String> seenIccids = new HashSet<>();
        List<SimCardBulkItemDto> items = new ArrayList<>();

        for (int i = headerRowIdx + 1; i < rows.size(); i++) {
            ParsedRow row = rows.get(i);
            String rawMobile = getCell(row.cells(), mobileCol);
            String iccid = getCell(row.cells(), iccidCol).replaceAll("\\s+", "");
            String rawOperator = getCell(row.cells(), operatorCol);
            String rawStatus = getCell(row.cells(), statusCol);
            String remarks = getCell(row.cells(), remarksCol);

            if (rawMobile.isBlank() && iccid.isBlank() && rawOperator.isBlank() && remarks.isBlank()) {
                continue;
            }

            String mobileNumber = normalizeMobileNumber(rawMobile);
            String normalizedOperator = normalizeOperator(rawOperator);
            String normalizedStatus = normalizeSimStatus(rawStatus);

            SimCardBulkItemDto item = SimCardBulkItemDto.builder()
                    .rowIndex(row.rowIndex())
                    .mobileNumber(mobileNumber)
                    .iccid(iccid)
                    .operator(normalizedOperator != null ? normalizedOperator : rawOperator)
                    .status(normalizedStatus != null ? normalizedStatus : (rawStatus.isBlank() ? SimCardStatus.IN_STOCK.name() : rawStatus))
                    .remarks(remarks)
                    .build();

            String validationError = validateSimRow(mobileNumber, iccid, rawOperator, normalizedOperator, rawStatus, normalizedStatus, remarks);
            String iccidKey = iccid.toLowerCase(Locale.ROOT);

            if (validationError != null) {
                item.setRowStatus("INVALID");
                item.setMessage(validationError);
            } else if (seenMobiles.contains(mobileNumber)) {
                item.setRowStatus("DUPLICATE_IN_FILE");
                item.setMessage("Duplicate mobile number in this upload file");
            } else if (seenIccids.contains(iccidKey)) {
                item.setRowStatus("DUPLICATE_IN_FILE");
                item.setMessage("Duplicate ICCID in this upload file");
            } else {
                SimCard matchMobile = existingByMobile.get(mobileNumber);
                SimCard matchIccid = existingByIccid.get(iccidKey);

                if (matchMobile != null && matchIccid != null && !Objects.equals(matchMobile.getId(), matchIccid.getId())) {
                    item.setRowStatus("INVALID");
                    item.setMessage("Conflict: Mobile number and ICCID belong to different existing SIM records in DB");
                } else if (matchMobile != null || matchIccid != null) {
                    SimCard existing = matchMobile != null ? matchMobile : matchIccid;
                    item.setRowStatus("EXISTS_IN_DB");
                    item.setExistingMobileNumber(safeTrim(existing.getMobileNumber()));
                    item.setExistingIccid(safeTrim(existing.getIccid()));
                    item.setExistingOperator(safeTrim(existing.getOperator()));
                    item.setExistingStatus(existing.getStatus() != null ? existing.getStatus().name() : "");
                    item.setExistingRemarks(safeTrim(existing.getRemarks()));

                    List<String> diffs = new ArrayList<>();
                    if (!Objects.equals(mobileNumber, safeTrim(existing.getMobileNumber()))) {
                        diffs.add("Mobile");
                    }
                    if (!Objects.equals(iccid, safeTrim(existing.getIccid()))) {
                        diffs.add("ICCID");
                    }
                    if (!Objects.equals(normalizedOperator, safeTrim(existing.getOperator()).toUpperCase(Locale.ROOT))) {
                        diffs.add("Operator");
                    }
                    if (!Objects.equals(remarks, safeTrim(existing.getRemarks()))) {
                        diffs.add("Remarks");
                    }
                    boolean statusDiff = !rawStatus.isBlank()
                            && existing.getStatus() != SimCardStatus.ALLOCATED
                            && !Objects.equals(normalizedStatus, existing.getStatus().name());
                    if (statusDiff) {
                        diffs.add("Status");
                    }

                    if (!diffs.isEmpty()) {
                        item.setHasChanges(true);
                        String note = "Exists with changes (" + String.join(", ", diffs) + ")";
                        if (!rawStatus.isBlank() && existing.getStatus() == SimCardStatus.ALLOCATED) {
                            note += " — Allocated status preserved";
                        }
                        item.setMessage(note);
                    } else {
                        item.setHasChanges(false);
                        item.setMessage("Exists in DB with identical data");
                    }
                    seenMobiles.add(mobileNumber);
                    seenIccids.add(iccidKey);
                } else {
                    item.setRowStatus("NEW");
                    item.setMessage("Ready to import");
                    seenMobiles.add(mobileNumber);
                    seenIccids.add(iccidKey);
                }
            }

            items.add(item);
        }

        if (items.isEmpty()) {
            throw new BusinessException("No data rows found in the uploaded file.");
        }

        int newCount = (int) items.stream().filter(i -> "NEW".equals(i.getRowStatus())).count();
        int existingCount = (int) items.stream().filter(i -> "EXISTS_IN_DB".equals(i.getRowStatus())).count();
        int existingChangedCount = (int) items.stream().filter(i -> "EXISTS_IN_DB".equals(i.getRowStatus()) && i.isHasChanges()).count();
        int existingIdenticalCount = (int) items.stream().filter(i -> "EXISTS_IN_DB".equals(i.getRowStatus()) && !i.isHasChanges()).count();
        int invalidCount = (int) items.stream().filter(i -> "INVALID".equals(i.getRowStatus()) || "DUPLICATE_IN_FILE".equals(i.getRowStatus())).count();

        return SimCardBulkPreviewResponseDto.builder()
                .success(true)
                .message("File validated successfully")
                .totalRows(items.size())
                .newCount(newCount)
                .existingCount(existingCount)
                .existingChangedCount(existingChangedCount)
                .existingIdenticalCount(existingIdenticalCount)
                .invalidCount(invalidCount)
                .items(items)
                .build();
    }

    @Transactional
    public Map<String, Object> confirmSimBulkImport(List<SimCardBulkItemDto> items, boolean overwriteExisting, String username) {
        if (items == null || items.isEmpty()) {
            throw new BusinessException("No SIM card items provided for import.");
        }

        String actor = (username != null && !username.isBlank()) ? username : "SYSTEM";
        int importedCount = 0;
        int updatedCount = 0;
        int skippedCount = 0;
        Set<String> processedMobiles = new HashSet<>();
        Set<String> processedIccids = new HashSet<>();

        for (SimCardBulkItemDto item : items) {
            String mobileNumber = normalizeMobileNumber(safeTrim(item.getMobileNumber()));
            String iccid = safeTrim(item.getIccid()).replaceAll("\\s+", "");
            String rawOperator = safeTrim(item.getOperator());
            String rawStatus = safeTrim(item.getStatus());
            String remarks = safeTrim(item.getRemarks());

            String normalizedOperator = normalizeOperator(rawOperator);
            String normalizedStatus = normalizeSimStatus(rawStatus);

            if (validateSimRow(mobileNumber, iccid, rawOperator, normalizedOperator, rawStatus, normalizedStatus, remarks) != null) {
                skippedCount++;
                continue;
            }

            String iccidKey = iccid.toLowerCase(Locale.ROOT);
            if (!processedMobiles.add(mobileNumber) || !processedIccids.add(iccidKey)) {
                skippedCount++;
                continue;
            }

            Optional<SimCard> byMobile = simCardRepository.findByMobileNumber(mobileNumber);
            Optional<SimCard> byIccid = simCardRepository.findByIccid(iccid);

            if (byMobile.isPresent() && byIccid.isPresent()
                    && !Objects.equals(byMobile.get().getId(), byIccid.get().getId())) {
                skippedCount++;
                continue;
            }

            Optional<SimCard> existingOpt = byMobile.isPresent() ? byMobile : byIccid;

            if (existingOpt.isEmpty()) {
                SimCardStatus status = normalizedStatus != null ? SimCardStatus.valueOf(normalizedStatus) : SimCardStatus.IN_STOCK;
                SimCard sim = SimCard.builder()
                        .mobileNumber(mobileNumber)
                        .iccid(iccid)
                        .operator(normalizedOperator)
                        .status(status)
                        .remarks(remarks.isEmpty() ? null : remarks)
                        .createdBy(actor)
                        .build();
                simCardRepository.save(sim);
                importedCount++;
            } else if (overwriteExisting) {
                SimCard existing = existingOpt.get();
                existing.setMobileNumber(mobileNumber);
                existing.setIccid(iccid);
                existing.setOperator(normalizedOperator);
                existing.setRemarks(remarks.isEmpty() ? null : remarks);
                if (normalizedStatus != null && existing.getStatus() != SimCardStatus.ALLOCATED) {
                    existing.setStatus(SimCardStatus.valueOf(normalizedStatus));
                }
                existing.setUpdatedBy(actor);
                simCardRepository.save(existing);
                updatedCount++;
            } else {
                skippedCount++;
            }
        }

        if (importedCount > 0 || updatedCount > 0) {
            auditService.log(actor, "SIM_CARD_BULK_IMPORT", "SimCard", "BULK",
                    "Bulk imported " + importedCount + " new SIM card(s) and updated " + updatedCount + " existing SIM card(s)");
        }

        return Map.of(
                "importedCount", importedCount,
                "updatedCount", updatedCount,
                "skippedCount", skippedCount,
                "totalProcessed", importedCount + updatedCount
        );
    }

    public byte[] generateSimSampleTemplate(String format) {
        String[] headers = {"mobile_number", "iccid", "operator", "status", "remarks"};
        String[][] sampleData = {
                {"01711000001", "8988010000000000001", "GRAMEENPHONE", "IN_STOCK", "M2M Data SIM"},
                {"01811000002", "8988020000000000002", "ROBI", "IN_STOCK", "M2M Data SIM"},
                {"01911000003", "8988030000000000003", "BANGLALINK", "IN_STOCK", "M2M Data SIM"}
        };

        if ("csv".equalsIgnoreCase(format)) {
            return generateCsvBytes(headers, sampleData);
        }
        return generateExcelBytes("SIM Cards", headers, sampleData, new int[]{0, 1});
    }

    // =========================================================================
    // VALIDATION & NORMALIZATION HELPERS
    // =========================================================================

    private String validateMachineRow(String serialNumber, String modelName, String brand,
                                      String rawPosType, String normalizedPosType,
                                      String rawStatus, String normalizedStatus, String remarks) {
        if (serialNumber.isBlank()) return "Serial number is required";
        if (serialNumber.length() > 100) return "Serial number exceeds 100 characters";
        if (modelName.isBlank()) return "Model name is required";
        if (modelName.length() > 100) return "Model name exceeds 100 characters";
        if (brand.length() > 100) return "Brand exceeds 100 characters";
        if (normalizedPosType == null) {
            return "Invalid POS type '" + rawPosType + "'. Allowed: ANDROID_POS, DESKTOP_POS, MPOS";
        }
        if (!rawStatus.isBlank() && normalizedStatus == null) {
            return "Invalid status '" + rawStatus + "'. Allowed: IN_STOCK, FAULTY, UNDER_MAINTENANCE, RETIRED";
        }
        if (remarks.length() > 500) return "Remarks exceeds 500 characters";
        return null;
    }

    private String validateSimRow(String mobileNumber, String iccid,
                                  String rawOperator, String normalizedOperator,
                                  String rawStatus, String normalizedStatus, String remarks) {
        if (mobileNumber.isBlank()) return "Mobile number is required";
        if (!BD_MOBILE_PATTERN.matcher(mobileNumber).matches()) {
            return "Invalid mobile number '" + mobileNumber + "' (expected 11 digits: 013-019XXXXXXXX)";
        }
        if (iccid.isBlank()) return "ICCID is required";
        if (iccid.length() > 30) return "ICCID exceeds 30 characters";
        if (rawOperator.isBlank()) return "Operator is required";
        if (normalizedOperator == null) {
            return "Invalid operator '" + rawOperator + "'. Allowed: GRAMEENPHONE, ROBI, BANGLALINK, TELETALK";
        }
        if (!rawStatus.isBlank() && normalizedStatus == null) {
            return "Invalid status '" + rawStatus + "'. Allowed: IN_STOCK, SUSPENDED, DEACTIVATED";
        }
        if (remarks.length() > 500) return "Remarks exceeds 500 characters";
        return null;
    }

    private String normalizePosType(String raw) {
        if (raw == null || raw.isBlank()) {
            return "ANDROID_POS";
        }
        String key = raw.trim().toUpperCase(Locale.ROOT).replaceAll("[\\s\\-/]+", "_");
        return switch (key) {
            case "ANDROID_POS", "ANDROID", "ANDROIDPOS", "ANDROID_SMART_POS", "SMART_POS" -> "ANDROID_POS";
            case "DESKTOP_POS", "DESKTOP", "DESKTOPPOS", "DESKTOP_DIAL_LAN_POS", "LAN_POS", "DIAL_POS" -> "DESKTOP_POS";
            case "MPOS", "M_POS", "MOBILE_POS", "MOBILEPOS" -> "MPOS";
            default -> null;
        };
    }

    private String normalizeMachineStatus(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String key = raw.trim().toUpperCase(Locale.ROOT).replaceAll("[\\s\\-]+", "_");
        return switch (key) {
            case "IN_STOCK", "INSTOCK", "AVAILABLE", "STOCK" -> PosMachineStatus.IN_STOCK.name();
            case "FAULTY", "DAMAGED" -> PosMachineStatus.FAULTY.name();
            case "UNDER_MAINTENANCE", "UNDERMAINTENANCE", "MAINTENANCE" -> PosMachineStatus.UNDER_MAINTENANCE.name();
            case "RETIRED" -> PosMachineStatus.RETIRED.name();
            default -> null;
        };
    }

    private String normalizeMobileNumber(String raw) {
        if (raw == null) return "";
        String cleaned = raw.trim().replaceAll("[\\s\\-()]+", "");
        if (cleaned.startsWith("+8801") && cleaned.length() == 14) {
            cleaned = cleaned.substring(3);
        } else if (cleaned.startsWith("8801") && cleaned.length() == 13) {
            cleaned = cleaned.substring(2);
        } else if (cleaned.matches("^1[3-9]\\d{8}$")) {
            cleaned = "0" + cleaned;
        }
        return cleaned;
    }

    private String normalizeOperator(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String key = raw.trim().toUpperCase(Locale.ROOT).replaceAll("[\\s_\\-]+", "");
        return switch (key) {
            case "GRAMEENPHONE", "GP" -> "GRAMEENPHONE";
            case "ROBI" -> "ROBI";
            case "BANGLALINK", "BL" -> "BANGLALINK";
            case "TELETALK", "TT" -> "TELETALK";
            default -> null;
        };
    }

    private String normalizeSimStatus(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String key = raw.trim().toUpperCase(Locale.ROOT).replaceAll("[\\s\\-]+", "_");
        return switch (key) {
            case "IN_STOCK", "INSTOCK", "AVAILABLE", "STOCK" -> SimCardStatus.IN_STOCK.name();
            case "SUSPENDED" -> SimCardStatus.SUSPENDED.name();
            case "DEACTIVATED", "INACTIVE" -> SimCardStatus.DEACTIVATED.name();
            default -> null;
        };
    }

    // =========================================================================
    // FILE PARSING (.xlsx / .xls / .csv) & TEMPLATE GENERATION
    // =========================================================================

    private List<ParsedRow> parseUploadedFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Please select a valid Excel (.xlsx, .xls) or CSV (.csv) file to upload.");
        }

        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new BusinessException("Invalid file name.");
        }

        String lower = filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".csv")) {
            return parseCsv(file);
        }
        if (lower.endsWith(".xlsx") || lower.endsWith(".xls")) {
            return parseExcel(file);
        }

        throw new BusinessException("Unsupported file format. Please upload an .xlsx, .xls, or .csv file.");
    }

    private List<ParsedRow> parseExcel(MultipartFile file) {
        List<ParsedRow> rows = new ArrayList<>();
        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {
            if (workbook.getNumberOfSheets() == 0) {
                throw new BusinessException("The uploaded Excel workbook contains no sheets.");
            }
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getPhysicalNumberOfRows() == 0) {
                throw new BusinessException("The uploaded Excel file contains no data rows.");
            }

            DataFormatter dataFormatter = new DataFormatter();
            for (int r = 0; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                int lastCell = row.getLastCellNum();
                if (lastCell <= 0) continue;

                List<String> cells = new ArrayList<>(lastCell);
                boolean hasAnyText = false;
                for (int c = 0; c < lastCell; c++) {
                    String val = getCellValueAsString(row.getCell(c), dataFormatter);
                    if (!val.isBlank()) hasAnyText = true;
                    cells.add(val);
                }
                if (hasAnyText) {
                    rows.add(new ParsedRow(r + 1, cells));
                }
            }
            return rows;
        } catch (BusinessException be) {
            throw be;
        } catch (Exception e) {
            throw new BusinessException("Failed to parse Excel file: " + e.getMessage());
        }
    }

    private List<ParsedRow> parseCsv(MultipartFile file) {
        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            if (content.startsWith("\uFEFF")) {
                content = content.substring(1);
            }
            if (content.isBlank()) {
                throw new BusinessException("The uploaded CSV file is empty.");
            }

            char delimiter = detectCsvDelimiter(content);
            List<ParsedRow> rows = new ArrayList<>();
            List<String> currentRow = new ArrayList<>();
            StringBuilder currentField = new StringBuilder();
            boolean inQuotes = false;
            int rowNumber = 1;

            for (int i = 0; i < content.length(); i++) {
                char ch = content.charAt(i);
                if (inQuotes) {
                    if (ch == '"') {
                        if (i + 1 < content.length() && content.charAt(i + 1) == '"') {
                            currentField.append('"');
                            i++;
                        } else {
                            inQuotes = false;
                        }
                    } else {
                        currentField.append(ch);
                    }
                } else {
                    if (ch == '"') {
                        inQuotes = true;
                    } else if (ch == delimiter) {
                        currentRow.add(currentField.toString().trim());
                        currentField.setLength(0);
                    } else if (ch == '\r' || ch == '\n') {
                        if (ch == '\r' && i + 1 < content.length() && content.charAt(i + 1) == '\n') {
                            i++;
                        }
                        currentRow.add(currentField.toString().trim());
                        currentField.setLength(0);
                        if (currentRow.stream().anyMatch(s -> !s.isBlank())) {
                            rows.add(new ParsedRow(rowNumber, currentRow));
                        }
                        currentRow = new ArrayList<>();
                        rowNumber++;
                    } else {
                        currentField.append(ch);
                    }
                }
            }

            if (currentField.length() > 0 || !currentRow.isEmpty()) {
                currentRow.add(currentField.toString().trim());
                if (currentRow.stream().anyMatch(s -> !s.isBlank())) {
                    rows.add(new ParsedRow(rowNumber, currentRow));
                }
            }

            if (rows.isEmpty()) {
                throw new BusinessException("The uploaded CSV file contains no data rows.");
            }
            return rows;
        } catch (BusinessException be) {
            throw be;
        } catch (IOException e) {
            throw new BusinessException("Failed to read CSV file: " + e.getMessage());
        }
    }

    private char detectCsvDelimiter(String content) {
        boolean inQuotes = false;
        int commas = 0;
        int semicolons = 0;
        for (int i = 0; i < content.length(); i++) {
            char ch = content.charAt(i);
            if (ch == '"') {
                inQuotes = !inQuotes;
            } else if (!inQuotes) {
                if (ch == '\r' || ch == '\n') {
                    if (commas > 0 || semicolons > 0) break;
                } else if (ch == ',') {
                    commas++;
                } else if (ch == ';') {
                    semicolons++;
                }
            }
        }
        return (commas == 0 && semicolons > 0) ? ';' : ',';
    }

    private String getCellValueAsString(Cell cell, DataFormatter dataFormatter) {
        if (cell == null) return "";
        try {
            return switch (cell.getCellType()) {
                case STRING -> cell.getStringCellValue().trim();
                case NUMERIC -> {
                    if (DateUtil.isCellDateFormatted(cell)) {
                        yield dataFormatter.formatCellValue(cell).trim();
                    }
                    BigDecimal bd = BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros();
                    yield bd.toPlainString().trim();
                }
                case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
                case FORMULA -> {
                    try {
                        yield dataFormatter.formatCellValue(cell).trim();
                    } catch (Exception e) {
                        yield "";
                    }
                }
                default -> dataFormatter.formatCellValue(cell).trim();
            };
        } catch (Exception e) {
            return "";
        }
    }

    private byte[] generateExcelBytes(String sheetName, String[] headers, String[][] sampleData, int[] textColumns) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet(sheetName);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            DataFormat fmt = workbook.createDataFormat();
            CellStyle textStyle = workbook.createCellStyle();
            textStyle.setDataFormat(fmt.getFormat("@"));

            Set<Integer> textColSet = new HashSet<>();
            for (int col : textColumns) {
                textColSet.add(col);
                sheet.setDefaultColumnStyle(col, textStyle);
            }

            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            for (int r = 0; r < sampleData.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < sampleData[r].length; c++) {
                    Cell cell = row.createCell(c);
                    cell.setCellValue(sampleData[r][c]);
                    if (textColSet.contains(c)) {
                        cell.setCellStyle(textStyle);
                    }
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i) + 1200, 4200));
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("Failed to generate sample Excel template: " + e.getMessage());
        }
    }

    private byte[] generateCsvBytes(String[] headers, String[][] sampleData) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(",", headers)).append("\r\n");
        for (String[] row : sampleData) {
            for (int i = 0; i < row.length; i++) {
                if (i > 0) sb.append(',');
                sb.append(escapeCsv(row[i]));
            }
            sb.append("\r\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private String normalizeHeader(String raw) {
        if (raw == null) return "";
        return raw.trim().toLowerCase(Locale.ROOT).replaceAll("[\\s_\\.\\-]+", "");
    }

    private String getCell(List<String> cells, int colIdx) {
        if (colIdx < 0 || colIdx >= cells.size()) return "";
        String val = cells.get(colIdx);
        return val != null ? val.trim() : "";
    }

    private String safeTrim(String val) {
        return val != null ? val.trim() : "";
    }
}
