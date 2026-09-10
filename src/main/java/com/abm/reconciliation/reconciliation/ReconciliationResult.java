package com.abm.reconciliation.reconciliation;

import java.util.ArrayList;
import java.util.List;

public class ReconciliationResult {

    private ReconciliationSummary summary;

    private List<ReconciliationRecord> records = new ArrayList<>();

    public ReconciliationSummary getSummary() {
        return summary;
    }

    public void setSummary(ReconciliationSummary summary) {
        this.summary = summary;
    }

    public List<ReconciliationRecord> getRecords() {
        return records;
    }

    public void setRecords(List<ReconciliationRecord> records) {
        this.records = records;
    }
}