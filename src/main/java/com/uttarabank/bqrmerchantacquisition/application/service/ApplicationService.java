package com.uttarabank.bqrmerchantacquisition.application.service;

import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFilterDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationFormDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.ApplicationResponseDto;
import com.uttarabank.bqrmerchantacquisition.application.dto.TerminalFormDto;
import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.application.ProcessingSubStatus;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Map;

public interface ApplicationService {

    ApplicationResponseDto createApplication(ApplicationFormDto formDto, User currentUser);

    ApplicationResponseDto createDraftApplication(ApplicationFormDto formDto, User currentUser);

    ApplicationResponseDto updateApplication(Long id, ApplicationFormDto formDto, User currentUser);

    ApplicationResponseDto updateDraftApplication(Long id, ApplicationFormDto formDto, User currentUser);

    void submitDraftApplication(Long id, User currentUser);

    Resource getApplicationDocument(Long id, User currentUser);

    Resource getApplicationSupportingDocument(Long id, String docType, User currentUser);

    String getSupportingDocumentFileName(Long id, String docType);

    // Adds one new terminal to an application that's already past the initial
    // approval stage (e.g. a merchant adding a new branch later), without
    // touching any of its existing terminals. The new terminal starts pending
    // approval; the application's own status is recomputed accordingly.
    ApplicationResponseDto addTerminal(Long applicationId, TerminalFormDto formDto, User currentUser);

    ApplicationResponseDto updateTerminal(Long applicationId, Long terminalId, TerminalFormDto formDto, User currentUser);

    void deleteTerminal(Long applicationId, Long terminalId, User currentUser);

    void rejectTerminal(Long applicationId, Long terminalId, String reason, User currentUser);

    void deleteApplication(Long id, User currentUser);

    ApplicationResponseDto getApplicationById(Long id, User currentUser);

    Application getApplicationEntity(Long id, User currentUser);

    Page<ApplicationResponseDto> getApplications(ApplicationFilterDto filter, Pageable pageable, User currentUser);

    List<ApplicationResponseDto> getApplications(ApplicationFilterDto filter, User currentUser);

    void authorizeByBranch(Long id, User currentUser);

    void approveApplication(Long id, User currentUser);

    void rejectApplication(Long id, String reason, User currentUser);

    void resubmitApplication(Long id, ApplicationFormDto formDto, User currentUser);

    void recordProcessingStep(Long id, ProcessingSubStatus step, String remarks, User currentUser);

    void recordProcessingStepIfEligible(Long id, ProcessingSubStatus step, String remarks, User currentUser);

    void toggleMachineReceivedFromItcl(Long id, boolean received, String remarks, User currentUser);

    Map<String, Long> getStatistics(User currentUser);

    List<ApplicationResponseDto> getRecentApplications(User currentUser, int limit);

    java.io.ByteArrayInputStream exportApplicationsToExcel(ApplicationFilterDto filter, User currentUser);
}
