package org.evavdb1.includo.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// AuditLog entity - tracks all user actions and data access for GDPR compliance and security
@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_child_id", columnList = "child_id"),
        @Index(name = "idx_action_date", columnList = "action_date"),
        @Index(name = "idx_action_type", columnList = "action_type")
})
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "user_role", nullable = false)
    private String userRole;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id")
    private Child child;

    @Column(name = "child_identifier")
    private String childIdentifier;

    @Column(name = "action_type", nullable = false)
    private String actionType;  // VIEW, CREATE, UPDATE, DELETE, ASSIGN_GOAL, EVALUATE, GENERATE_REPORT, etc.

    @Column(name = "entity_type")
    private String entityType;  // CHILD, GOAL, EVALUATION, CHILD_GOAL, etc.

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "action_date", nullable = false)
    private LocalDateTime actionDate;


    public AuditLog() {    }

    public AuditLog(User user, String actionType, String description) {
        this.user = user;
        this.username = user.getUsername();
        this.userRole = user.getRole().name();
        this.actionType = actionType;
        this.description = description;
        this.actionDate = LocalDateTime.now();
    }

    public AuditLog(User user, Child child, String actionType, String description) {
        this(user, actionType, description);
        this.child = child;
        this.childIdentifier = child.getChildId();
    }

    // JPA Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        if (actionDate == null) {
            actionDate = LocalDateTime.now();
        }
    }

    public Long getId() {        return id;    }
    public void setId(Long id) {        this.id = id;    }
    public User getUser() {        return user;    }
    public void setUser(User user) {        this.user = user;    }
    public String getUsername() {        return username;    }
    public void setUsername(String username) {        this.username = username;    }
    public String getUserRole() {        return userRole;    }
    public void setUserRole(String userRole) {        this.userRole = userRole;    }
    public Child getChild() {        return child;    }
    public void setChild(Child child) {        this.child = child;    }
    public String getChildIdentifier() {        return childIdentifier;    }
    public void setChildIdentifier(String childIdentifier) {        this.childIdentifier = childIdentifier;    }
    public String getActionType() {        return actionType;    }
    public void setActionType(String actionType) {        this.actionType = actionType;    }
    public String getEntityType() {        return entityType;    }
    public void setEntityType(String entityType) {        this.entityType = entityType;    }
    public Long getEntityId() {        return entityId;    }
    public void setEntityId(Long entityId) {        this.entityId = entityId;    }
    public String getDescription() {        return description;    }
    public void setDescription(String description) {        this.description = description;    }
    public LocalDateTime getActionDate() {        return actionDate;    }
    public void setActionDate(LocalDateTime actionDate) {        this.actionDate = actionDate;}


    @Override
    public String toString() {
        return "AuditLog{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", actionType='" + actionType + '\'' +
                ", childIdentifier='" + childIdentifier + '\'' +
                ", actionDate=" + actionDate +
                '}';
    }
}