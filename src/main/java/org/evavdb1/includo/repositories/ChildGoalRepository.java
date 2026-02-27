package org.evavdb1.includo.repositories;

import org.evavdb1.includo.entities.Child;
import org.evavdb1.includo.entities.ChildGoal;
import org.evavdb1.includo.entities.Goal;
import org.evavdb1.includo.entities.GoalStatus;
import org.evavdb1.includo.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repository for ChildGoal entity
 * Manages the assignment and tracking of goals for children
 */

@Repository
public interface ChildGoalRepository extends JpaRepository<ChildGoal, Long> {

    List<ChildGoal> findByChild(Child child);
    List<ChildGoal> findByGoal(Goal goal);
    List<ChildGoal> findByChildAndStatus(Child child, GoalStatus status);
    Optional<ChildGoal> findByChildAndGoal(Child child, Goal goal);
    List<ChildGoal> findByAssignedBy(User assignedBy);
    List<ChildGoal> findByStatus(GoalStatus status);
    List<ChildGoal> findByChildAndStatusOrderByAchievedDateDesc(Child child, GoalStatus status);
    List<ChildGoal> findByChildAndStatusNot(Child child, GoalStatus status);
    List<ChildGoal> findByGoal_IsCustomFalse();

    // find goals with upcoming target dates for a child
    @Query("SELECT cg FROM ChildGoal cg WHERE cg.child = :child AND " +
            "cg.targetDate IS NOT NULL AND " +
            "cg.targetDate >= :fromDate AND " +
            "cg.targetDate <= :toDate AND " +
            "cg.status NOT IN ('ACHIEVED', 'DISCONTINUED') " +
            "ORDER BY cg.targetDate ASC")
    List<ChildGoal> findUpcomingGoalsByChild(
            @Param("child") Child child,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    // count goals by status for a child
    long countByChildAndStatus(Child child, GoalStatus status);

    List<ChildGoal> findByChildAndPriorityOrderByPriorityAsc(Child child, Integer priority);
    List<ChildGoal> findByChildOrderByAssignedDateDesc(Child child);

    boolean existsByChildAndGoal(Child child, Goal goal);

    // find child-goals with evaluations (for reporting)
    @Query("SELECT DISTINCT cg FROM ChildGoal cg LEFT JOIN FETCH cg.evaluations WHERE cg.child = :child")
    List<ChildGoal> findByChildWithEvaluations(@Param("child") Child child);

    // find goals date range
    @Query("SELECT cg FROM ChildGoal cg WHERE cg.child = :child AND " +
            "cg.assignedDate >= :fromDate AND cg.assignedDate <= :toDate " +
            "ORDER BY cg.assignedDate DESC")
    List<ChildGoal> findByChildAndAssignedDateBetween(
            @Param("child") Child child,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );
}