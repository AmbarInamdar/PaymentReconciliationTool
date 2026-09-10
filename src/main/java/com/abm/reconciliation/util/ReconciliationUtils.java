package com.abm.reconciliation.util;

import java.math.BigDecimal;

public class ReconciliationUtils {

    // =========================================================
    // AMOUNT MATCHING
    // =========================================================

    public static boolean isAmountMatched(
            String applicationAmount,
            String gatewayAmount) {

        if (applicationAmount == null
                || gatewayAmount == null) {

            return false;
        }

        try {

            return new BigDecimal(
                    applicationAmount.trim()
            ).compareTo(
                    new BigDecimal(
                            gatewayAmount.trim()
                    )
            ) == 0;

        } catch (Exception e) {

            return false;
        }
    }


    // =========================================================
    // STATUS NORMALIZATION
    // =========================================================

    public static String normalizeStatus(String status) {

        if (status == null) {
            return "";
        }

        String value = status.trim().toUpperCase();

        /*
         * Normalize TPSL status variation.
         *
         * Application may contain:
         * USER ABORTE
         *
         * Gateway may contain:
         * USER ABORTED
         */

        if (value.equals("USER ABORTE")) {
            return "USER ABORTED";
        }

        return value;
    }


    // =========================================================
    // STATUS MATCHING
    // =========================================================

    public static boolean isStatusMatched(
            String applicationStatus,
            String gatewayStatus) {

        String app =
                normalizeStatus(applicationStatus);

        String gateway =
                normalizeStatus(gatewayStatus);


        // -----------------------------------------------------
        // Rule 1: Exact Status Match
        // -----------------------------------------------------

        if (app.equals(gateway)) {
            return true;
        }


        // -----------------------------------------------------
        // Rule 2: FAILURE Business Rule
        //
        // Application:
        // FAILURE
        //
        // Gateway:
        // FAILED
        // INITIATED
        // FULLY REFUND
        // -----------------------------------------------------

        if (app.equals("FAILURE")
                && (
                gateway.equals("FAILED")
                        || gateway.equals("INITIATED")
                        || gateway.equals("FULLY REFUND")
        )) {

            return true;
        }


        // -----------------------------------------------------
        // Rule 3: PENDING Business Rule
        //
        // Application:
        // PENDING
        //
        // Gateway:
        // FAILED
        // -----------------------------------------------------

        if (app.equals("PENDING")
                && gateway.equals("FAILED")) {

            return true;
        }


        // -----------------------------------------------------
        // Rule 4: TPSL Business Rules
        // -----------------------------------------------------

        // FAILED + USER ABORTED = MATCHED
        if (app.equals("FAILED")
                && gateway.equals("USER ABORTED")) {

            return true;
        }


        // NOTFOUND + USER ABORTED = MATCHED
        if (app.equals("NOTFOUND")
                && gateway.equals("USER ABORTED")) {

            return true;
        }


        // NOTFOUND + FAILED = MATCHED
        if (app.equals("NOTFOUND")
                && gateway.equals("FAILED")) {

            return true;
        }


        // NOTFOUND + ABORTED = MATCHED
        if (app.equals("NOTFOUND")
                && gateway.equals("ABORTED")) {

            return true;
        }


        // -----------------------------------------------------
        // Rule 5: QR Collection Business Rules
        // -----------------------------------------------------

        // SUCCESS + RECEIPTGENERATED = MATCHED
        if (app.equals("SUCCESS")
                && gateway.equals("RECEIPTGENERATED")) {

            return true;
        }


        // -----------------------------------------------------
        // No Matching Business Rule
        // -----------------------------------------------------

        return false;
    }


    // =========================================================
    // SPECIAL STATUS MATCHING
    // =========================================================

    public static boolean isSpecialStatusMatched(
            String applicationStatus,
            String gatewayStatus) {

        String app =
                normalizeStatus(applicationStatus);

        String gateway =
                normalizeStatus(gatewayStatus);


        // -----------------------------------------------------
        // Special Business Rule
        //
        // PENDING + FAILED = MATCHED
        //
        // This rule is checked before amount comparison
        // in ReconciliationService.
        // -----------------------------------------------------

        if (app.equals("PENDING")
                && gateway.equals("FAILED")) {

            return true;
        }

        return false;
    }
}