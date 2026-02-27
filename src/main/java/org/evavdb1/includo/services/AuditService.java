package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.AuditLog;
import org.evavdb1.includo.entities.Child;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.repositories.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for Audit Logging
 * GDPR compliance - tracks all user actions
 */

@Service
@Transactional
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Autowired
    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Log an action (general)
     */
    public void logAction(User user, String actionType, String description,
                          String entityType, Object entityId) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setUsername(user.getUsername());
        log.setUserRole(user.getRole().name());
        log.setActionType(actionType);
        log.setDescription(description);
        log.setEntityType(entityType);
        if (entityId != null) {
            if (entityId instanceof Long) {
                log.setEntityId((Long) entityId);
            } else if (entityId instanceof String) {
                log.setEntityId(null);
            }
        }
        log.setActionDate(LocalDateTime.now());

        auditLogRepository.save(log);
    }

    /**
     * Log an action on a child (GDPR - track who accessed child data)
     */
    public void logChildAction(User user, Child child, String actionType, String description) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setUsername(user.getUsername());
        log.setUserRole(user.getRole().name());
        log.setChild(child);
        log.setChildIdentifier(child.getChildId());
        log.setActionType(actionType);
        log.setDescription(description);
        log.setEntityType("Child");
        log.setEntityId(child.getId());
        log.setActionDate(LocalDateTime.now());

        auditLogRepository.save(log);
    }

    /**
     * Get last goals import audit log
     */
    public Optional<AuditLog> getLastGoalsImport() {
        return auditLogRepository.findTopByActionTypeOrderByActionDateDesc("IMPORT_GOALS");
    }

    /**
     * Get all audit logs for a user
     */
    public List<AuditLog> getLogsByUser(User user) {
        return auditLogRepository.findByUserOrderByActionDateDesc(user);
    }

    /**
     * Get all audit logs for a child (GDPR)
     */
    public List<AuditLog> getLogsByChild(Child child) {
        return auditLogRepository.findByChildOrderByActionDateDesc(child);
    }

    /**
     * Get who accessed a child (GDPR)
     */
    public List<User> getUsersWhoAccessedChild(Child child) {
        return auditLogRepository.findUsersWhoAccessedChild(child);
    }

    /**
     * Get logs by action type
     */
    public List<AuditLog> getLogsByActionType(String actionType) {
        return auditLogRepository.findByActionTypeOrderByActionDateDesc(actionType);
    }

    /**
     * Get logs in a date range
     */
    public List<AuditLog> getLogsByDateRange(LocalDateTime fromDate, LocalDateTime toDate) {
        return auditLogRepository.findByDateRange(fromDate, toDate);
    }

    /**
     * Get user's logs in a date range
     */
    public List<AuditLog> getUserLogsByDateRange(User user, LocalDateTime fromDate, LocalDateTime toDate) {
        return auditLogRepository.findByUserAndDateRange(user, fromDate, toDate);
    }

    /**
     * Get child's logs in a date range
     */
    public List<AuditLog> getChildLogsByDateRange(Child child, LocalDateTime fromDate, LocalDateTime toDate) {
        return auditLogRepository.findByChildAndDateRange(child, fromDate, toDate);
    }

    /**
     * Get recent activity (last 100 actions)
     */
    public List<AuditLog> getRecentActivity() {
        return auditLogRepository.findTop100ByOrderByActionDateDesc();
    }

    /**
     * Get logs by entity
     */
    public List<AuditLog> getLogsByEntity(String entityType, Long entityId) {
        return auditLogRepository.findByEntityTypeAndEntityIdOrderByActionDateDesc(entityType, entityId);
    }

    /**
     * Count actions by user
     */
    public long countActionsByUser(User user) {
        return auditLogRepository.countByUser(user);
    }

    /**
     * Count actions on a child
     */
    public long countActionsOnChild(Child child) {
        return auditLogRepository.countByChild(child);
    }

    /**
     * Get logs by user role
     */
    public List<AuditLog> getLogsByUserRole(String userRole) {
        return auditLogRepository.findByUserRoleOrderByActionDateDesc(userRole);
    }

    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAllByOrderByActionDateDesc();
    }
}