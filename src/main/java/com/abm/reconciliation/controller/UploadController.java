package com.abm.reconciliation.controller;

import com.abm.reconciliation.common.Reconcilable;
import com.abm.reconciliation.dto.ApplicationRecord;
import com.abm.reconciliation.factory.ParserFactory;
import com.abm.reconciliation.reconciliation.ReconciliationRecord;
import com.abm.reconciliation.reconciliation.ReconciliationResult;
import com.abm.reconciliation.reconciliation.ReconciliationStatus;
import com.abm.reconciliation.reconciliation.ReconciliationSummary;
import com.abm.reconciliation.service.AuditLogService;
import com.abm.reconciliation.service.ReconciliationService;
import com.abm.reconciliation.service.UploadService;
import com.abm.reconciliation.report.ReconciliationReportGenerator;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import java.util.ArrayList;
import java.util.List;

@Controller
public class UploadController {

    @Autowired
    private UploadService uploadService;

    @Autowired
    private ParserFactory parserFactory;

    @Autowired
    private ReconciliationService reconciliationService;

    @Autowired
    private ReconciliationReportGenerator reportGenerator;

    /*
     * =========================================================
     * Audit Logging
     * =========================================================
     */

    @Autowired
    private AuditLogService auditLogService;


    // =========================================================
    // Upload Page
    // =========================================================

    @GetMapping("/upload")
    public String uploadPage() {

        return "upload";
    }


    // =========================================================
    // Dashboard
    // =========================================================

    @GetMapping("/dashboard")
    public String dashboard(
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            HttpSession session,
            Model model) {

        // -----------------------------------------------------
        // Get Latest Reconciliation Result
        // -----------------------------------------------------

        ReconciliationResult result =
                (ReconciliationResult) session.getAttribute(
                        "lastReconciliationResult");


        String gatewayCode =
                (String) session.getAttribute(
                        "lastGatewayCode");


        String reportFileName =
                (String) session.getAttribute(
                        "lastReportFileName");


        // -----------------------------------------------------
        // Always initialize dashboard objects
        // -----------------------------------------------------

        ReconciliationSummary dashboardSummary =
                new ReconciliationSummary();


        List<ReconciliationRecord> dashboardRecords =
                new ArrayList<>();


        List<ReconciliationRecord> exceptionRecords =
                new ArrayList<>();


        // -----------------------------------------------------
        // No reconciliation available
        // -----------------------------------------------------

        if (result == null) {

            model.addAttribute(
                    "hasData",
                    false);

            model.addAttribute(
                    "summary",
                    dashboardSummary);

            model.addAttribute(
                    "records",
                    dashboardRecords);

            model.addAttribute(
                    "exceptionRecords",
                    exceptionRecords);

            model.addAttribute(
                    "gatewayCode",
                    "");

            model.addAttribute(
                    "gateway",
                    "");

            model.addAttribute(
                    "reportFileName",
                    null);

            model.addAttribute(
                    "fromDate",
                    fromDate);

            model.addAttribute(
                    "toDate",
                    toDate);

            return "dashboard";
        }


        // -----------------------------------------------------
        // Load Complete Reconciliation Records
        // -----------------------------------------------------

        if (result.getRecords() != null) {

            dashboardRecords =
                    new ArrayList<>(
                            result.getRecords());
        }


        // -----------------------------------------------------
        // Default Summary
        // -----------------------------------------------------

        if (result.getSummary() != null) {

            dashboardSummary =
                    result.getSummary();
        }


        // -----------------------------------------------------
        // Date Range Filter
        // -----------------------------------------------------

        if (hasValue(fromDate)
                || hasValue(toDate)) {

            LocalDate from =
                    parseDate(fromDate);

            LocalDate to =
                    parseDate(toDate);


            List<ReconciliationRecord> filteredRecords =
                    new ArrayList<>();


            for (ReconciliationRecord record :
                    dashboardRecords) {

                if (record == null) {
                    continue;
                }


                if (record.getApplicationRecord() == null) {
                    continue;
                }


                String transactionDate =
                        record.getApplicationRecord()
                                .getTransactionDate();


                LocalDate applicationDate =
                        parseDate(transactionDate);


                if (applicationDate == null) {
                    continue;
                }


                boolean afterFrom =
                        from == null
                                || !applicationDate.isBefore(from);


                boolean beforeTo =
                        to == null
                                || !applicationDate.isAfter(to);


                if (afterFrom && beforeTo) {

                    filteredRecords.add(record);
                }
            }


            dashboardRecords =
                    filteredRecords;


            dashboardSummary =
                    createFilteredSummary(
                            dashboardRecords,
                            gatewayCode);
        }


        // =====================================================
        // Exception Investigation Records
        // =====================================================

        exceptionRecords =
                dashboardRecords.stream()
                        .filter(record -> {

                            if (record == null) {
                                return false;
                            }


                            ReconciliationStatus status =
                                    record.getStatus();


                            return status ==
                                    ReconciliationStatus.MISSING_IN_GATEWAY

                                    ||

                                    status ==
                                            ReconciliationStatus.STATUS_MISMATCH

                                    ||

                                    status ==
                                            ReconciliationStatus.AMOUNT_MISMATCH;

                        })
                        .toList();


        // -----------------------------------------------------
        // Dashboard Data
        // -----------------------------------------------------

        model.addAttribute(
                "hasData",
                true);


        model.addAttribute(
                "summary",
                dashboardSummary);


        model.addAttribute(
                "records",
                dashboardRecords);


        model.addAttribute(
                "exceptionRecords",
                exceptionRecords);


        // -----------------------------------------------------
        // Gateway
        // -----------------------------------------------------

        model.addAttribute(
                "gatewayCode",
                gatewayCode);


        model.addAttribute(
                "gateway",
                gatewayCode);


        // -----------------------------------------------------
        // Report
        // -----------------------------------------------------

        model.addAttribute(
                "reportFileName",
                reportFileName);


        // -----------------------------------------------------
        // Preserve Date Filter
        // -----------------------------------------------------

        model.addAttribute(
                "fromDate",
                fromDate);


        model.addAttribute(
                "toDate",
                toDate);


        return "dashboard";
    }


    // =========================================================
    // Create Filtered Dashboard Summary
    // =========================================================

    private ReconciliationSummary createFilteredSummary(
            List<ReconciliationRecord> records,
            String gatewayCode) {

        ReconciliationSummary summary =
                new ReconciliationSummary();


        // -----------------------------------------------------
        // Gateway
        // -----------------------------------------------------

        summary.setGateway(
                gatewayCode);


        // -----------------------------------------------------
        // Vendor
        // -----------------------------------------------------

        if ("IDBI_GETEPAY".equals(gatewayCode)) {

            summary.setVendor(
                    "IDBI (GetePay)");

        } else if ("ICICI_TPSL".equals(gatewayCode)) {

            summary.setVendor(
                    "WEB-ICICI");

        } else if ("QR_COLLECTION".equals(gatewayCode)) {

            summary.setVendor(
                    "GETEPAY-QR");

        } else if ("ICICI_VIZPAY".equals(gatewayCode)) {

            summary.setVendor(
                    "ICICI (VIZPAY)");
        }


        // -----------------------------------------------------
        // Application Records
        // -----------------------------------------------------

        summary.setTotalApplicationRecords(
                records.size());


        int gatewayRecords = 0;

        int matched = 0;

        int missing = 0;

        int amountMismatch = 0;

        int statusMismatch = 0;

        int invalidKey = 0;


        // -----------------------------------------------------
        // Analyse Records
        // -----------------------------------------------------

        for (ReconciliationRecord record :
                records) {

            if (record == null) {
                continue;
            }


            // -------------------------------------------------
            // Gateway Record
            // -------------------------------------------------

            if (record.getGatewayRecord() != null) {

                gatewayRecords++;
            }


            // -------------------------------------------------
            // Reconciliation Key
            // -------------------------------------------------

            if (record.getReconciliationKey() == null
                    || record.getReconciliationKey()
                    .trim()
                    .isEmpty()) {

                invalidKey++;
            }


            // -------------------------------------------------
            // Reconciliation Status
            // -------------------------------------------------

            ReconciliationStatus status =
                    record.getStatus();


            if (status == null) {
                continue;
            }


            switch (status) {

                case MATCHED:

                    matched++;

                    break;


                case MISSING_IN_GATEWAY:

                    missing++;

                    break;


                case AMOUNT_MISMATCH:

                    amountMismatch++;

                    break;


                case STATUS_MISMATCH:

                    statusMismatch++;

                    break;


                case EXCEPTION:

                case DUPLICATE:

                    break;


                default:

                    break;
            }
        }


        // -----------------------------------------------------
        // Set Summary
        // -----------------------------------------------------

        summary.setTotalGatewayRecords(
                gatewayRecords);


        summary.setMatched(
                matched);


        summary.setMissingInGateway(
                missing);


        summary.setAmountMismatch(
                amountMismatch);


        summary.setStatusMismatch(
                statusMismatch);


        summary.setInvalidReconciliationKey(
                invalidKey);


        return summary;
    }


    // =========================================================
    // Date Parsing
    // =========================================================

    private LocalDate parseDate(
            String value) {

        if (!hasValue(value)) {
            return null;
        }


        String date =
                value.trim();


        List<DateTimeFormatter> formatters =
                List.of(

                        DateTimeFormatter.ofPattern(
                                "dd/MM/yyyy"),

                        DateTimeFormatter.ofPattern(
                                "dd-MM-yyyy"),

                        DateTimeFormatter.ofPattern(
                                "yyyy-MM-dd"),

                        DateTimeFormatter.ofPattern(
                                "dd/MM/uuuu"),

                        DateTimeFormatter.ofPattern(
                                "dd-MM-uuuu")
                );


        for (DateTimeFormatter formatter :
                formatters) {

            try {

                return LocalDate.parse(
                        date,
                        formatter);

            } catch (DateTimeParseException ignored) {

                // Try next format
            }
        }


        return null;
    }


    // =========================================================
    // String Validation
    // =========================================================

    private boolean hasValue(
            String value) {

        return value != null
                && !value.trim().isEmpty();
    }


    // =========================================================
    // Upload & Reconcile
    // =========================================================

    @PostMapping("/upload")
    public String uploadFiles(

            @RequestParam("applicationFile")
            MultipartFile applicationFile,

            @RequestParam("gatewayCode")
            String gatewayCode,

            @RequestParam("gatewayFile")
            MultipartFile gatewayFile,

            HttpSession session,

            RedirectAttributes redirectAttributes) {

        try {

            // =================================================
            // Validate Application File
            // =================================================

            if (applicationFile == null
                    || applicationFile.isEmpty()) {

                redirectAttributes.addFlashAttribute(
                        "message",
                        "Please select the Application file.");

                return "redirect:/upload";
            }


            // =================================================
            // Validate Gateway File
            // =================================================

            if (gatewayFile == null
                    || gatewayFile.isEmpty()) {

                redirectAttributes.addFlashAttribute(
                        "message",
                        "Please select the Gateway file.");

                return "redirect:/upload";
            }


            // =================================================
            // Validate Gateway
            // =================================================

            if (gatewayCode == null
                    || gatewayCode.trim().isEmpty()) {

                redirectAttributes.addFlashAttribute(
                        "message",
                        "Please select the Payment Gateway.");

                return "redirect:/upload";
            }


            // =================================================
            // Get Logged-in User
            // =================================================

            String username =
                    getCurrentUsername();


            // =================================================
            // Save Uploaded Files
            // =================================================

            Path applicationPath =
                    uploadService.saveFile(
                            applicationFile);


            Path gatewayPath =
                    uploadService.saveFile(
                            gatewayFile);


            // =================================================
            // Audit - File Upload
            // =================================================

            auditLogService.log(
                    username,
                    "FILE_UPLOAD",
                    "Application File: "
                            + applicationFile.getOriginalFilename()
                            + " | Gateway: "
                            + gatewayCode
                            + " | Gateway File: "
                            + gatewayFile.getOriginalFilename()
            );


            // =================================================
            // Identify Parser
            // =================================================

            System.out.println("--------------------------------");

            System.out.println(
                    "Selected Gateway : "
                            + gatewayCode);

            var parser =
                    parserFactory.getParser(
                            gatewayCode);

            System.out.println(
                    "Parser Selected : "
                            + parser.getClass()
                            .getSimpleName());

            System.out.println(
                    "Gateway File     : "
                            + gatewayPath);

            System.out.println("--------------------------------");


            // =================================================
            // Read Application File
            // =================================================

            List<ApplicationRecord> applicationRecords =
                    uploadService.readApplicationFile(
                            applicationPath);


            System.out.println(
                    "Application Records Loaded : "
                            + applicationRecords.size());


            // =================================================
            // Read Gateway File
            // =================================================

            List<? extends Reconcilable> gatewayRecords =
                    uploadService.readGatewayFile(
                            gatewayCode,
                            gatewayPath);


            System.out.println(
                    "Gateway Records Loaded : "
                            + gatewayRecords.size());


            // =================================================
            // Reconciliation
            // =================================================

            System.out.println("--------------------------------");

            System.out.println(
                    "Starting Reconciliation...");

            System.out.println("--------------------------------");


            ReconciliationResult reconciliationResult =
                    reconciliationService.reconcile(
                            applicationRecords,
                            gatewayRecords,
                            gatewayCode);


            // =================================================
            // Reconciliation Summary
            // =================================================

            System.out.println("--------------------------------");

            System.out.println(
                    "Reconciliation Completed");

            System.out.println("--------------------------------");


            int applicationCount =
                    reconciliationResult
                            .getSummary()
                            .getTotalApplicationRecords();

            int gatewayCount =
                    reconciliationResult
                            .getSummary()
                            .getTotalGatewayRecords();

            int matchedCount =
                    reconciliationResult
                            .getSummary()
                            .getMatched();

            int amountMismatchCount =
                    reconciliationResult
                            .getSummary()
                            .getAmountMismatch();

            int statusMismatchCount =
                    reconciliationResult
                            .getSummary()
                            .getStatusMismatch();

            int missingCount =
                    reconciliationResult
                            .getSummary()
                            .getMissingInGateway();

            int invalidKeyCount =
                    reconciliationResult
                            .getSummary()
                            .getInvalidReconciliationKey();


            System.out.println(
                    "Application Records : "
                            + applicationCount);


            System.out.println(
                    "Gateway Records     : "
                            + gatewayCount);


            System.out.println(
                    "Matched             : "
                            + matchedCount);


            System.out.println(
                    "Amount Mismatch     : "
                            + amountMismatchCount);


            System.out.println(
                    "Status Mismatch     : "
                            + statusMismatchCount);


            System.out.println(
                    "Missing in Gateway  : "
                            + missingCount);


            System.out.println(
                    "Invalid / Blank Key : "
                            + invalidKeyCount);


            System.out.println("--------------------------------");


            // =================================================
            // Audit - Reconciliation
            // =================================================

            auditLogService.log(
                    username,
                    "RECONCILIATION",
                    "Gateway: "
                            + gatewayCode
                            + " | Application Records: "
                            + applicationCount
                            + " | Gateway Records: "
                            + gatewayCount
                            + " | Matched: "
                            + matchedCount
                            + " | Missing in Gateway: "
                            + missingCount
                            + " | Status Mismatch: "
                            + statusMismatchCount
                            + " | Amount Mismatch: "
                            + amountMismatchCount
                            + " | Invalid / Blank Key: "
                            + invalidKeyCount
            );


            // =================================================
            // Generate Excel Report
            // =================================================

            System.out.println("--------------------------------");

            System.out.println(
                    "Generating Reconciliation Report...");

            System.out.println("--------------------------------");


            String reportPath =
                    reportGenerator.generateReport(
                            reconciliationResult,
                            gatewayCode);


            // =================================================
            // Extract Report File Name
            // =================================================

            String reportFileName =
                    Paths.get(reportPath)
                            .getFileName()
                            .toString();


            // =================================================
            // Store Latest Result in Session
            // =================================================

            session.setAttribute(
                    "lastReconciliationResult",
                    reconciliationResult);


            session.setAttribute(
                    "lastGatewayCode",
                    gatewayCode);


            session.setAttribute(
                    "lastReportFileName",
                    reportFileName);


            // =================================================
            // Pass Report Name to Upload Page
            // =================================================

            redirectAttributes.addFlashAttribute(
                    "reportFileName",
                    reportFileName);


            System.out.println(
                    "Report Generated : "
                            + reportPath);

            System.out.println("--------------------------------");


            // =================================================
            // Success Message
            // =================================================

            redirectAttributes.addFlashAttribute(
                    "message",
                    "Files uploaded and reconciliation completed successfully.");


        } catch (Exception e) {

            e.printStackTrace();


            redirectAttributes.addFlashAttribute(
                    "message",
                    "Upload Failed : "
                            + e.getMessage());
        }
        // =========================================================
        // After successful reconciliation
        // Open Dashboard directly
        // =========================================================

        return "redirect:/dashboard";
    }


    // =========================================================
    // Download Reconciliation Report
    // =========================================================

    @GetMapping("/download-report")
    public ResponseEntity<Resource> downloadReport(
            @RequestParam("file")
            String fileName) {

        try {

            Path reportsDirectory =
                    Paths.get("reports")
                            .toAbsolutePath()
                            .normalize();


            Path reportPath =
                    reportsDirectory
                            .resolve(fileName)
                            .normalize();


            // -------------------------------------------------
            // Security Validation
            // -------------------------------------------------

            if (!reportPath.startsWith(
                    reportsDirectory)) {

                return ResponseEntity
                        .badRequest()
                        .build();
            }


            // -------------------------------------------------
            // File Validation
            // -------------------------------------------------

            if (!Files.exists(reportPath)
                    || !Files.isRegularFile(reportPath)) {

                return ResponseEntity
                        .notFound()
                        .build();
            }


            // -------------------------------------------------
            // Create Resource
            // -------------------------------------------------

            Resource resource =
                    new FileSystemResource(
                            reportPath.toFile());


            // -------------------------------------------------
            // Audit - Report Download
            // -------------------------------------------------

            String username =
                    getCurrentUsername();


            auditLogService.log(
                    username,
                    "REPORT_DOWNLOAD",
                    "Report: "
                            + reportPath
                            .getFileName()
                            .toString()
            );


            // -------------------------------------------------
            // Return Excel File
            // -------------------------------------------------

            return ResponseEntity
                    .ok()
                    .contentType(
                            MediaType.parseMediaType(
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\""
                                    + reportPath
                                    .getFileName()
                                    + "\"")
                    .body(resource);


        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .build();
        }
    }


    // =========================================================
    // Get Current Logged-in Username
    // =========================================================

    private String getCurrentUsername() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getName() != null
                && !authentication.getName()
                .trim()
                .isEmpty()) {

            return authentication.getName();
        }


        return "UNKNOWN";
    }
}