package com.abm.reconciliation.report;

import com.abm.reconciliation.common.Reconcilable;
import com.abm.reconciliation.reconciliation.ReconciliationRecord;
import com.abm.reconciliation.reconciliation.ReconciliationResult;
import com.abm.reconciliation.reconciliation.ReconciliationStatus;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class ReconciliationReportGenerator {

    public String generateReport(
            ReconciliationResult reconciliationResult,
            String gatewayCode) throws Exception {

        if (reconciliationResult == null) {
            throw new IllegalArgumentException(
                    "Reconciliation result cannot be null.");
        }

        // =====================================================
        // Create reports folder
        // =====================================================

        Path reportDirectory =
                Paths.get("reports");

        Files.createDirectories(reportDirectory);

        String fileName =
                "Reconciliation_Report_"
                        + gatewayCode
                        + "_"
                        + System.currentTimeMillis()
                        + ".xlsx";

        Path reportPath =
                reportDirectory.resolve(fileName);

        // =====================================================
        // Create Excel Workbook
        // =====================================================

        try (Workbook workbook = new XSSFWorkbook()) {

            // =================================================
            // SUMMARY SHEET
            // =================================================

            Sheet summarySheet =
                    workbook.createSheet("Summary");

            createSummarySheet(
                    workbook,
                    summarySheet,
                    reconciliationResult,
                    gatewayCode);

            // =================================================
            // DETAILS SHEET
            // =================================================

            Sheet detailsSheet =
                    workbook.createSheet("Details");

            createDetailsSheet(
                    workbook,
                    detailsSheet,
                    reconciliationResult);

            // =================================================
            // Write Excel file
            // =================================================

            try (FileOutputStream outputStream =
                         new FileOutputStream(reportPath.toFile())) {

                workbook.write(outputStream);
            }
        }

        System.out.println("--------------------------------");
        System.out.println("Reconciliation Report Generated");
        System.out.println("Report : " + reportPath);
        System.out.println("--------------------------------");

        return reportPath.toString();
    }

    // =========================================================
    // SUMMARY SHEET
    // =========================================================

    private void createSummarySheet(
            Workbook workbook,
            Sheet sheet,
            ReconciliationResult result,
            String gatewayCode) {

        CellStyle titleStyle =
                createTitleStyle(workbook);

        CellStyle headerStyle =
                createHeaderStyle(workbook);

        ReconciliationSummaryValues summary =
                getSummaryValues(result);

        Row titleRow =
                sheet.createRow(0);

        Cell titleCell =
                titleRow.createCell(0);

        titleCell.setCellValue(
                "Payment Reconciliation Summary");

        titleCell.setCellStyle(titleStyle);

        // -----------------------------------------------------
        // Headers
        // -----------------------------------------------------

        Row headerRow =
                sheet.createRow(2);

        headerRow.createCell(0)
                .setCellValue("Particular");

        headerRow.createCell(1)
                .setCellValue("Count");

        headerRow.getCell(0)
                .setCellStyle(headerStyle);

        headerRow.getCell(1)
                .setCellStyle(headerStyle);

        // -----------------------------------------------------
        // Gateway Information
        // -----------------------------------------------------

        createTextSummaryRow(
                sheet,
                3,
                "Gateway",
                gatewayCode);

        createTextSummaryRow(
                sheet,
                4,
                "Vendor",
                getVendorName(gatewayCode));

        // -----------------------------------------------------
        // Summary values
        // -----------------------------------------------------

        createSummaryRow(
                sheet,
                5,
                "Application Records",
                summary.totalApplicationRecords);

        createSummaryRow(
                sheet,
                6,
                "Gateway Records",
                summary.totalGatewayRecords);

        createSummaryRow(
                sheet,
                7,
                "Matched",
                summary.matched);

        createSummaryRow(
                sheet,
                8,
                "Amount Mismatch",
                summary.amountMismatch);

        createSummaryRow(
                sheet,
                9,
                "Status Mismatch",
                summary.statusMismatch);

        createSummaryRow(
                sheet,
                10,
                "Missing in Gateway",
                summary.missingInGateway);

        createSummaryRow(
                sheet,
                11,
                "Invalid / Blank Key",
                summary.invalidKey);

        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    private void createTextSummaryRow(
            Sheet sheet,
            int rowNumber,
            String description,
            String value) {

        Row row =
                sheet.createRow(rowNumber);

        row.createCell(0)
                .setCellValue(description);

        row.createCell(1)
                .setCellValue(
                        safeValue(value));
    }

    private String getVendorName(String gatewayCode) {

        if ("QR_COLLECTION".equalsIgnoreCase(gatewayCode)) {
            return "GETEPAY-QR";
        }

        if ("IDBI_GETEPAY".equalsIgnoreCase(gatewayCode)) {
            return "IDBI (GetePay)";
        }

        if ("ICICI_TPSL".equalsIgnoreCase(gatewayCode)) {
            return "WEB-ICICI";
        }

        if ("ICICI_VIZPAY".equalsIgnoreCase(gatewayCode)) {
            return "ICICI (VIZPAY)";
        }

        return "";
    }

    // =========================================================
    // DETAILS SHEET
    // =========================================================

    private void createDetailsSheet(
            Workbook workbook,
            Sheet sheet,
            ReconciliationResult result) {

        CellStyle headerStyle =
                createHeaderStyle(workbook);

        // -----------------------------------------------------
        // Headers
        // -----------------------------------------------------

        Row headerRow =
                sheet.createRow(0);

        String[] headers = {

                "Sr. No.",
                "Reconciliation Key",
                "Application Date",
                "Gateway Date",
                "Application Amount",
                "Gateway Amount",
                "Application Status",
                "Gateway Status",
                "Result",
                "Remarks"
        };

        for (int i = 0;
             i < headers.length;
             i++) {

            Cell cell =
                    headerRow.createCell(i);

            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // -----------------------------------------------------
        // Details
        // -----------------------------------------------------

        int rowNumber = 1;
        int serialNumber = 1;

        for (ReconciliationRecord record :
                result.getRecords()) {

            Row row =
                    sheet.createRow(rowNumber++);

            Reconcilable gatewayRecord =
                    record.getGatewayRecord();

            String applicationDate = "";

            String applicationAmount = "";

            String applicationStatus = "";

            if (record.getApplicationRecord() != null) {

                applicationDate =
                        safeValue(
                                record.getApplicationRecord()
                                        .getTransactionDate());

                applicationAmount =
                        safeValue(
                                record.getApplicationRecord()
                                        .getAmount());

                applicationStatus =
                        safeValue(
                                record.getApplicationRecord()
                                        .getStatus());
            }

            String gatewayDate = "";

            String gatewayAmount = "";

            String gatewayStatus = "";

            if (gatewayRecord != null) {

                gatewayDate =
                        safeValue(
                                gatewayRecord.getTransactionDate());

                gatewayAmount =
                        safeValue(
                                gatewayRecord.getAmount());

                gatewayStatus =
                        safeValue(
                                gatewayRecord.getStatus());
            }

            row.createCell(0)
                    .setCellValue(serialNumber++);

            row.createCell(1)
                    .setCellValue(
                            safeValue(
                                    record.getReconciliationKey()));

            row.createCell(2)
                    .setCellValue(applicationDate);

            row.createCell(3)
                    .setCellValue(gatewayDate);

            row.createCell(4)
                    .setCellValue(applicationAmount);

            row.createCell(5)
                    .setCellValue(gatewayAmount);

            row.createCell(6)
                    .setCellValue(applicationStatus);

            row.createCell(7)
                    .setCellValue(gatewayStatus);

            row.createCell(8)
                    .setCellValue(
                            getStatusText(
                                    record.getStatus()));

            row.createCell(9)
                    .setCellValue(
                            safeValue(
                                    record.getRemarks()));
        }

        // -----------------------------------------------------
        // Formatting
        // -----------------------------------------------------

        sheet.createFreezePane(0, 1);

        for (int i = 0; i < headers.length; i++) {

            sheet.autoSizeColumn(i);
        }
    }

    // =========================================================
    // SUMMARY ROW
    // =========================================================

    private void createSummaryRow(
            Sheet sheet,
            int rowNumber,
            String description,
            int count) {

        Row row =
                sheet.createRow(rowNumber);

        row.createCell(0)
                .setCellValue(description);

        row.createCell(1)
                .setCellValue(count);
    }

    // =========================================================
    // STATUS TEXT
    // =========================================================

    private String getStatusText(
            ReconciliationStatus status) {

        if (status == null) {
            return "";
        }

        return status.name();
    }

    // =========================================================
    // Safe String
    // =========================================================

    private String safeValue(String value) {

        if (value == null) {
            return "";
        }

        return value;
    }

    // =========================================================
    // Title Style
    // =========================================================

    private CellStyle createTitleStyle(
            Workbook workbook) {

        CellStyle style =
                workbook.createCellStyle();

        Font font =
                workbook.createFont();

        font.setBold(true);
        font.setFontHeightInPoints((short) 14);

        style.setFont(font);

        return style;
    }

    // =========================================================
    // Header Style
    // =========================================================

    private CellStyle createHeaderStyle(
            Workbook workbook) {

        CellStyle style =
                workbook.createCellStyle();

        Font font =
                workbook.createFont();

        font.setBold(true);

        style.setFont(font);

        style.setAlignment(
                HorizontalAlignment.CENTER);

        return style;
    }

    // =========================================================
    // Summary Helper
    // =========================================================

    private ReconciliationSummaryValues getSummaryValues(
            ReconciliationResult result) {

        ReconciliationSummaryValues values =
                new ReconciliationSummaryValues();

        if (result.getSummary() == null) {
            return values;
        }

        values.totalApplicationRecords =
                result.getSummary()
                        .getTotalApplicationRecords();

        values.totalGatewayRecords =
                result.getSummary()
                        .getTotalGatewayRecords();

        values.matched =
                result.getSummary()
                        .getMatched();

        values.amountMismatch =
                result.getSummary()
                        .getAmountMismatch();

        values.statusMismatch =
                result.getSummary()
                        .getStatusMismatch();

        values.missingInGateway =
                result.getSummary()
                        .getMissingInGateway();

        values.invalidKey =
                result.getSummary()
                        .getInvalidReconciliationKey();

        return values;
    }

    // =========================================================
    // Internal Summary Object
    // =========================================================

    private static class ReconciliationSummaryValues {

        int totalApplicationRecords;

        int totalGatewayRecords;

        int matched;

        int amountMismatch;

        int statusMismatch;

        int missingInGateway;

        int invalidKey;
    }
}