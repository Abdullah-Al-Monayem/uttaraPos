package com.uttarabank.bqrmerchantacquisition;

import org.apache.poi.xwpf.usermodel.*;
import java.io.FileOutputStream;

public class GenerateReport {
    public static void main(String[] args) throws Exception {
        XWPFDocument document = new XWPFDocument();

        // Document Title
        XWPFParagraph title = document.createParagraph();
        title.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun titleRun = title.createRun();
        titleRun.setText("POS Management System");
        titleRun.setBold(true);
        titleRun.setFontSize(24);

        XWPFParagraph subTitle = document.createParagraph();
        subTitle.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun subTitleRun = subTitle.createRun();
        subTitleRun.setText("Project Progress & Business Value Presentation Data");
        subTitleRun.setItalic(true);
        subTitleRun.setFontSize(14);
        
        subTitleRun.addBreak();

        // Section 1
        createHeading(document, "1. Executive Summary & Business Value");
        createBullet(document, "Purpose: A comprehensive POS management system designed to streamline the onboarding of POS merchants, terminals, and their associated geographical and settlement accounts.");
        createBullet(document, "Multi-Tier Maker/Checker Workflow: Enforces strict operational controls through Branch User -> Branch Checker -> CD Admin -> Super Maker/Checker hierarchies.");
        createBullet(document, "Automated Compliance & Export: Automatically handles ITCL file generation and batching based on production data formats, saving hours of manual reconciliation.");
        createBullet(document, "Secure Architecture: VAPT tested, with granular role-based access control, session concurrency management, and secure file uploads (magic bytes validation).");
        createBullet(document, "Reporting: Features branch-wise automated PDF reports and advanced filtering for management overview.");

        // Section 2
        createHeading(document, "2. Monthly Progress Summary");
        
        XWPFParagraph m1 = document.createParagraph();
        XWPFRun m1r = m1.createRun();
        m1r.setText("August 2026: Core Engine & Workflow Setup");
        m1r.setBold(true);
        
        createBullet(document, "Initial project architecture setup with Flyway database migrations.");
        createBullet(document, "Developed the core POS management module, terminal workflows, and application forms.");
        createBullet(document, "Built branch isolation, district mapping, and secure file upload validation.");
        createBullet(document, "Implemented the automated ITCL export module against real production requirements.");
        createBullet(document, "Developed comprehensive Audit Trails and Branch-wise monthly PDF reporting capabilities.");

        XWPFParagraph m2 = document.createParagraph();
        XWPFRun m2r = m2.createRun();
        m2r.setText("September 2026: Security, Roles & Refinement");
        m2r.setBold(true);
        
        createBullet(document, "Added advanced Terminal functionalities including MDR configuration and Terminal mobile number uniqueness scoping.");
        createBullet(document, "Executed VAPT tests and resolved multiple security, session login, and logout issues.");
        createBullet(document, "Implemented the Branch Checker workflow and Super Maker/Checker roles for ultimate operational security.");
        createBullet(document, "Added User Lockout mechanisms and granular permission modularity.");
        createBullet(document, "Enhanced UI/UX with pagination, pin/unpin tools, and complex datetime report filters.");

        // Section 3
        createHeading(document, "3. Weekly Breakdown (Recent)");
        createBullet(document, "Week 1 (Aug 23 - Aug 30): Core application forms, ITCL batching, PDF reports, and DB Schema definitions (V1 to V6).");
        createBullet(document, "Week 2 (Aug 31 - Sep 7): UI dashboard fixes, bulk branch upload, CD admin branch switch fixes, and MDR configuration.");
        createBullet(document, "Week 3 (Sep 8 - Sep 15): VAPT fixes, session security patches, added branch user roles, cbs admin, and declaration features.");
        createBullet(document, "Week 4 (Sep 16 - Sep 28): Granular permissions completion, CD admin reports, DateTime filters, and final bug tracking.");

        // Section 4
        createHeading(document, "4. Database & Feature Modules (Schema Milestones)");
        createBullet(document, "V1-V2: Core Security, Geography, and Lookup Schemas.");
        createBullet(document, "V3-V4: Application & Terminal Workflow, Operations Export, and System Schema.");
        createBullet(document, "V6: ITCL Export & Report Dispatch Schema.");
        createBullet(document, "V8-V9: User Lockout, Security Permissions, and Branch Checker Flow.");
        createBullet(document, "V11-V14: Terminal mobile uniqueness scoping and rejection reasons logic.");
        createBullet(document, "V15: Super Maker and Super Checker roles implemented.");

        try (FileOutputStream out = new FileOutputStream("POS_Management_System_Presentation_Data.docx")) {
            document.write(out);
        }
        System.out.println("SUCCESS");
    }

    private static void createHeading(XWPFDocument document, String text) {
        XWPFParagraph p = document.createParagraph();
        p.setSpacingBefore(400);
        XWPFRun r = p.createRun();
        r.setText(text);
        r.setBold(true);
        r.setFontSize(16);
    }

    private static void createBullet(XWPFDocument document, String text) {
        XWPFParagraph p = document.createParagraph();
        p.setStyle("ListParagraph");
        p.setNumID(java.math.BigInteger.valueOf(1));
        XWPFRun r = p.createRun();
        r.setText(text);
        r.setFontSize(12);
    }
}
