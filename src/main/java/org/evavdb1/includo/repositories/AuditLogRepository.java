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

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByChildOrderByActionDateDesc(Child child);
    List<AuditLog> findByActionTypeOrderByActionDateDesc(String actionType);
    Optional<AuditLog> findTopByActionTypeOrderByActionDateDesc(String actionType);
    List<AuditLog> findAllByOrderByActionDateDesc();
    List<AuditLog> findTop100ByOrderByActionDateDesc();
    List<AuditLog> findByUserRoleOrderByActionDateDesc(String userRole);

    // find audit logs in a date range
    @Query("SELECT a FROM AuditLog a WHERE a.actionDate >= :fromDate AND a.actionDate <= :toDate " +
            "ORDER BY a.actionDate DESC")
    List<AuditLog> findByDateRange(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    // find who accessed a specific child (GDPR)
    @Query("SELECT DISTINCT a.user FROM AuditLog a WHERE a.child = :child")
    List<User> findUsersWhoAccessedChild(@Param("child") Child child);

}