package com.abm.reconciliation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Controller
public class AuditLogController {

    private static final String AUDIT_FILE =
            "reports/audit_log.csv";

    @GetMapping("/audit-logs")
    public String auditLogs(Model model) {

        List<AuditEntry> auditEntries =
                new ArrayList<>();

        Path auditFile =
                Path.of(AUDIT_FILE);

        if (Files.exists(auditFile)) {

            try {

                List<String> lines =
                        Files.readAllLines(auditFile);

                /*
                 * Skip CSV header
                 */
                for (int i = 1; i < lines.size(); i++) {

                    String line =
                            lines.get(i);

                    if (line == null
                            || line.trim().isEmpty()) {

                        continue;
                    }

                    String[] values =
                            parseCsvLine(line);

                    if (values.length >= 4) {

                        AuditEntry entry =
                                new AuditEntry();

                        entry.setDateTime(
                                values[0]
                        );

                        entry.setUsername(
                                values[1]
                        );

                        entry.setActivity(
                                values[2]
                        );

                        entry.setDetails(
                                values[3]
                        );

                        auditEntries.add(entry);
                    }
                }

            } catch (IOException e) {

                model.addAttribute(
                        "error",
                        "Unable to read audit log: "
                                + e.getMessage()
                );
            }
        }

        /*
         * Latest activity first
         */
        java.util.Collections.reverse(
                auditEntries
        );

        model.addAttribute(
                "auditEntries",
                auditEntries
        );

        return "audit-logs";
    }


    /**
     * Basic CSV parser supporting quoted values.
     */
    private String[] parseCsvLine(
            String line) {

        List<String> values =
                new ArrayList<>();

        StringBuilder current =
                new StringBuilder();

        boolean insideQuotes =
                false;

        for (int i = 0;
             i < line.length();
             i++) {

            char character =
                    line.charAt(i);

            if (character == '"') {

                /*
                 * Handle escaped quote ""
                 */
                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    current.append('"');

                    i++;

                } else {

                    insideQuotes =
                            !insideQuotes;
                }

            } else if (
                    character == ','
                            && !insideQuotes) {

                values.add(
                        removeQuotes(
                                current.toString()
                        )
                );

                current.setLength(0);

            } else {

                current.append(character);
            }
        }

        values.add(
                removeQuotes(
                        current.toString()
                )
        );

        return values.toArray(
                new String[0]
        );
    }


    private String removeQuotes(
            String value) {

        if (value == null) {
            return "";
        }

        String result =
                value.trim();

        if (result.length() >= 2
                && result.startsWith("\"")
                && result.endsWith("\"")) {

            result =
                    result.substring(
                            1,
                            result.length() - 1
                    );
        }

        return result.replace(
                "\"\"",
                "\""
        );
    }


    /*
     * =========================================================
     * Audit Entry DTO
     * =========================================================
     */

    public static class AuditEntry {

        private String dateTime;
        private String username;
        private String activity;
        private String details;


        public String getDateTime() {
            return dateTime;
        }

        public void setDateTime(
                String dateTime) {

            this.dateTime =
                    dateTime;
        }


        public String getUsername() {
            return username;
        }

        public void setUsername(
                String username) {

            this.username =
                    username;
        }


        public String getActivity() {
            return activity;
        }

        public void setActivity(
                String activity) {

            this.activity =
                    activity;
        }


        public String getDetails() {
            return details;
        }

        public void setDetails(
                String details) {

            this.details =
                    details;
        }
    }
}