# uttara-pos

POS Merchant Acquisition & Management System for Uttara Bank PLC.

## Overview
**Uttara POS Manager** is an enterprise-grade POS (Point of Sale) terminal acquisition, inventory management, roll paper requisition, and merchant onboarding system developed with Spring Boot, Thymeleaf, Tabler UI, and Microsoft SQL Server.

## Features
- **Merchant Acquisition Workflow**: 2-stage Maker-Checker approval architecture with Head Office authorization.
- **Active POS Terminals Directory**: Real-time terminal tracking, branch-level data isolation, and merchant-wise aggregation.
- **POS Hardware Inventory**: POS machine serial tracking (Pax, Verifone, Sunmi, Ingenico) and M2M SIM card lifecycle.
- **Roll Paper Requisitions**: Branch requisitions and Head Office dispatch management.
- **Comprehensive RBAC**: Role-based access control supporting Branch Maker, Branch Checker, POS Admin, and System Admin.
- **Automated Flyway Migrations**: Clean SQL Server DDL and baseline reference data seeding.

## Technology Stack
- **Backend**: Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA, Flyway
- **Database**: Microsoft SQL Server
- **Frontend**: Thymeleaf, Tabler UI, Bootstrap 5, FontAwesome
- **Build**: Maven

