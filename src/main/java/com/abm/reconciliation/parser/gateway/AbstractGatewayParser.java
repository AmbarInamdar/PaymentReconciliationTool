package com.abm.reconciliation.parser.gateway;

import java.nio.file.Path;
import com.abm.reconciliation.common.Reconcilable;

public abstract class AbstractGatewayParser<T extends Reconcilable>
        implements GatewayParser<T> {

    protected String getFileExtension(Path filePath) {

        if (filePath == null || filePath.getFileName() == null) {
            return "";
        }

        String fileName =
                filePath.getFileName().toString().toLowerCase();

        int dotIndex = fileName.lastIndexOf(".");

        if (dotIndex == -1) {
            return "";
        }

        return fileName.substring(dotIndex + 1);
    }

    protected boolean isCsv(Path filePath) {

        return "csv".equals(getFileExtension(filePath));
    }

    protected boolean isExcel(Path filePath) {

        String extension = getFileExtension(filePath);

        return "xls".equals(extension)
                || "xlsx".equals(extension);
    }

    protected void validateFile(Path filePath) {

        if (filePath == null) {
            throw new IllegalArgumentException(
                    "Gateway file cannot be null.");
        }

        if (!isCsv(filePath) && !isExcel(filePath)) {
            throw new IllegalArgumentException(
                    "Unsupported file format. " +
                            "Only CSV, XLS and XLSX files are allowed.");
        }
    }
}