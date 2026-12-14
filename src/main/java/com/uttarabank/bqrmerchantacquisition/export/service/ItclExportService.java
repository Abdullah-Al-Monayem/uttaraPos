package com.uttarabank.bqrmerchantacquisition.export.service;

import com.uttarabank.bqrmerchantacquisition.domain.application.Application;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.export.domain.ItclExportBatch;
import com.uttarabank.bqrmerchantacquisition.export.dto.BatchItemResponseDto;

import java.io.ByteArrayInputStream;
import java.util.List;

public interface ItclExportService {

    List<Application> getApprovedApplicationsForExport();
    
    long countApprovedApplicationsForExport();

    List<com.uttarabank.bqrmerchantacquisition.export.dto.BatchSummaryDto> getAllBatches();
    
    long countAllBatches();

    ItclExportBatch getBatchById(Long batchId);

    List<BatchItemResponseDto> getBatchItems(Long batchId);

    ItclExportBatch generateBatch(List<Long> applicationIds, User currentUser);

    ByteArrayInputStream downloadBatchExcel(Long batchId);

    ByteArrayInputStream exportToItclExcel(List<Long> applicationIds, User currentUser);

    com.uttarabank.bqrmerchantacquisition.export.dto.ItclConfigurationFormDto getItclConfigurationFormData(Long applicationId);

    void saveItclConfigurationFormEdits(Long applicationId,
                                        com.uttarabank.bqrmerchantacquisition.export.dto.ItclConfigurationFormDto formDto,
                                        User currentUser);

    ByteArrayInputStream generateItclConfigurationFormPdf(Long applicationId);
}

