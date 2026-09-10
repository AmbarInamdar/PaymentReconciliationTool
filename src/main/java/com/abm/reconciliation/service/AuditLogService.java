package com.abm.reconciliation.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class AuditLogService {

    private static final String AUDIT_DIRECTORY = "reports";
    private static final String AUDIT_FILE = "audit_log.csv";

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    /**
     * Writes an audit entry.
     *
     * Columns:
     * Date Time
     * Username
     * Activity
     * Details
     */
    public synchronized void log(
            String username,
            String activity,
            String details) {

        try {

            Path directory =
                    Path.of(AUDIT_DIRECTORY);

            if (!Files.exists(directory)) {
                Files.createDirectories(directory);
            }

            Path auditFile =
                    directory.resolve(AUDIT_FILE);

            // Create header if file does not exist
            if (!Files.exists(auditFile)) {

                String header =
                        "Date Time,Username,Activity,Details"
                                + System.lineSeparator();

                Files.writeString(
                        auditFile,
                        header,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND
                );
            }

            String dateTime =
                    LocalDateTime.now()
                            .format(DATE_TIME_FORMATTER);

            String safeUsername =
                    escapeCsv(username);

            String safeActivity =
                    escapeCsv(activity);

            String safeDetails =
                    escapeCsv(details);

            String logEntry =
                    dateTime + ","
                            + safeUsername + ","
                            + safeActivity + ","
                            + safeDetails
                            + System.lineSeparator();

            Files.writeString(
                    auditFile,
                    logEntry,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

        } catch (IOException e) {

            System.err.println(
                    "Unable to write audit log: "
                            + e.getMessage()
            );
        }
    }


    /**
     * Escapes values for CSV format.
     */
    private String escapeCsv(String value) {

        if (value == null) {
            return "";
        }

        String escaped =
                value.replace("\"", "\"\"");

        return "\"" + escaped + "\"";
    }
}