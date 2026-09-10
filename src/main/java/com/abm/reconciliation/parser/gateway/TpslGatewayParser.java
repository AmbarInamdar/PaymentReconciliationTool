package com.abm.reconciliation.parser.gateway;

import com.abm.reconciliation.dto.TpslRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
public class TpslGatewayParser
        extends AbstractGatewayParser<TpslRecord> {

    @Override
    public List<TpslRecord> parse(Path filePath) throws Exception {

        validateFile(filePath);

        List<TpslRecord> records = new ArrayList<>();

        try (FileInputStream fis =
                     new FileInputStream(filePath.toFile());
             Workbook workbook =
                     new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            System.out.println("-------------------------------------");
            System.out.println("TPSL File Reading");
            System.out.println("-------------------------------------");

            System.out.println("Sheet Name : "
                    + sheet.getSheetName());

            System.out.println("Total Rows : "
                    + sheet.getPhysicalNumberOfRows());

            /*
             * Row 0 = Header
             * Data starts from Row 1
             */
            for (int i = 1;
                 i <= sheet.getLastRowNum();
                 i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                TpslRecord record = new TpslRecord();

                /*
                 * =====================================================
                 * TPSL Excel Column Mapping
                 * =====================================================
                 *
                 * A = SRNO
                 * B = BANKID
                 * C = BANKNAME
                 * D = TRANSID
                 * E = SMTXNID
                 * F = ACTUALTOTAMT
                 * G = TOTCOMM
                 * H = SERVICETAX
                 * I = NETAMOUNT
                 * J = TXNDATE
                 * K = TXNTIME
                 * L = PAYMENTDATE
                 * M = ITC
                 * N = STATUS_DESC
                 *
                 * =====================================================
                 */

                // C - Bank Name
                record.setBankName(
                        getCellValue(row, 2)
                );

                // D - Transaction ID
                record.setTransactionId(
                        getCellValue(row, 3)
                );

                // E - SM Transaction ID
                String smTxnId =
                        getCellValue(row, 4);

                /*
                 * =====================================================
                 * TPSL Reconciliation Key
                 * =====================================================
                 *
                 * TPSL gives:
                 *
                 *     TXN1707563
                 *
                 * Application gives:
                 *
                 *     1707563
                 *
                 * Therefore remove the "TXN" prefix.
                 *
                 * This makes:
                 *
                 *     TXN1707563 -> 1707563
                 *
                 * =====================================================
                 */

                String reconciliationKey =
                        normalizeSmTxnId(smTxnId);

                record.setSmTxnId(
                        reconciliationKey
                );

                // I - NETAMOUNT
                record.setAmount(
                        getCellValue(row, 8)
                );

                // J - Transaction Date
                record.setTransactionDate(
                        getCellValue(row, 9)
                );

                // N - Status
                record.setStatus(
                        getCellValue(row, 13)
                );

                records.add(record);
            }

            System.out.println("-------------------------------------");
            System.out.println("TPSL Records Parsed : "
                    + records.size());
            System.out.println("-------------------------------------");

            /*
             * Print first record for validation
             */
            if (!records.isEmpty()) {

                TpslRecord first =
                        records.get(0);

                System.out.println("First TPSL Record");
                System.out.println("-------------------------------------");

                System.out.println(
                        "Bank Name        : "
                                + first.getBankName());

                System.out.println(
                        "Transaction ID   : "
                                + first.getTransactionId());

                System.out.println(
                        "SM Txn ID        : "
                                + first.getSmTxnId());

                System.out.println(
                        "Amount           : "
                                + first.getAmount());

                System.out.println(
                        "Transaction Date : "
                                + first.getTransactionDate());

                System.out.println(
                        "Status           : "
                                + first.getStatus());

                System.out.println("-------------------------------------");
            }
        }

        return records;
    }


    /**
     * Normalizes TPSL SM Transaction ID
     * for reconciliation.
     *
     * Example:
     *
     * TXN1707563 -> 1707563
     *
     * txn1707563 -> 1707563
     *
     * 1707563    -> 1707563
     */
    private String normalizeSmTxnId(String smTxnId) {

        if (smTxnId == null) {
            return "";
        }

        String value =
                smTxnId.trim();

        if (value.isEmpty()) {
            return "";
        }

        if (value.regionMatches(
                true,
                0,
                "TXN",
                0,
                3)) {

            value =
                    value.substring(3);
        }

        return value.trim();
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