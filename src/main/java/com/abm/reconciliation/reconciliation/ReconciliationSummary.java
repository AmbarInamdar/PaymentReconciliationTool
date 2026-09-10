package com.abm.reconciliation.reconciliation;

public class ReconciliationSummary {

    private String gateway;
    private String vendor;

    private int totalApplicationRecords;

    private int totalGatewayRecords;

    private int matched;

    private int missingInGateway;

    private int amountMismatch;

    private int statusMismatch;

    private int duplicate;

    private int exception;

    private int invalidReconciliationKey;

    public String getGateway() {
        return gateway;
    }

    public void setGateway(String gateway) {
        this.gateway = gateway;
    }

    public String getVendor() {
        return vendor;
    }

    public void setVendor(String vendor) {
        this.vendor = vendor;
    }

    public int getTotalApplicationRecords() {
        return totalApplicationRecords;
    }

    public void setTotalApplicationRecords(int totalApplicationRecords) {
        this.totalApplicationRecords = totalApplicationRecords;
    }

    public int getTotalGatewayRecords() {
        return totalGatewayRecords;
    }

    public void setTotalGatewayRecords(int totalGatewayRecords) {
        this.totalGatewayRecords = totalGatewayRecords;
    }

    public int getMatched() {
        return matched;
    }

    public void setMatched(int matched) {
        this.matched = matched;
    }

    public int getMissingInGateway() {
        return missingInGateway;
    }

    public void setMissingInGateway(int missingInGateway) {
        this.missingInGateway = missingInGateway;
    }

    public int getAmountMismatch() {
        return amountMismatch;
    }

    public void setAmountMismatch(int amountMismatch) {
        this.amountMismatch = amountMismatch;
    }

    public int getStatusMismatch() {
        return statusMismatch;
    }

    public void setStatusMismatch(int statusMismatch) {
        this.statusMismatch = statusMismatch;
    }

    public int getDuplicate() {
        return duplicate;
    }

    public void setDuplicate(int duplicate) {
        this.duplicate = duplicate;
    }

    public int getException() {
        return exception;
    }

    public void setException(int exception) {
        this.exception = exception;
    }

    public int getInvalidReconciliationKey() {
        return invalidReconciliationKey;
    }

    public void setInvalidReconciliationKey(int invalidReconciliationKey) {
        this.invalidReconciliationKey = invalidReconciliationKey;
    }
}