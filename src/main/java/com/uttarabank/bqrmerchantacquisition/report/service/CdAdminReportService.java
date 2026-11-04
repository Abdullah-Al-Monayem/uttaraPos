package com.uttarabank.bqrmerchantacquisition.report.service;

import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.report.dto.CdAdminReportRow;

import java.io.ByteArrayInputStream;
import java.time.YearMonth;
import java.util.List;

public interface CdAdminReportService {

    List<CdAdminReportRow> getReportRows(YearMonth period);

    CdAdminReportRow getReportTotals(List<CdAdminReportRow> rows);

    ByteArrayInputStream generatePdf(YearMonth period, User generatedBy);

    ByteArrayInputStream generateExcel(YearMonth period, User generatedBy);
}
