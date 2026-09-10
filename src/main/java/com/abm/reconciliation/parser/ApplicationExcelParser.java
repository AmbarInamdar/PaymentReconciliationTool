package com.abm.reconciliation.parser;

import com.abm.reconciliation.dto.ApplicationRecord;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Component
public class ApplicationExcelParser {

    public List<ApplicationRecord> parse(Path filePath) throws Exception {

        List<ApplicationRecord> records = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            System.out.println("Sheet Name : " + sheet.getSheetName());
            System.out.println("Total Rows : "
                    + sheet.getPhysicalNumberOfRows());

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                // ==========================================
                // Reconciliation Key / Transaction ID
                // Excel Column G = Index 6
                // ==========================================

                String transactionId = getCellValue(row, 6);

                // Skip rows having blank reconciliation key.
                // This prevents the Excel Total row from
                // being treated as an application transaction.
                if (transactionId == null ||
                        transactionId.trim().isEmpty()) {

                    continue;
                }

                // ==========================================
                // Create Application Record
                // ==========================================

                ApplicationRecord record =
                        new ApplicationRecord();

                record.setTransactionDate(
                        getCellValue(row, 1));

                record.setTransactionTime(
                        getCellValue(row, 2));

                record.setConsumerId(
                        getCellValue(row, 4));

                record.setTransactionId(
                        transactionId);

                record.setAmount(
                        getCellValue(row, 9));

                record.setStatus(
                        getCellValue(row, 11));

                record.setServiceName(
                        getCellValue(row, 3));

                record.setFlatNo(
                        getCellValue(row, 5));

                record.setConsumerName(
                        getCellValue(row, 7));

                record.setVendor(
                        getCellValue(row, 10));

                record.setMobileNo(
                        getCellValue(row, 13));

                records.add(record);
            }

            System.out.println(
                    "Application Records Parsed : "
                            + records.size());
        }

        return records;
    }

    private String getCellValue(Row row, int cellIndex) {

        Cell cell = row.getCell(cellIndex);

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