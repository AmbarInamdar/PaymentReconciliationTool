package com.abm.reconciliation.dto;

import com.abm.reconciliation.common.Reconcilable;

public class VizpayRecord implements Reconcilable {

    private String transactionId;
    private String transactionDate;
    private String amount;
    private String transactionStatus;
    private String orderId;

    @Override
    public String getReconciliationKey() {
        return orderId;
    }

    @Override
    public String getAmount() {
        return amount;
    }

    @Override
    public String getStatus() {
        return transactionStatus;
    }

    @Override
    public String getTransactionDate() {
        return transactionDate;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public void setTransactionDate(String transactionDate) {
        this.transactionDate = transactionDate;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
}