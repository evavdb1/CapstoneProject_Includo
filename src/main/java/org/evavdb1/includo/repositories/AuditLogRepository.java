package org.evavdb1.includo.repositories;

import org.evavdb1.includo.entities.AuditLog;
import org.evavdb1.includo.entities.Child;
import org.evavdb1.includo.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for AuditLog entity
 * GDPR compliance - tracks all user actions and data access
 */

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByUserOrderByActionDateDesc(User user);
    List<AuditLog> findByChildOrderByActionDateDesc(Child child);
    List<AuditLog> findByActionTypeOrderByActionDateDesc(String actionType);
    List<AuditLog> findByUserAndActionTypeOrderByActionDateDesc(User user, String actionType);
    List<AuditLog> findByChildAndActionTypeOrderByActionDateDesc(Child child, String actionType);
    Optional<AuditLog> findTopByActionTypeOrderByActionDateDesc(String actionType);
    List<AuditLog> findAllByOrderByActionDateDesc();

    // find audit logs in a date range
    @Query("SELECT a FROM AuditLog a WHERE a.actionDate >= :fromDate AND a.actionDate <= :toDate " +
            "ORDER BY a.actionDate DESC")
    List<AuditLog> findByDateRange(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    // find audit logs for a user in a date range
    @Query("SELECT a FROM AuditLog a WHERE a.user = :user AND " +
            "a.actionDate >= :fromDate AND a.actionDate <= :toDate " +
            "ORDER BY a.actionDate DESC")
    List<AuditLog> findByUserAndDateRange(
            @Param("user") User user,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    // find audit logs for a child in a date range
    @Query("SELECT a FROM AuditLog a WHERE a.child = :child AND " +
            "a.actionDate >= :fromDate AND a.actionDate <= :toDate " +
            "ORDER BY a.actionDate DESC")
    List<AuditLog> findByChildAndDateRange(
            @Param("child") Child child,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    // find who accessed a specific child (GDPR)
    @Query("SELECT DISTINCT a.user FROM AuditLog a WHERE a.child = :child")
    List<User> findUsersWhoAccessedChild(@Param("child") Child child);

    // find recent activity (last 100 logs)
    List<AuditLog> findTop100ByOrderByActionDateDesc();

    // find by entity type and entity ID
    List<AuditLog> findByEntityTypeAndEntityIdOrderByActionDateDesc(String entityType, Long entityId);

    long countByUser(User user);
    long countByChild(Child child);

    List<AuditLog> findByUserRoleOrderByActionDateDesc(String userRole);
}