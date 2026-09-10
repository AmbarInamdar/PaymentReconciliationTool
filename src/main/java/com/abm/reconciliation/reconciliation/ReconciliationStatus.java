package com.abm.reconciliation.reconciliation;

public enum ReconciliationStatus {

    MATCHED,

    MISSING_IN_GATEWAY,

    AMOUNT_MISMATCH,

    STATUS_MISMATCH,

    DUPLICATE,

    EXCEPTION
}