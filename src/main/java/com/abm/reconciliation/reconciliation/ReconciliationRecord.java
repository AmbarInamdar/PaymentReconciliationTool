package com.abm.reconciliation.reconciliation;

import com.abm.reconciliation.common.Reconcilable;
import com.abm.reconciliation.dto.ApplicationRecord;

public class ReconciliationRecord {

    // Common business key
    private String reconciliationKey;

    // Application record
    private ApplicationRecord applicationRecord;

    // Gateway record - IDBI / TPSL / QR / future gateway
    private Reconcilable gatewayRecord;

    // Result
    private ReconciliationStatus status;

    // Remarks
    private String remarks;


    public String getReconciliationKey() {
        return reconciliationKey;
    }

    public void setReconciliationKey(String reconciliationKey) {
        this.reconciliationKey = reconciliationKey;
    }


    public ApplicationRecord getApplicationRecord() {
        return applicationRecord;
    }

    public void setApplicationRecord(ApplicationRecord applicationRecord) {
        this.applicationRecord = applicationRecord;
    }


    public Reconcilable getGatewayRecord() {
        return gatewayRecord;
    }

    public void setGatewayRecord(Reconcilable gatewayRecord) {
        this.gatewayRecord = gatewayRecord;
    }


    public ReconciliationStatus getStatus() {
        return status;
    }

    public void setStatus(ReconciliationStatus status) {
        this.status = status;
    }


    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}