# Payment Reconciliation Tool

A Spring Boot based payment reconciliation application for comparing application transactions with payment gateway transaction files and identifying matched and exception records.

## Overview

The Payment Reconciliation Tool helps reconcile payment transactions between the application system and different payment gateway files.

The application:

- Uploads application transaction files
- Uploads gateway transaction files
- Performs gateway-specific reconciliation
- Matches transactions using the appropriate transaction key
- Compares transaction amounts and statuses
- Identifies missing transactions and exceptions
- Provides a reconciliation dashboard
- Generates reconciliation reports
- Maintains audit logs

## Supported Payment Gateways

The application currently supports:

| Gateway | Application Vendor | Reconciliation Key |
|---|---|---|
| IDBI GetePay | IDBI (GetePay) | Transaction ID / Merchant Order No. |
| TPSL | WEB-ICICI | Transaction ID / SMTXNID |
| QR Collection | GETEPAY-QR | Transaction ID |
| ICICI VIZPAY / POS | ICICI (VIZPAY) | Order Id |

Each gateway is reconciled separately.

## Key Features

### 1. File Upload

The user uploads:

- Application transaction file
- Gateway transaction file

The appropriate gateway is selected before reconciliation.

### 2. Reconciliation

The system compares application transactions with the selected gateway transactions.

Reconciliation results include:

- Matched
- Missing in Gateway
- Amount Mismatch
- Status Mismatch
- Duplicate
- Exception

### 3. Dashboard

The dashboard provides:

- Reconciliation summary
- Application vs Gateway record counts
- Matched transaction count
- Missing transaction count
- Amount mismatch count
- Status mismatch count
- Exception investigation
- Matched entry search
- Date-range filtering

### 4. Exception Investigation

Exception records can be searched using information such as:

- Reconciliation Key
- Service Name
- Consumer / Property Number
- Consumer Name
- Flat Number
- Status
- Remarks
- Date range

### 5. Reports

The application generates Excel reconciliation reports containing transaction details and reconciliation remarks.

### 6. Audit Logs

Important application activities are recorded in the audit log for traceability.

## Technology Stack

- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- Thymeleaf
- MySQL
- Apache POI
- Maven

## Project Structure

```text
PaymentReconciliationTool
│
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com.abm.reconciliation
│   │   └── resources
│   │       ├── templates
│   │       └── application.properties.example
│   │
│   └── test
│
├── .mvn
├── mvnw
├── mvnw.cmd
├── pom.xml
├── .gitignore
└── README.md