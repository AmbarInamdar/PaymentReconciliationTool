package com.abm.reconciliation.controller;

import com.abm.reconciliation.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExceptionAuditController {

    @Autowired
    private AuditLogService auditLogService;

    @PostMapping("/audit/exception")
    public ResponseEntity<String> auditException(
            @RequestParam("reconciliationKey") String reconciliationKey,
            @RequestParam("result") String result) {

        try {

            String username = getCurrentUsername();

            auditLogService.log(
                    username,
                    "EXCEPTION_INVESTIGATION",
                    "Reconciliation Key: "
                            + reconciliationKey
                            + " | Result: "
                            + result
            );

            return ResponseEntity.ok("Audit logged successfully.");

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .body("Unable to write audit log.");
        }
    }

    private String getCurrentUsername() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getName() != null
                && !authentication.getName().trim().isEmpty()) {

            return authentication.getName();
        }

        return "UNKNOWN";
    }
}