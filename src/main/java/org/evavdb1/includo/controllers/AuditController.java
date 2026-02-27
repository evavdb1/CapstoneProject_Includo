package org.evavdb1.includo.controllers;

import org.evavdb1.includo.dto.response.AuditLogResponse;
import org.evavdb1.includo.entities.AuditLog;
import org.evavdb1.includo.services.AuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Audit Controller
 * Read-only access to audit logs - ADMIN only
 */
@RestController
@RequestMapping("/api/audit")
@PreAuthorize("hasRole('ADMIN')")
public class AuditController {

    @Autowired
    private AuditService auditService;

    /**
     * Get recent activity (last 100 logs)
     * GET /api/audit/recent
     */
    @GetMapping("/recent")
    public ResponseEntity<List<AuditLogResponse>> getRecentActivity() {
        List<AuditLog> logs = auditService.getRecentActivity();
        return ResponseEntity.ok(logs.stream().map(this::toResponse).toList());
    }

    /**
     * Get logs by action type
     * GET /api/audit/by-action/{actionType}
     */
    @GetMapping("/by-action/{actionType}")
    public ResponseEntity<List<AuditLogResponse>> getByActionType(@PathVariable String actionType) {
        List<AuditLog> logs = auditService.getLogsByActionType(actionType);
        return ResponseEntity.ok(logs.stream().map(this::toResponse).toList());
    }

    /**
     * Get logs by date range
     * GET /api/audit/by-date?from=&to=
     */
    @GetMapping("/by-date")
    public ResponseEntity<List<AuditLogResponse>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        List<AuditLog> logs = auditService.getLogsByDateRange(from, to);
        return ResponseEntity.ok(logs.stream().map(this::toResponse).toList());
    }

    /**
     * Get logs by role
     * GET /api/audit/by-role/{role}
     */
    @GetMapping("/by-role/{role}")
    public ResponseEntity<List<AuditLogResponse>> getByRole(@PathVariable String role) {
        List<AuditLog> logs = auditService.getLogsByUserRole(role);
        return ResponseEntity.ok(logs.stream().map(this::toResponse).toList());
    }

    @GetMapping("/all")
    public ResponseEntity<List<AuditLogResponse>> getAllLogs() {
        List<AuditLog> logs = auditService.getAllLogs();
        return ResponseEntity.ok(logs.stream().map(this::toResponse).toList());
    }

    /**
     * Map AuditLog to response DTO
     */
    private AuditLogResponse toResponse(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getUsername(),
                log.getUserRole(),
                log.getChildIdentifier(),
                log.getActionType(),
                log.getEntityType(),
                log.getEntityId(),
                log.getDescription(),
                log.getActionDate()
        );
    }
}