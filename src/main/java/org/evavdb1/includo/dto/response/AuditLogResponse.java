package org.evavdb1.includo.dto.response;

import java.time.LocalDateTime;

/**
 * Response DTO for AuditLog
 */
public class AuditLogResponse {

    private Long id;
    private String username;
    private String userRole;
    private String childIdentifier;
    private String actionType;
    private String entityType;
    private Long entityId;
    private String description;
    private LocalDateTime actionDate;

    public AuditLogResponse() {}

    public AuditLogResponse(Long id, String username, String userRole, String childIdentifier,
                            String actionType, String entityType, Long entityId,
                            String description, LocalDateTime actionDate) {
        this.id = id;
        this.username = username;
        this.userRole = userRole;
        this.childIdentifier = childIdentifier;
        this.actionType = actionType;
        this.entityType = entityType;
        this.entityId = entityId;
        this.description = description;
        this.actionDate = actionDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getUserRole() { return userRole; }
    public void setUserRole(String userRole) { this.userRole = userRole; }
    public String getChildIdentifier() { return childIdentifier; }
    public void setChildIdentifier(String childIdentifier) { this.childIdentifier = childIdentifier; }
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public Long getEntityId() { return entityId; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getActionDate() { return actionDate; }
    public void setActionDate(LocalDateTime actionDate) { this.actionDate = actionDate; }
}