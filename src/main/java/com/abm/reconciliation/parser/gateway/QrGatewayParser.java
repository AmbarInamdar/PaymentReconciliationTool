package com.abm.reconciliation.parser.gateway;

import com.abm.reconciliation.dto.QrRecord;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@Component
public class QrGatewayParser extends AbstractGatewayParser<QrRecord> {

    @Override
    public List<QrRecord> parse(Path filePath) throws Exception {

        validateFile(filePath);

        String fileName = filePath.getFileName()
                .toString()
                .toLowerCase();

        if (fileName.endsWith(".csv")) {
            return parseCsv(filePath);
        }

        if (fileName.endsWith(".xls")
                || fileName.endsWith(".xlsx")) {

            return parseExcel(filePath);
        }

        throw new IllegalArgumentException(
                "Unsupported QR file format: " + fileName);
    }

    // =========================================================
    // Excel Parser
    // =========================================================

    private List<QrRecord> parseExcel(Path filePath)
            throws IOException {

        List<QrRecord> records = new ArrayList<>();

        try (FileInputStream inputStream =
                     new FileInputStream(filePath.toFile());
             Workbook workbook =
                     WorkbookFactory.create(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);

            if (sheet == null) {
                return records;
            }

            DataFormatter formatter = new DataFormatter();

            Row headerRow = sheet.getRow(0);

            if (headerRow == null) {
                return records;
            }

            Map<String, Integer> columns =
                    createColumnMap(headerRow, formatter);

            for (int rowIndex = 1;
                 rowIndex <= sheet.getLastRowNum();
                 rowIndex++) {

                Row row = sheet.getRow(rowIndex);

                if (row == null) {
                    continue;
                }

                String transactionId =
                        getCellValue(row, columns,
                                "transaction id", formatter);

                if (transactionId.isBlank()) {
                    continue;
                }

                QrRecord record = createRecord(
                        row,
                        columns,
                        formatter);

                records.add(record);
            }
        }

        return resolveDuplicateRecords(records);
    }

    // =========================================================
    // CSV Parser
    // =========================================================

    private List<QrRecord> parseCsv(Path filePath)
            throws IOException {

        List<QrRecord> records = new ArrayList<>();

        try (BufferedReader reader =
                     Files.newBufferedReader(filePath)) {

            String headerLine = reader.readLine();

            if (headerLine == null) {
                return records;
            }

            List<String> headers =
                    parseCsvLine(headerLine);

            Map<String, Integer> columns =
                    createCsvColumnMap(headers);

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                List<String> values =
                        parseCsvLine(line);

                String transactionId =
                        getCsvValue(
                                values,
                                columns,
                                "transaction id");

                if (transactionId.isBlank()) {
                    continue;
                }

                QrRecord record = new QrRecord();

                record.setTransactionDate(
                        getCsvValue(
                                values,
                                columns,
                                "transaction date"));

                record.setTransactionId(transactionId);

                record.setConsumerId(
                        getCsvValue(
                                values,
                                columns,
                                "consumer id"));

                record.setService(
                        getCsvValue(
                                values,
                                columns,
                                "service"));

                record.setUtr(
                        getCsvValue(
                                values,
                                columns,
                                "utr"));

                record.setReceiptNo(
                        getCsvValue(
                                values,
                                columns,
                                "receipt no."));

                record.setReceiptDate(
                        getCsvValue(
                                values,
                                columns,
                                "receipt date"));

                record.setAmount(
                        normalizeAmount(
                                getCsvValue(
                                        values,
                                        columns,
                                        "amount")));

                record.setStatus(
                        getCsvValue(
                                values,
                                columns,
                                "status"));

                records.add(record);
            }
        }

        return resolveDuplicateRecords(records);
    }

    // =========================================================
    // Create QR Record from Excel
    // =========================================================

    private QrRecord createRecord(
            Row row,
            Map<String, Integer> columns,
            DataFormatter formatter) {

        QrRecord record = new QrRecord();

        record.setTransactionDate(
                getCellValue(
                        row,
                        columns,
                        "transaction date",
                        formatter));

        record.setTransactionId(
                getCellValue(
                        row,
                        columns,
                        "transaction id",
                        formatter));

        record.setConsumerId(
                getCellValue(
                        row,
                        columns,
                        "consumer id",
                        formatter));

        record.setService(
                getCellValue(
                        row,
                        columns,
                        "service",
                        formatter));

        record.setUtr(
                getCellValue(
                        row,
                        columns,
                        "utr",
                        formatter));

        record.setReceiptNo(
                getCellValue(
                        row,
                        columns,
                        "receipt no.",
                        formatter));

        record.setReceiptDate(
                getCellValue(
                        row,
                        columns,
                        "receipt date",
                        formatter));

        record.setAmount(
                normalizeAmount(
                        getCellValue(
                                row,
                                columns,
                                "amount",
                                formatter)));

        record.setStatus(
                getCellValue(
                        row,
                        columns,
                        "status",
                        formatter));

        return record;
    }

    // =========================================================
    // Excel Header Map
    // =========================================================

    private Map<String, Integer> createColumnMap(
            Row headerRow,
            DataFormatter formatter) {

        Map<String, Integer> columns =
                new HashMap<>();

        for (Cell cell : headerRow) {

            String header =
                    formatter.formatCellValue(cell)
                            .trim()
                            .toLowerCase();

            if (!header.isBlank()) {
                columns.put(header, cell.getColumnIndex());
            }
        }

        return columns;
    }

    // =========================================================
    // Excel Cell Value
    // =========================================================

    private String getCellValue(
            Row row,
            Map<String, Integer> columns,
            String columnName,
            DataFormatter formatter) {

        Integer columnIndex =
                columns.get(columnName);

        if (columnIndex == null) {
            return "";
        }

        Cell cell =
                row.getCell(columnIndex);

        if (cell == null) {
            return "";
        }

        return formatter
                .formatCellValue(cell)
                .trim();
    }

    // =========================================================
    // CSV Header Map
    // =========================================================

    private Map<String, Integer> createCsvColumnMap(
            List<String> headers) {

        Map<String, Integer> columns =
                new HashMap<>();

        for (int i = 0;
             i < headers.size();
             i++) {

            String header =
                    headers.get(i)
                            .trim()
                            .toLowerCase();

            if (!header.isBlank()) {
                columns.put(header, i);
            }
        }

        return columns;
    }

    // =========================================================
    // CSV Value
    // =========================================================

    private String getCsvValue(
            List<String> values,
            Map<String, Integer> columns,
            String columnName) {

        Integer index =
                columns.get(columnName);

        if (index == null
                || index >= values.size()) {

            return "";
        }

        return values.get(index)
                .trim();
    }

    // =========================================================
    // Amount Normalization
    // =========================================================

    private String normalizeAmount(String amount) {

        if (amount == null
                || amount.isBlank()) {

            return "";
        }

        return amount
                .trim()
                .replace("Rs.", "")
                .replace("Rs", "")
                .replace(",", "")
                .trim();
    }

    // =========================================================
    // CSV Line Parser
    // =========================================================

    private List<String> parseCsvLine(String line) {

        List<String> values =
                new ArrayList<>();

        StringBuilder current =
                new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0;
             i < line.length();
             i++) {

            char character =
                    line.charAt(i);

            if (character == '"') {

                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    current.append('"');
                    i++;

                } else {

                    insideQuotes =
                            !insideQuotes;
                }

            } else if (character == ','
                    && !insideQuotes) {

                values.add(
                        current.toString());

                current.setLength(0);

            } else {

                current.append(character);
            }
        }

        values.add(
                current.toString());

        return values;
    }

    // =========================================================
// Resolve Duplicate QR Transaction IDs
// =========================================================

    private List<QrRecord> resolveDuplicateRecords(
            List<QrRecord> records) {

        Map<String, QrRecord> recordMap =
                new LinkedHashMap<>();

        for (QrRecord record : records) {

            if (record == null) {
                continue;
            }

            String transactionId =
                    record.getTransactionId();

            if (transactionId == null
                    || transactionId.trim().isEmpty()) {
                continue;
            }

            String key =
                    transactionId.trim();

            QrRecord existing =
                    recordMap.get(key);

            // First occurrence
            if (existing == null) {

                recordMap.put(key, record);
                continue;
            }

            String existingStatus =
                    existing.getStatus() == null
                            ? ""
                            : existing.getStatus()
                            .trim()
                            .toUpperCase();

            String currentStatus =
                    record.getStatus() == null
                            ? ""
                            : record.getStatus()
                            .trim()
                            .toUpperCase();

            // =====================================================
            // ReceiptGenerated has priority over Failed
            // =====================================================

            if (currentStatus.equals("RECEIPTGENERATED")
                    && existingStatus.equals("FAILED")) {

                recordMap.put(key, record);
            }

            // If existing record is ReceiptGenerated,
            // keep it and ignore Failed.
        }

        List<QrRecord> resolvedRecords =
                new ArrayList<>(
                        recordMap.values());

        System.out.println("--------------------------------");
        System.out.println(
                "QR Records Before Duplicate Resolution : "
                        + records.size());

        System.out.println(
                "QR Records After Duplicate Resolution  : "
                        + resolvedRecords.size());

        System.out.println(
                "QR Duplicate Records Removed            : "
                        + (records.size()
                        - resolvedRecords.size()));

        System.out.println("--------------------------------");

        return resolvedRecords;
    }

}