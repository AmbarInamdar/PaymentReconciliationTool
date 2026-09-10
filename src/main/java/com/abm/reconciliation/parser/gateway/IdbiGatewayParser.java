package com.abm.reconciliation.parser.gateway;

import com.abm.reconciliation.dto.IdbiRecord;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class IdbiGatewayParser
        extends AbstractGatewayParser<IdbiRecord> {

    @Override
    public List<IdbiRecord> parse(Path filePath) throws Exception {

        validateFile(filePath);

        String extension = getFileExtension(filePath);

        System.out.println("--------------------------------");
        System.out.println("IDBI File Parser");
        System.out.println("File            : " + filePath);
        System.out.println("File Extension  : " + extension);
        System.out.println("--------------------------------");

        if ("csv".equalsIgnoreCase(extension)) {

            System.out.println("Reading IDBI CSV file...");

            return parseCsv(filePath);
        }

        if ("xls".equalsIgnoreCase(extension)
                || "xlsx".equalsIgnoreCase(extension)) {

            System.out.println("Reading IDBI Excel file...");

            return parseExcel(filePath);
        }

        throw new IllegalArgumentException(
                "Unsupported IDBI file format: " + extension
                        + ". Allowed formats are CSV, XLS and XLSX.");
    }

    // ============================================================
    // EXCEL PARSER
    // Supports .xls and .xlsx
    // ============================================================

    private List<IdbiRecord> parseExcel(Path filePath)
            throws Exception {

        List<IdbiRecord> records = new ArrayList<>();

        try (FileInputStream inputStream =
                     new FileInputStream(filePath.toFile());

             Workbook workbook =
                     WorkbookFactory.create(inputStream)) {

            System.out.println(
                    "Excel Sheet Count : "
                            + workbook.getNumberOfSheets());

            Sheet sheet = findIdbiSheet(workbook);

            if (sheet == null) {

                throw new IllegalArgumentException(
                        "IDBI transaction sheet not found in Excel file.");
            }

            System.out.println(
                    "Sheet Name        : "
                            + sheet.getSheetName());

            System.out.println(
                    "Total Rows        : "
                            + sheet.getPhysicalNumberOfRows());

            DataFormatter formatter = new DataFormatter();

            // ----------------------------------------------------
            // Find Header Row
            // ----------------------------------------------------

            Row headerRow = findHeaderRow(sheet, formatter);

            if (headerRow == null) {

                throw new IllegalArgumentException(
                        "Header row not found in IDBI Excel file.");
            }

            Map<String, Integer> columnMap =
                    createColumnMap(headerRow, formatter);

            printColumnMap(columnMap);

            // ----------------------------------------------------
            // Read Data
            // ----------------------------------------------------

            for (int rowIndex =
                 headerRow.getRowNum() + 1;
                 rowIndex <= sheet.getLastRowNum();
                 rowIndex++) {

                Row row = sheet.getRow(rowIndex);

                if (row == null) {
                    continue;
                }

                IdbiRecord record =
                        createRecordFromExcelRow(
                                row,
                                columnMap,
                                formatter);

                if (record != null) {
                    records.add(record);
                }
            }
        }

        System.out.println(
                "IDBI Excel Records Parsed : "
                        + records.size());

        printFirstRecord(records);

        return records;
    }

    // ============================================================
    // CSV PARSER
    // ============================================================

    private List<IdbiRecord> parseCsv(Path filePath)
            throws Exception {

        List<IdbiRecord> records = new ArrayList<>();

        try (BufferedReader reader =
                     Files.newBufferedReader(
                             filePath,
                             StandardCharsets.UTF_8)) {

            String line;

            boolean headerFound = false;

            Map<String, Integer> columnMap =
                    new HashMap<>();

            int rowNumber = 0;

            while ((line = reader.readLine()) != null) {

                rowNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> values =
                        parseCsvLine(line);

                // ------------------------------------------------
                // First non-empty row = Header
                // ------------------------------------------------

                if (!headerFound) {

                    columnMap =
                            createColumnMap(values);

                    headerFound = true;

                    System.out.println(
                            "CSV Header Row : "
                                    + rowNumber);

                    printColumnMap(columnMap);

                    continue;
                }

                // ------------------------------------------------
                // Read Data Row
                // ------------------------------------------------

                IdbiRecord record =
                        createRecordFromCsvRow(
                                values,
                                columnMap);

                if (record != null) {
                    records.add(record);
                }
            }
        }

        System.out.println(
                "IDBI CSV Records Parsed : "
                        + records.size());

        printFirstRecord(records);

        return records;
    }

    // ============================================================
    // FIND IDBI SHEET
    // ============================================================

    private Sheet findIdbiSheet(Workbook workbook) {

        // First try the known IDBI sheet name
        for (int i = 0;
             i < workbook.getNumberOfSheets();
             i++) {

            Sheet sheet = workbook.getSheetAt(i);

            if (sheet.getSheetName()
                    .toLowerCase()
                    .contains("idbi")) {

                return sheet;
            }
        }

        // If not found, use first sheet
        if (workbook.getNumberOfSheets() > 0) {

            return workbook.getSheetAt(0);
        }

        return null;
    }

    // ============================================================
    // FIND HEADER ROW
    // ============================================================

    private Row findHeaderRow(
            Sheet sheet,
            DataFormatter formatter) {

        for (Row row : sheet) {

            if (row == null) {
                continue;
            }

            int populatedCells = 0;

            for (Cell cell : row) {

                String value =
                        formatter.formatCellValue(cell);

                if (value != null
                        && !value.trim().isEmpty()) {

                    populatedCells++;
                }
            }

            if (populatedCells >= 2) {
                return row;
            }
        }

        return null;
    }

    // ============================================================
    // CREATE COLUMN MAP - EXCEL
    // ============================================================

    private Map<String, Integer> createColumnMap(
            Row headerRow,
            DataFormatter formatter) {

        Map<String, Integer> columnMap =
                new HashMap<>();

        for (Cell cell : headerRow) {

            String header =
                    formatter.formatCellValue(cell);

            if (header == null
                    || header.trim().isEmpty()) {

                continue;
            }

            columnMap.put(
                    normalizeHeader(header),
                    cell.getColumnIndex());
        }

        return columnMap;
    }

    // ============================================================
    // CREATE COLUMN MAP - CSV
    // ============================================================

    private Map<String, Integer> createColumnMap(
            List<String> headers) {

        Map<String, Integer> columnMap =
                new HashMap<>();

        for (int i = 0;
             i < headers.size();
             i++) {

            String header = headers.get(i);

            if (header == null
                    || header.trim().isEmpty()) {

                continue;
            }

            columnMap.put(
                    normalizeHeader(header),
                    i);
        }

        return columnMap;
    }

    // ============================================================
    // EXCEL ROW -> IDBI RECORD
    // ============================================================

    private IdbiRecord createRecordFromExcelRow(
            Row row,
            Map<String, Integer> columnMap,
            DataFormatter formatter) {

        String transactionId =
                getExcelValue(
                        row,
                        columnMap,
                        formatter,
                        "transactionid",
                        "transactionno",
                        "transactionnumber");

        String amount =
                getExcelValue(
                        row,
                        columnMap,
                        formatter,
                        "amount",
                        "transactionamount");

        String status =
                getExcelValue(
                        row,
                        columnMap,
                        formatter,
                        "status",
                        "transactionstatus");

        // Ignore completely blank rows
        if (isBlank(transactionId)
                && isBlank(amount)
                && isBlank(status)) {

            return null;
        }

        IdbiRecord record =
                new IdbiRecord();

        record.setMerchantName(
                getExcelValue(
                        row,
                        columnMap,
                        formatter,
                        "merchantname",
                        "merchant"));

        record.setTransactionId(
                transactionId);

        record.setMerchantOrderNo(
                getExcelValue(
                        row,
                        columnMap,
                        formatter,
                        "merchantorderno",
                        "merchantordernumber",
                        "orderno",
                        "ordernumber"));

        record.setAmount(amount);

        record.setTransactionDate(
                getExcelValue(
                        row,
                        columnMap,
                        formatter,
                        "transactiondate",
                        "transactiondatetime",
                        "date"));

        record.setStatus(status);

        return record;
    }

    // ============================================================
    // CSV ROW -> IDBI RECORD
    // ============================================================

    private IdbiRecord createRecordFromCsvRow(
            List<String> values,
            Map<String, Integer> columnMap) {

        String transactionId =
                getCsvValue(
                        values,
                        columnMap,
                        "transactionid",
                        "transactionno",
                        "transactionnumber");

        String amount =
                getCsvValue(
                        values,
                        columnMap,
                        "amount",
                        "transactionamount");

        String status =
                getCsvValue(
                        values,
                        columnMap,
                        "status",
                        "transactionstatus");

        // Ignore completely blank rows
        if (isBlank(transactionId)
                && isBlank(amount)
                && isBlank(status)) {

            return null;
        }

        IdbiRecord record =
                new IdbiRecord();

        record.setMerchantName(
                getCsvValue(
                        values,
                        columnMap,
                        "merchantname",
                        "merchant"));

        record.setTransactionId(
                transactionId);

        record.setMerchantOrderNo(
                getCsvValue(
                        values,
                        columnMap,
                        "merchantorderno",
                        "merchantordernumber",
                        "orderno",
                        "ordernumber"));

        record.setAmount(amount);

        record.setTransactionDate(
                getCsvValue(
                        values,
                        columnMap,
                        "transactiondate",
                        "transactiondatetime",
                        "date"));

        record.setStatus(status);

        return record;
    }

    // ============================================================
    // GET EXCEL VALUE
    // ============================================================

    private String getExcelValue(
            Row row,
            Map<String, Integer> columnMap,
            DataFormatter formatter,
            String... possibleNames) {

        Integer columnIndex =
                findColumn(
                        columnMap,
                        possibleNames);

        if (columnIndex == null) {
            return "";
        }

        Cell cell =
                row.getCell(
                        columnIndex,
                        Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);

        if (cell == null) {
            return "";
        }

        return formatter
                .formatCellValue(cell)
                .trim();
    }

    // ============================================================
    // GET CSV VALUE
    // ============================================================

    private String getCsvValue(
            List<String> values,
            Map<String, Integer> columnMap,
            String... possibleNames) {

        Integer columnIndex =
                findColumn(
                        columnMap,
                        possibleNames);

        if (columnIndex == null) {
            return "";
        }

        if (columnIndex < 0
                || columnIndex >= values.size()) {

            return "";
        }

        String value =
                values.get(columnIndex);

        if (value == null) {
            return "";
        }

        return value.trim();
    }

    // ============================================================
    // FIND COLUMN
    // ============================================================

    private Integer findColumn(
            Map<String, Integer> columnMap,
            String... possibleNames) {

        for (String name : possibleNames) {

            Integer index =
                    columnMap.get(
                            normalizeHeader(name));

            if (index != null) {
                return index;
            }
        }

        return null;
    }

    // ============================================================
    // NORMALIZE HEADER
    // ============================================================

    private String normalizeHeader(
            String header) {

        if (header == null) {
            return "";
        }

        return header
                .trim()
                .toLowerCase()
                .replace(" ", "")
                .replace("_", "")
                .replace("-", "")
                .replace(".", "")
                .replace("/", "");
    }

    // ============================================================
    // CSV LINE PARSER
    // Handles commas inside quoted values
    // ============================================================

    private List<String> parseCsvLine(
            String line) {

        List<String> values =
                new ArrayList<>();

        StringBuilder current =
                new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0;
             i < line.length();
             i++) {

            char c = line.charAt(i);

            if (c == '"') {

                // Handle escaped quote ""
                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    current.append('"');
                    i++;

                } else {

                    insideQuotes =
                            !insideQuotes;
                }

            } else if (c == ','
                    && !insideQuotes) {

                values.add(
                        current.toString());

                current.setLength(0);

            } else {

                current.append(c);
            }
        }

        values.add(
                current.toString());

        return values;
    }

    // ============================================================
    // CHECK BLANK
    // ============================================================

    private boolean isBlank(String value) {

        return value == null
                || value.trim().isEmpty();
    }

    // ============================================================
    // PRINT COLUMN MAP
    // ============================================================

    private void printColumnMap(
            Map<String, Integer> columnMap) {

        System.out.println(
                "IDBI Columns:");

        for (Map.Entry<String, Integer> entry
                : columnMap.entrySet()) {

            System.out.println(
                    "  "
                            + entry.getValue()
                            + " -> "
                            + entry.getKey());
        }
    }

    // ============================================================
    // PRINT FIRST RECORD
    // ============================================================

    private void printFirstRecord(
            List<IdbiRecord> records) {

        if (records.isEmpty()) {

            System.out.println(
                    "No IDBI records found.");

            return;
        }

        IdbiRecord record =
                records.get(0);

        System.out.println(
                "--------------------------------");

        System.out.println(
                "First IDBI Record");

        System.out.println(
                "--------------------------------");

        System.out.println(
                "Merchant Name   : "
                        + record.getMerchantName());

        System.out.println(
                "Transaction ID  : "
                        + record.getTransactionId());

        System.out.println(
                "Merchant OrderNo: "
                        + record.getMerchantOrderNo());

        System.out.println(
                "Amount          : "
                        + record.getAmount());

        System.out.println(
                "Transaction Date: "
                        + record.getTransactionDate());

        System.out.println(
                "Status          : "
                        + record.getStatus());

        System.out.println(
                "--------------------------------");

        System.out.println(
                "IDBI Records Loaded : "
                        + records.size());
    }
}