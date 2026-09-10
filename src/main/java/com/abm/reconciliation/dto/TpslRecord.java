package com.abm.reconciliation.dto;

import com.abm.reconciliation.common.Reconcilable;

public class TpslRecord implements Reconcilable {

    private String bankName;
    private String transactionId;
    private String smTxnId;
    private String amount;
    private String transactionDate;
    private String status;
    private String merchantId;

    @Override
    public String getReconciliationKey() {
        return smTxnId;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getSmTxnId() {
        return smTxnId;
    }

    public void setSmTxnId(String smTxnId) {
        this.smTxnId = smTxnId;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(String transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }
}