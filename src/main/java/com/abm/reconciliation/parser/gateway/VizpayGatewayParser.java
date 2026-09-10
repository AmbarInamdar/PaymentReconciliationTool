package com.abm.reconciliation.parser.gateway;

import com.abm.reconciliation.dto.VizpayRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class VizpayGatewayParser
        extends AbstractGatewayParser<VizpayRecord> {

    @Override
    public List<VizpayRecord> parse(Path filePath) throws Exception {

        validateFile(filePath);

        List<VizpayRecord> records =
                new ArrayList<>();

        try (FileInputStream fis =
                     new FileInputStream(filePath.toFile());
             Workbook workbook =
                     new XSSFWorkbook(fis)) {

            Sheet sheet =
                    workbook.getSheetAt(0);

            System.out.println("-------------------------------------");
            System.out.println("VIZPAY POS File Reading");
            System.out.println("-------------------------------------");

            System.out.println(
                    "Sheet Name : "
                            + sheet.getSheetName());

            System.out.println(
                    "Total Rows : "
                            + sheet.getPhysicalNumberOfRows());

            /*
             * =====================================================
             * POS Excel Column Mapping
             * =====================================================
             *
             * A  = MID
             * B  = TID
             * C  = Merchant Name
             * D  = Transaction ID
             * E  = RRN
             * F  = ARN
             * G  = Transaction Date & Time
             * H  = Currency
             * I  = Amount
             * J  = Charges
             * K  = Taxes
             * L  = Transaction Status
             * M  = Settlement Date
             * N  = Settlement Status
             * O  = Invoice Number
             * P  = International
             * Q  = Payment Mode
             * R  = Card Type/Payment Mode Detail
             * S  = Card Network
             * T  = Instrument Details
             * U  = Remarks
             * V  = Email ID
             * W  = Mobile Number
             * X  = Error Code
             * Y  = Error Description
             * Z  = Transaction Type
             * AA = Payer Name
             * AB = Terminal Type
             * AC = Order Id
             *
             * =====================================================
             */

            /*
             * Row 0 = Header
             * Data starts from Row 1
             */
            for (int i = 1;
                 i <= sheet.getLastRowNum();
                 i++) {

                Row row =
                        sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                VizpayRecord record =
                        new VizpayRecord();

                // D - Transaction ID
                record.setTransactionId(
                        getCellValue(row, 3)
                );

                // G - Transaction Date & Time
                record.setTransactionDate(
                        getCellValue(row, 6)
                );

                // I - Amount
                record.setAmount(
                        getCellValue(row, 8)
                );

                // L - Transaction Status
                record.setTransactionStatus(
                        getCellValue(row, 11)
                );

                // AC - Order ID
                record.setOrderId(
                        getCellValue(row, 28)
                );

                /*
                 * Ignore invalid / blank Order IDs.
                 *
                 * Invalid values:
                 * - null
                 * - blank
                 * - "-"
                 */
                if (isInvalidOrderId(
                        record.getOrderId())) {

                    continue;
                }

                records.add(record);
            }

            System.out.println("-------------------------------------");

            System.out.println(
                    "VIZPAY Records Before Duplicate Check : "
                            + records.size());

            /*
             * =====================================================
             * POS DUPLICATE HANDLING
             * =====================================================
             *
             * Business Rule:
             *
             * 1. Unique Order ID:
             *    Keep the record.
             *
             * 2. Duplicate Order ID:
             *    If SUCCESS exists, use SUCCESS.
             *
             * 3. If SUCCESS is already selected:
             *    Ignore other duplicate records.
             *
             * 4. If no SUCCESS exists:
             *    Keep the first record.
             *
             * =====================================================
             */

            records =
                    removeDuplicateOrderIds(records);

            System.out.println(
                    "VIZPAY Records After Duplicate Check : "
                            + records.size());

            System.out.println("-------------------------------------");

            /*
             * Print first record for validation.
             */
            if (!records.isEmpty()) {

                VizpayRecord first =
                        records.get(0);

                System.out.println(
                        "First VIZPAY POS Record");

                System.out.println(
                        "-------------------------------------");

                System.out.println(
                        "Transaction ID : "
                                + first.getTransactionId());

                System.out.println(
                        "Order ID : "
                                + first.getOrderId());

                System.out.println(
                        "Amount : "
                                + first.getAmount());

                System.out.println(
                        "Transaction Date : "
                                + first.getTransactionDate());

                System.out.println(
                        "Transaction Status : "
                                + first.getTransactionStatus());

                System.out.println(
                        "-------------------------------------");
            }
        }

        return records;
    }


    /**
     * Removes duplicate POS Order IDs.
     *
     * Business Rule:
     *
     * Unique Order ID
     *      -> Keep record
     *
     * Duplicate Order ID with SUCCESS
     *      -> Keep SUCCESS record
     *      -> Ignore other duplicate records
     *
     * Duplicate Order ID without SUCCESS
     *      -> Keep first record
     *      -> Ignore remaining duplicates
     */
    private List<VizpayRecord> removeDuplicateOrderIds(
            List<VizpayRecord> records) {

        Map<String, VizpayRecord> uniqueRecords =
                new LinkedHashMap<>();

        int duplicateCount = 0;

        int successPreferredCount = 0;

        for (VizpayRecord record : records) {

            if (record == null) {
                continue;
            }

            String orderId =
                    record.getOrderId();

            if (isInvalidOrderId(orderId)) {
                continue;
            }

            String key =
                    orderId.trim();

            /*
             * First occurrence.
             */
            if (!uniqueRecords.containsKey(key)) {

                uniqueRecords.put(
                        key,
                        record);

                continue;
            }

            /*
             * Duplicate found.
             */
            duplicateCount++;

            VizpayRecord existingRecord =
                    uniqueRecords.get(key);

            String existingStatus =
                    normalizeStatus(
                            existingRecord.getTransactionStatus());

            String currentStatus =
                    normalizeStatus(
                            record.getTransactionStatus());

            /*
             * Current duplicate is SUCCESS
             * and existing record is not SUCCESS.
             *
             * Select current SUCCESS record.
             */
            if (isSuccess(currentStatus)
                    && !isSuccess(existingStatus)) {

                uniqueRecords.put(
                        key,
                        record);

                successPreferredCount++;

                System.out.println(
                        "POS Duplicate - SUCCESS Selected");

                System.out.println(
                        "Order ID : "
                                + key);

                System.out.println(
                        "Previous Status : "
                                + existingStatus);

                System.out.println(
                        "Selected Status : "
                                + currentStatus);

                System.out.println(
                        "-------------------------------------");
            }

            /*
             * Existing record is already SUCCESS.
             *
             * Ignore current duplicate.
             */
            else if (isSuccess(existingStatus)) {

                System.out.println(
                        "POS Duplicate Ignored - SUCCESS Already Selected");

                System.out.println(
                        "Order ID : "
                                + key);

                System.out.println(
                        "Existing Status : "
                                + existingStatus);

                System.out.println(
                        "Ignored Status : "
                                + currentStatus);

                System.out.println(
                        "-------------------------------------");
            }

            /*
             * Neither record is SUCCESS.
             *
             * Keep the first record.
             */
            else {

                System.out.println(
                        "POS Duplicate Ignored - No SUCCESS Record");

                System.out.println(
                        "Order ID : "
                                + key);

                System.out.println(
                        "Existing Status : "
                                + existingStatus);

                System.out.println(
                        "Ignored Status : "
                                + currentStatus);

                System.out.println(
                        "-------------------------------------");
            }
        }

        System.out.println(
                "Total POS Duplicate Records Ignored : "
                        + duplicateCount);

        System.out.println(
                "Duplicate Records Resolved Using SUCCESS : "
                        + successPreferredCount);

        return new ArrayList<>(
                uniqueRecords.values());
    }


    /**
     * Checks whether the POS Order ID is invalid.
     *
     * Invalid values:
     *
     * null
     * blank
     * "-"
     */
    private boolean isInvalidOrderId(
            String orderId) {

        if (orderId == null) {
            return true;
        }

        String value =
                orderId.trim();

        return value.isEmpty()
                || "-".equals(value);
    }


    /**
     * Normalizes transaction status.
     */
    private String normalizeStatus(
            String status) {

        if (status == null) {
            return "";
        }

        return status
                .trim()
                .toUpperCase();
    }


    /**
     * Checks whether the status is SUCCESS.
     */
    private boolean isSuccess(
            String status) {

        return "SUCCESS".equals(
                normalizeStatus(status));
    }


    /**
     * Reads an Excel cell safely.
     */
    private String getCellValue(
            Row row,
            int cellIndex) {

        Cell cell =
                row.getCell(cellIndex);

        if (cell == null) {
            return "";
        }

        DataFormatter formatter =
                new DataFormatter();

        return formatter
                .formatCellValue(cell)
                .trim();
    }
}