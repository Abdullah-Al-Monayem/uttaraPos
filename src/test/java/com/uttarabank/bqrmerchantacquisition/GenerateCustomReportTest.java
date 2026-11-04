package com.uttarabank.bqrmerchantacquisition;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@SpringBootTest
public class GenerateCustomReportTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    public void generateReport() throws Exception {
        System.out.println("---- GENERATING REPORT ----");

        // 1. Get Totals
        long totalApps = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bqr_applications WHERE status != 'DRAFT'", Long.class);
        long cSubmitted = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bqr_applications WHERE status='SUBMITTED'", Long.class);
        long cAuthorized = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bqr_applications WHERE status='AUTHORIZED_BY_BRANCH'", Long.class);
        long cApproved = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bqr_applications WHERE status='APPROVED'", Long.class);
        long cProcessing = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bqr_applications WHERE status='PROCESSING'", Long.class);
        long cRejected = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bqr_applications WHERE status='REJECTED'", Long.class);
        long cQrUploaded = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM terminals WHERE terminal_status='QR_CODE_UPLOADED'", Long.class);
        long cDelivered = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM terminals WHERE terminal_status='QR_CODE_DOWNLOADED'", Long.class);

        System.out.println("Stats gathered: Total=" + totalApps + ", Sub=" + cSubmitted + ", Auth=" + cAuthorized + ", Appr=" + cApproved + ", Proc=" + cProcessing + ", Rej=" + cRejected + ", QR=" + cQrUploaded + ", Del=" + cDelivered);

        // Date-wise grouping
        List<Map<String, Object>> dateWise = jdbcTemplate.queryForList(
                "SELECT CAST(created_at AS DATE) as dt, COUNT(*) as cnt FROM bqr_applications WHERE status != 'DRAFT' GROUP BY CAST(created_at AS DATE) ORDER BY CAST(created_at AS DATE) DESC"
        );

        // Branch-wise grouping
        List<Map<String, Object>> branchWise = jdbcTemplate.queryForList(
                "SELECT b.branch_name as branchName, COUNT(a.id) as cnt, " +
                "(SELECT COUNT(t.id) FROM terminals t JOIN bqr_applications a2 ON t.application_id=a2.id WHERE a2.branch_id=b.id AND t.terminal_status='QR_CODE_DOWNLOADED') as delivered " +
                "FROM bqr_applications a JOIN branches b ON a.branch_id = b.id " +
                "WHERE a.status != 'DRAFT' " +
                "GROUP BY b.id, b.branch_name ORDER BY cnt DESC"
        );

        StringBuilder sb = new StringBuilder();
        sb.append("<html xmlns:o='urn:schemas-microsoft-com:office:office' xmlns:w='urn:schemas-microsoft-com:office:word' xmlns='http://www.w3.org/TR/REC-html40'>\n");
        sb.append("<head>\n<style>\n");
        sb.append("body { margin: 0; padding: 0; font-family: Arial, Helvetica, sans-serif; font-size: 10pt; background-color: #ffffff; color: #000000; }\n");
        sb.append(".header-box { border-bottom: 2px solid #000000; padding-bottom: 8px; margin-bottom: 2px; }\n");
        sb.append(".letterhead-table { width: 100%; border-collapse: collapse; border: none; }\n");
        sb.append(".letterhead-table td { border: none; padding: 0; }\n");
        sb.append(".bank-name { font-family: \"Times New Roman\", Times, Georgia, serif; font-weight: bold; font-size: 19.5pt; color: #000000; letter-spacing: -0.3px; line-height: 1.1; margin-bottom: 2px; }\n");
        sb.append(".division { font-family: Georgia, \"Times New Roman\", serif; font-weight: bold; font-size: 9.5pt; color: #222222; margin-bottom: 2px; }\n");
        sb.append(".address, .contact { font-family: Arial, Helvetica, sans-serif; font-size: 7.2pt; color: #222222; line-height: 1.25; }\n");
        sb.append(".meta-container { margin-top: 0; padding-top: 0; margin-bottom: 0; font-size: 8.5pt; }\n");
        sb.append(".meta-table { width: 100%; border-collapse: collapse; border: none; }\n");
        sb.append(".meta-table td { border: none; padding: 0; font-size: 8.5pt; color: #000000; }\n");
        sb.append(".report-title-container { text-align: center; margin-top: 5.5mm; margin-bottom: 3.5mm; }\n");
        sb.append(".report-title { font-family: \"Times New Roman\", Times, Georgia, serif; font-size: 12.5pt; font-weight: bold; color: #000000; text-transform: uppercase; letter-spacing: 0.4px; text-align: center; text-decoration: underline; }\n");
        sb.append(".cards-table { width: 100%; border-collapse: separate; border-spacing: 10px; margin-bottom: 0px; }\n");
        sb.append(".card-td { border: 1px solid #e0e0e0; border-radius: 8px; padding: 15px 10px; text-align: center; background-color: #fafafa; width: 25%; }\n");
        sb.append(".card-title { font-size: 8pt; font-weight: bold; text-transform: uppercase; margin-bottom: 8px; font-family: Arial; }\n");
        sb.append(".card-value { font-size: 18pt; font-weight: bold; font-family: Arial; }\n");
        sb.append(".card-total { border: 1px solid #006b54; }\n");
        sb.append(".card-total .card-title { color: #555; }\n");
        sb.append(".card-total .card-value { color: #333; }\n");
        sb.append(".card-submitted .card-title { color: #3b71ca; }\n");
        sb.append(".card-submitted .card-value { color: #3b71ca; }\n");
        sb.append(".card-authorized .card-title { color: #39c0ed; }\n");
        sb.append(".card-authorized .card-value { color: #39c0ed; }\n");
        sb.append(".card-approved .card-title { color: #00b74a; }\n");
        sb.append(".card-approved .card-value { color: #00b74a; }\n");
        sb.append(".card-processing .card-title { color: #14a44d; }\n");
        sb.append(".card-processing .card-value { color: #14a44d; }\n");
        sb.append(".card-rejected .card-title { color: #dc4c64; }\n");
        sb.append(".card-rejected .card-value { color: #dc4c64; }\n");
        sb.append(".card-uploaded .card-title { color: #e4a11b; }\n");
        sb.append(".card-uploaded .card-value { color: #e4a11b; }\n");
        sb.append(".card-delivered { background-color: #006b54; border: 1px solid #006b54; color: white; }\n");
        sb.append(".card-delivered .card-title { color: #e0f2f1; }\n");
        sb.append(".card-delivered .card-value { color: white; }\n");
        sb.append("table.data { width: 100%; border-collapse: collapse; margin-top: 2mm; }\n");
        sb.append("table.data thead th { background-color: #f0f0f0; color: #000000; font-size: 7.5pt; font-weight: bold; text-transform: uppercase; letter-spacing: 0.3px; padding: 5px 4px; text-align: center; border: 1px solid #333333; }\n");
        sb.append("table.data thead th.col-left { text-align: left; padding-left: 6px; }\n");
        sb.append("table.data tbody td { padding: 4px 5px; border: 1px solid #555555; font-size: 8pt; text-align: center; color: #000000; }\n");
        sb.append("table.data tbody td.col-code { text-align: left; padding-left: 6px; font-family: monospace; font-weight: bold; color: #000000; }\n");
        sb.append("table.data tbody td.col-name { text-align: left; padding-left: 6px; font-weight: 600; color: #000000; }\n");
        sb.append("table.data tbody tr.alt td { background-color: #fafafa; }\n");
        sb.append("</style>\n</head>\n<body>\n");

        sb.append("    <div class=\"header-box\">\n");
        sb.append("        <table class=\"letterhead-table\">\n");
        sb.append("            <tr>\n");
        sb.append("                <td style=\"width: 54px; vertical-align: middle; padding-right: 12px;\">\n");
        sb.append("                    <img src=\"file:///D:/Project/POS-Management/POS-management-system/src/main/resources/static/images/logo-dashboard.png\" alt=\"Uttara Bank PLC\" width=\"50\" height=\"50\" />\n");
        sb.append("                </td>\n");
        sb.append("                <td style=\"vertical-align: top;\">\n");
        sb.append("                    <div class=\"bank-name\">Uttara Bank PLC</div>\n");
        sb.append("                    <div class=\"division\">Information &amp; Communication Technology (ICT) Division</div>\n");
        sb.append("                    <div class=\"address\">Head Office, Uttara Bank Bhaban, 47, Shahid Bir Uttam Asfaqus Samad Sarak, Motijheel Commercial Area, Dhaka-1000</div>\n");
        sb.append("                    <div class=\"contact\">Telephone: 02-9558820, 47113962 PABX: 9551162 Ext. 1272-1280,1282,1832-36 Mobile:01991144047</div>\n");
        sb.append("                    <div class=\"contact\">Email: mis@uttarabank-bd.com, Website: www.uttarabank-bd.com</div>\n");
        sb.append("                </td>\n");
        sb.append("            </tr>\n");
        sb.append("        </table>\n");
        sb.append("    </div>\n");

        sb.append("    <div class=\"meta-container\">\n");
        sb.append("        <table class=\"meta-table\">\n");
        sb.append("            <tr>\n");
        sb.append("                <td style=\"text-align: left;\"><strong>Ref:</strong> UBPLC/ICT/2026/</td>\n");
        sb.append("                <td style=\"text-align: right;\"><strong>Date:</strong> 05 October 2026</td>\n");
        sb.append("            </tr>\n");
        sb.append("        </table>\n");
        sb.append("    </div>\n");

        sb.append("    <div class=\"report-title-container\">\n");
        sb.append("        <div class=\"report-title\">POS Management System Report</div>\n");
        sb.append("        <div style=\"font-size: 10pt; margin-top: 5px; font-family: Arial;\">Period: 13/09/2026 to 05/10/2026</div>\n");
        sb.append("    </div>\n");

        sb.append("    <table class=\"cards-table\">\n");
        sb.append("        <tr>\n");
        sb.append("            <td class=\"card-td card-total\">\n");
        sb.append("                <div class=\"card-title\">TOTAL</div>\n");
        sb.append("                <div class=\"card-value\">" + totalApps + "</div>\n");
        sb.append("            </td>\n");
        sb.append("            <td class=\"card-td card-submitted\">\n");
        sb.append("                <div class=\"card-title\">SUBMITTED</div>\n");
        sb.append("                <div class=\"card-value\">" + cSubmitted + "</div>\n");
        sb.append("            </td>\n");
        sb.append("            <td class=\"card-td card-authorized\">\n");
        sb.append("                <div class=\"card-title\">AUTHORIZED</div>\n");
        sb.append("                <div class=\"card-value\">" + cAuthorized + "</div>\n");
        sb.append("            </td>\n");
        sb.append("            <td class=\"card-td card-approved\">\n");
        sb.append("                <div class=\"card-title\">APPROVED</div>\n");
        sb.append("                <div class=\"card-value\">" + cApproved + "</div>\n");
        sb.append("            </td>\n");
        sb.append("        </tr>\n");
        sb.append("        <tr>\n");
        sb.append("            <td class=\"card-td card-processing\">\n");
        sb.append("                <div class=\"card-title\">PROCESSING</div>\n");
        sb.append("                <div class=\"card-value\">" + cProcessing + "</div>\n");
        sb.append("            </td>\n");
        sb.append("            <td class=\"card-td card-rejected\">\n");
        sb.append("                <div class=\"card-title\">REJECTED</div>\n");
        sb.append("                <div class=\"card-value\">" + cRejected + "</div>\n");
        sb.append("            </td>\n");
        sb.append("            <td class=\"card-td card-uploaded\">\n");
        sb.append("                <div class=\"card-title\">QR UPLOADED</div>\n");
        sb.append("                <div class=\"card-value\">" + cQrUploaded + "</div>\n");
        sb.append("            </td>\n");
        sb.append("            <td class=\"card-td card-delivered\">\n");
        sb.append("                <div class=\"card-title\">DELIVERED</div>\n");
        sb.append("                <div class=\"card-value\">" + cDelivered + "</div>\n");
        sb.append("            </td>\n");
        sb.append("        </tr>\n");
        sb.append("    </table>\n");

        sb.append("    <div style=\"margin-top: 30px; margin-bottom: 10px; font-family: 'Times New Roman', Times, serif; font-size: 12pt; font-weight: bold; text-decoration: underline;\">\n");
        sb.append("        Date-wise Details:\n");
        sb.append("    </div>\n");

        sb.append("    <table class=\"data\">\n");
        sb.append("        <thead>\n");
        sb.append("            <tr>\n");
        sb.append("                <th style=\"width: 10%;\">SL. NO.</th>\n");
        sb.append("                <th class=\"col-left\" style=\"width: 50%;\">DATE</th>\n");
        sb.append("                <th style=\"width: 20%;\">TOTAL APPLICATIONS</th>\n");
        sb.append("                <th style=\"width: 20%;\">DELIVERED</th>\n");
        sb.append("            </tr>\n");
        sb.append("        </thead>\n");
        sb.append("        <tbody>");
        
        int slNo = 1;
        for (Map<String, Object> r : dateWise) {
            String alt = slNo % 2 == 0 ? "alt" : "";
            java.sql.Date dt = (java.sql.Date) r.get("dt");
            String dtStr = dt.toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            long cnt = ((Number) r.get("cnt")).longValue();
            long delCnt = 0;
            try {
                delCnt = jdbcTemplate.queryForObject("SELECT COUNT(t.id) FROM terminals t JOIN bqr_applications a ON t.application_id=a.id WHERE CAST(a.created_at AS DATE) = ? AND t.terminal_status='QR_CODE_DOWNLOADED'", Long.class, dt);
            } catch(Exception e) {}
            
            sb.append("<tr class='").append(alt).append("'><td>").append(slNo++).append("</td><td class='col-name'>").append(dtStr).append("</td><td>").append(cnt).append("</td><td>").append(delCnt).append("</td></tr>\n");
        }
        sb.append("        </tbody>\n");
        sb.append("    </table>\n");

        sb.append("    <div style=\"margin-top: 30px; margin-bottom: 10px; font-family: 'Times New Roman', Times, serif; font-size: 12pt; font-weight: bold; text-decoration: underline;\">\n");
        sb.append("        Branch-wise Details:\n");
        sb.append("    </div>\n");
        
        sb.append("    <table class=\"data\">\n");
        sb.append("        <thead>\n");
        sb.append("            <tr>\n");
        sb.append("                <th style=\"width: 10%;\">SL. NO.</th>\n");
        sb.append("                <th class=\"col-left\" style=\"width: 50%;\">BRANCH NAME</th>\n");
        sb.append("                <th style=\"width: 20%;\">TOTAL APPLICATIONS</th>\n");
        sb.append("                <th style=\"width: 20%;\">DELIVERED</th>\n");
        sb.append("            </tr>\n");
        sb.append("        </thead>\n");
        sb.append("        <tbody>");
        
        slNo = 1;
        for(Map<String, Object> r : branchWise) {
            String alt = slNo % 2 == 0 ? "alt" : "";
            String bName = (String) r.get("branchName");
            long cnt = ((Number) r.get("cnt")).longValue();
            long delCnt = ((Number) r.get("delivered")).longValue();
            sb.append("<tr class='").append(alt).append("'><td>").append(slNo++).append("</td><td class='col-name'>").append(bName).append("</td><td>").append(cnt).append("</td><td>").append(delCnt).append("</td></tr>\n");
        }

        sb.append("        </tbody>\n");
        sb.append("    </table>\n");
        
        sb.append("</body>\n</html>");

        try (PrintWriter out = new PrintWriter(new FileWriter("POS_Management_System_Report_10_05_2026.doc"))) {
            out.println(sb.toString());
        }

        System.out.println("---- DONE ----");
    }
}
