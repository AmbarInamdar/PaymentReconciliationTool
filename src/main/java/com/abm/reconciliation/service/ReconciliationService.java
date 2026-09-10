package com.abm.reconciliation.service;

import com.abm.reconciliation.common.Reconcilable;
import com.abm.reconciliation.dto.ApplicationRecord;
import com.abm.reconciliation.reconciliation.ReconciliationRecord;
import com.abm.reconciliation.reconciliation.ReconciliationResult;
import com.abm.reconciliation.reconciliation.ReconciliationStatus;
import com.abm.reconciliation.reconciliation.ReconciliationSummary;
import com.abm.reconciliation.util.ReconciliationUtils;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReconciliationService {


    // =========================================================
    // Reconciliation
    // =========================================================

    public ReconciliationResult reconcile(
            List<ApplicationRecord> applicationRecords,
            List<? extends Reconcilable> gatewayRecords,
            String gatewayCode) {


        // =====================================================
        // Filter Application Records for Selected Gateway
        // =====================================================

        List<ApplicationRecord> filteredApplicationRecords =
                applicationRecords.stream()
                        .filter(record ->
                                isApplicationRecordForGateway(
                                        record,
                                        gatewayCode))
                        .toList();


        System.out.println("--------------------------------");
        System.out.println(
                gatewayCode + " Application Filter");
        System.out.println("--------------------------------");


        System.out.println(
                "Application Records Before Filter : "
                        + applicationRecords.size());


        System.out.println(
                "Application Records After Filter  : "
                        + filteredApplicationRecords.size());


        // =====================================================
        // Display Application Vendor Values
        // =====================================================

        System.out.println("--------------------------------");
        System.out.println(
                "Application Vendor Values");
        System.out.println("--------------------------------");


        applicationRecords.stream()
                .map(ApplicationRecord::getVendor)
                .filter(vendor ->
                        vendor != null
                                && !vendor.trim().isEmpty())
                .distinct()
                .forEach(vendor ->
                        System.out.println(
                                "Vendor : [" + vendor + "]"));


        System.out.println("--------------------------------");


        // =====================================================
        // Create Result Objects
        // =====================================================

        ReconciliationSummary summary =
                new ReconciliationSummary();

        ReconciliationResult result =
                new ReconciliationResult();


        // =====================================================
        // Summary Information
        // =====================================================

        summary.setGateway(
                gatewayCode);

        summary.setVendor(
                getVendorName(gatewayCode));


        summary.setTotalApplicationRecords(
                filteredApplicationRecords.size());

        summary.setTotalGatewayRecords(
                gatewayRecords.size());


        // =====================================================
        // Gateway Lookup Map
        // =====================================================

        Map<String, Reconcilable> gatewayMap =
                new HashMap<>();


        for (Reconcilable record :
                gatewayRecords) {

            String key =
                    record.getReconciliationKey();


            if (key != null
                    && !key.trim().isEmpty()) {

                gatewayMap.put(
                        key.trim(),
                        record);
            }
        }


        // =====================================================
        // Counters
        // =====================================================

        int matched = 0;

        int missing = 0;

        int amountMismatch = 0;

        int statusMismatch = 0;

        int invalidReconciliationKey = 0;


        // =====================================================
        // Process Application Records
        // =====================================================

        for (ApplicationRecord applicationRecord :
                filteredApplicationRecords) {


            String key =
                    applicationRecord
                            .getReconciliationKey();


            // =================================================
            // Invalid / Blank Key
            // =================================================

            if (key == null
                    || key.trim().isEmpty()) {

                System.out.println("--------------------------------");
                System.out.println(
                        "INVALID / BLANK RECONCILIATION KEY");
                System.out.println("--------------------------------");

                System.out.println(
                        "Reconciliation Key : [" + key + "]");

                System.out.println(
                        "Application Amount : "
                                + applicationRecord.getAmount());

                System.out.println(
                        "Application Status : "
                                + applicationRecord.getStatus());

                System.out.println("--------------------------------");


                invalidReconciliationKey++;


                ReconciliationRecord reconciliationRecord =
                        new ReconciliationRecord();

                reconciliationRecord.setReconciliationKey(
                        key);

                reconciliationRecord.setApplicationRecord(
                        applicationRecord);

                reconciliationRecord.setGatewayRecord(
                        null);

                reconciliationRecord.setStatus(
                        ReconciliationStatus.EXCEPTION);

                reconciliationRecord.setRemarks(
                        "Invalid or blank reconciliation key. Requires investigation.");


                result.getRecords().add(
                        reconciliationRecord);

                continue;
            }


            // =================================================
            // Find Gateway Record
            // =================================================

            Reconcilable gatewayRecord =
                    gatewayMap.get(
                            key.trim());


            // =================================================
            // Create Reconciliation Record
            // =================================================

            ReconciliationRecord reconciliationRecord =
                    new ReconciliationRecord();


            reconciliationRecord.setReconciliationKey(
                    key.trim());

            reconciliationRecord.setApplicationRecord(
                    applicationRecord);

            reconciliationRecord.setGatewayRecord(
                    gatewayRecord);


            // =================================================
            // Rule 1 - Missing in Gateway
            // =================================================

            if (gatewayRecord == null) {

                reconciliationRecord.setStatus(
                        ReconciliationStatus.MISSING_IN_GATEWAY);


                reconciliationRecord.setRemarks(
                        "Transaction not found in gateway file. Requires client investigation.");


                missing++;


            }

            // =================================================
            // Rule 2 - Special Status Match
            // =================================================

            else if (ReconciliationUtils.isSpecialStatusMatched(
                    applicationRecord.getStatus(),
                    gatewayRecord.getStatus())) {


                reconciliationRecord.setStatus(
                        ReconciliationStatus.MATCHED);


                reconciliationRecord.setRemarks(
                        "Application and gateway transaction matched successfully.");


                matched++;


            }

            // =================================================
            // Rule 3 - Amount Mismatch
            // =================================================

            else if (!ReconciliationUtils.isAmountMatched(
                    applicationRecord.getAmount(),
                    gatewayRecord.getAmount())) {


                reconciliationRecord.setStatus(
                        ReconciliationStatus.AMOUNT_MISMATCH);


                reconciliationRecord.setRemarks(
                        "Application and gateway amounts differ. Requires investigation.");


                amountMismatch++;


            }

            // =================================================
            // Rule 4 - Status Mismatch
            // =================================================

            else if (!ReconciliationUtils.isStatusMatched(
                    applicationRecord.getStatus(),
                    gatewayRecord.getStatus())) {


                reconciliationRecord.setStatus(
                        ReconciliationStatus.STATUS_MISMATCH);


                reconciliationRecord.setRemarks(
                        "Application and gateway statuses differ. Requires investigation.");


                statusMismatch++;


            }

            // =================================================
            // Rule 5 - Matched
            // =================================================

            else {

                reconciliationRecord.setStatus(
                        ReconciliationStatus.MATCHED);


                reconciliationRecord.setRemarks(
                        "Application and gateway transaction matched successfully.");


                matched++;
            }


            // =================================================
            // Add Record to Result
            // =================================================

            result.getRecords().add(
                    reconciliationRecord);
        }


        // =====================================================
        // Set Summary
        // =====================================================

        summary.setMatched(
                matched);

        summary.setMissingInGateway(
                missing);

        summary.setAmountMismatch(
                amountMismatch);

        summary.setStatusMismatch(
                statusMismatch);

        summary.setInvalidReconciliationKey(
                invalidReconciliationKey);


        // =====================================================
        // Attach Summary
        // =====================================================

        result.setSummary(
                summary);


        // =====================================================
        // Console Summary
        // =====================================================

        System.out.println("--------------------------------");
        System.out.println(
                "Reconciliation Completed");
        System.out.println("--------------------------------");

        System.out.println(
                "Application Records : "
                        + filteredApplicationRecords.size());

        System.out.println(
                "Gateway Records     : "
                        + gatewayRecords.size());

        System.out.println(
                "Matched             : "
                        + matched);

        System.out.println(
                "Amount Mismatch     : "
                        + amountMismatch);

        System.out.println(
                "Status Mismatch     : "
                        + statusMismatch);

        System.out.println(
                "Missing in Gateway  : "
                        + missing);

        System.out.println(
                "Invalid / Blank Key : "
                        + invalidReconciliationKey);

        System.out.println("--------------------------------");


        return result;
    }


    // =========================================================
    // Gateway Application Filter
    // =========================================================

    private boolean isApplicationRecordForGateway(
            ApplicationRecord record,
            String gatewayCode) {


        if (record == null) {
            return false;
        }


        String vendor =
                record.getVendor();


        if (vendor == null) {
            return false;
        }


        vendor =
                vendor.trim();


        if ("QR_COLLECTION".equals(gatewayCode)) {

            return vendor.equalsIgnoreCase(
                    "GETEPAY-QR");
        }


        if ("IDBI_GETEPAY".equals(gatewayCode)) {

            return vendor.equalsIgnoreCase(
                    "IDBI (GetePay)");
        }


        if ("ICICI_TPSL".equals(gatewayCode)) {

            return vendor.equalsIgnoreCase(
                    "WEB-ICICI");
        }


        if ("ICICI_VIZPAY".equals(gatewayCode)) {

            return vendor.equalsIgnoreCase(
                    "ICICI (VIZPAY)");
        }


        return false;
    }


    // =========================================================
    // Vendor Name
    // =========================================================

    private String getVendorName(
            String gatewayCode) {


        if ("IDBI_GETEPAY".equals(gatewayCode)) {

            return "IDBI (GetePay)";
        }


        if ("ICICI_TPSL".equals(gatewayCode)) {

            return "WEB-ICICI";
        }


        if ("QR_COLLECTION".equals(gatewayCode)) {

            return "GETEPAY-QR";
        }


        if ("ICICI_VIZPAY".equals(gatewayCode)) {

            return "ICICI (VIZPAY)";
        }


        return gatewayCode;
    }
}