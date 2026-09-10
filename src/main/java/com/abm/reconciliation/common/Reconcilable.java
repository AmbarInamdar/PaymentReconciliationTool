package com.abm.reconciliation.common;

public interface Reconcilable {

    String getReconciliationKey();

    String getAmount();

    String getStatus();

    String getTransactionDate();
}