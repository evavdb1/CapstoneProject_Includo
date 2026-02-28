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

@Service
@Transactional
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Autowired
    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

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

    public Optional<AuditLog> getLastGoalsImport() {
        return auditLogRepository.findTopByActionTypeOrderByActionDateDesc("IMPORT_GOALS");
    }

    public List<AuditLog> getLogsByActionType(String actionType) {
        return auditLogRepository.findByActionTypeOrderByActionDateDesc(actionType);
    }

    public List<AuditLog> getLogsByDateRange(LocalDateTime fromDate, LocalDateTime toDate) {
        return auditLogRepository.findByDateRange(fromDate, toDate);
    }

    public List<AuditLog> getRecentActivity() {
        return auditLogRepository.findTop100ByOrderByActionDateDesc();
    }

    public List<AuditLog> getLogsByUserRole(String userRole) {
        return auditLogRepository.findByUserRoleOrderByActionDateDesc(userRole);
    }

    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAllByOrderByActionDateDesc();
    }


    public List<AuditLog> getLogsByChild(Child child) {
        return auditLogRepository.findByChildOrderByActionDateDesc(child);
    }

    public List<User> getUsersWhoAccessedChild(Child child) {
        return auditLogRepository.findUsersWhoAccessedChild(child);
    }
}