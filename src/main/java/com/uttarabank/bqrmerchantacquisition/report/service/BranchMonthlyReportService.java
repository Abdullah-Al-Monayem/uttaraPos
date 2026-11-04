package com.uttarabank.bqrmerchantacquisition.report.service;

import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import com.uttarabank.bqrmerchantacquisition.report.dto.BranchMonthlyReportRow;

import java.io.ByteArrayInputStream;
import java.time.YearMonth;
import java.util.List;

public interface BranchMonthlyReportService {

    List<BranchMonthlyReportRow> getReportRows(YearMonth period);

    BranchMonthlyReportRow getReportTotals(List<BranchMonthlyReportRow> rows);

    ByteArrayInputStream generatePdf(YearMonth period, User generatedBy);

    ByteArrayInputStream generateExcel(YearMonth period, User generatedBy);
}
