package com.uttarabank.bqrmerchantacquisition.application.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.Terminal;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.PosMachine;
import com.uttarabank.bqrmerchantacquisition.domain.inventory.SimCard;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PosAcknowledgementSlipPdfService {

    private final ApplicationService applicationService;
    private final TemplateEngine templateEngine;

    private String cachedBankLogoUri;

    @Transactional(readOnly = true)
    public ByteArrayInputStream generateAcknowledgementSlipPdf(Long applicationId, Long terminalId, User currentUser) {
        Application application = applicationService.getApplicationEntity(applicationId, currentUser);
        Terminal terminal = application.getTerminals().stream()
                .filter(t -> t.getId() != null && t.getId().equals(terminalId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Terminal not found under this application."));

        if (terminal.getPosMachine() == null) {
            throw new BusinessException("A POS machine must be assigned to this terminal before generating the delivery acknowledgement slip.");
        }

        PosMachine machine = terminal.getPosMachine();
        SimCard sim = machine.getAllocatedSimCard();

        if (cachedBankLogoUri == null) {
            cachedBankLogoUri = tryLoadDataUri("static/images/logo.png");
        }

        LocalDate today = LocalDate.now();
        String posDeviceDisplay = buildPosDeviceDisplay(machine);
        String simDisplay = buildSimDisplay(sim);

        Context context = new Context(Locale.ENGLISH);
        context.setVariable("bankLogoUri", cachedBankLogoUri);
        context.setVariable("applicationNo", safe(application.getApplicationNo()));
        context.setVariable("terminalId", terminal.getId() != null ? terminal.getId().toString() : "-");
        context.setVariable("generatedDate", today.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy")));
        context.setVariable("formattedDate", today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        context.setVariable("currentYear", String.valueOf(today.getYear()));
        context.setVariable("docRefNo", "UBL/HO/CD/" + today.getYear() + "/" + safe(application.getApplicationNo()));
        context.setVariable("branchName", application.getBranch() != null ? safe(application.getBranch().getBranchName()) : "Head Office");
        context.setVariable("branchCode", application.getBranch() != null ? safe(application.getBranch().getBranchCode()) : "-");
        context.setVariable("merchantName", safe(application.getMerchantName()));
        context.setVariable("outletName", safe(application.getOutletName() != null ? application.getOutletName() : application.getMerchantName()));
        context.setVariable("outletAddress", safe(application.getOutletAddress() != null ? application.getOutletAddress() : application.getContactAddress()));
        context.setVariable("ownerName", safe(application.getOwnerName()));
        context.setVariable("contactNo", safe(application.getContactNo()));
        context.setVariable("settlementAccount", safe(application.getSettlementAccount()));

        context.setVariable("terminalName", safe(terminal.getTerminalName()));
        context.setVariable("terminalLocation", safe(terminal.getLocation()));
        context.setVariable("terminalMobileNo", safe(terminal.getTerminalMobileNo()));
        context.setVariable("mcc", safe(terminal.getMcc()));

        context.setVariable("posSerialNumber", safe(machine.getSerialNumber()));
        context.setVariable("posBrand", safe(machine.getBrand()));
        context.setVariable("posModel", safe(machine.getModelName()));
        context.setVariable("posType", safe(machine.getPosType()));
        context.setVariable("posDeviceDisplay", posDeviceDisplay);
        context.setVariable("simNumber", sim != null ? safe(sim.getMobileNumber()) : "N/A");
        context.setVariable("simOperator", sim != null ? safe(sim.getOperator()) : "N/A");
        context.setVariable("simIccid", sim != null ? safe(sim.getIccid()) : "N/A");
        context.setVariable("simDisplay", simDisplay);

        String html = templateEngine.process("export/pos-acknowledgement-slip-pdf", context);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            throw new BusinessException("Failed to generate POS Acknowledgement Slip PDF: " + e.getMessage());
        }
    }

    private String tryLoadDataUri(String resourcePath) {
        try (InputStream in = new ClassPathResource(resourcePath).getInputStream()) {
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(in.readAllBytes());
        } catch (Exception ignored) {
            return null;
        }
    }

    private String buildPosDeviceDisplay(PosMachine machine) {
        StringBuilder sb = new StringBuilder();
        if (machine.getBrand() != null && !machine.getBrand().isBlank()) {
            sb.append(machine.getBrand().trim());
        }
        if (machine.getModelName() != null && !machine.getModelName().isBlank()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(machine.getModelName().trim());
        }
        if (machine.getPosType() != null && !machine.getPosType().isBlank()) {
            if (sb.length() > 0) sb.append(" (").append(machine.getPosType().trim()).append(")");
            else sb.append(machine.getPosType().trim());
        }
        return sb.length() > 0 ? sb.toString() : "-";
    }

    private String buildSimDisplay(SimCard sim) {
        if (sim == null) {
            return "N/A";
        }
        StringBuilder sb = new StringBuilder();
        if (sim.getMobileNumber() != null && !sim.getMobileNumber().isBlank()) {
            sb.append(sim.getMobileNumber().trim());
        }
        if (sim.getOperator() != null && !sim.getOperator().isBlank()) {
            if (sb.length() > 0) sb.append(" (").append(sim.getOperator().trim()).append(")");
            else sb.append(sim.getOperator().trim());
        }
        return sb.length() > 0 ? sb.toString() : "N/A";
    }

    private String safe(String value) {
        return (value != null && !value.isBlank()) ? value.trim() : "-";
    }
}
