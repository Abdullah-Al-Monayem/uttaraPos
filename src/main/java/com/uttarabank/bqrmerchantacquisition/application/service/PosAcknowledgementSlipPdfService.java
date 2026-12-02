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

        Context context = new Context(Locale.ENGLISH);
        context.setVariable("bankLogoUri", cachedBankLogoUri);
        context.setVariable("applicationNo", safe(application.getApplicationNo()));
        context.setVariable("generatedDate", LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy")));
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
        context.setVariable("simNumber", sim != null ? safe(sim.getMobileNumber()) : "N/A");
        context.setVariable("simOperator", sim != null ? safe(sim.getOperator()) : "N/A");
        context.setVariable("simIccid", sim != null ? safe(sim.getIccid()) : "N/A");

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

    private String safe(String value) {
        return (value != null && !value.isBlank()) ? value.trim() : "-";
    }
}
