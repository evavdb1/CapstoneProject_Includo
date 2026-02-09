package org.evavdb1.includo.repositories;

import org.evavdb1.includo.entities.ChildGoal;
import org.evavdb1.includo.entities.Evaluation;
import org.evavdb1.includo.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

/**
 * Repository for Evaluation entity
 * Handles progress assessments and evaluations
 */

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    List<Evaluation> findByChildGoalOrderByEvaluationDateDesc(ChildGoal childGoal);
    List<Evaluation> findByEvaluatedBy(User evaluatedBy);
    List<Evaluation> findByEvaluationType(String evaluationType);

    // find evaluations in a date range for a child-goal
    @Query("SELECT e FROM Evaluation e WHERE e.childGoal = :childGoal AND " +
            "e.evaluationDate >= :fromDate AND e.evaluationDate <= :toDate " +
            "ORDER BY e.evaluationDate DESC")
    List<Evaluation> findByChildGoalAndDateBetween(
            @Param("childGoal") ChildGoal childGoal,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    List<Evaluation> findTop5ByChildGoalOrderByEvaluationDateDesc(ChildGoal childGoal);
    List<Evaluation> findByChildGoalAndProgressLevel(ChildGoal childGoal, Integer progressLevel);

    // find evaluations by user in a date range
    @Query("SELECT e FROM Evaluation e WHERE e.evaluatedBy = :user AND " +
            "e.evaluationDate >= :fromDate AND e.evaluationDate <= :toDate " +
            "ORDER BY e.evaluationDate DESC")
    List<Evaluation> findByUserAndDateBetween(
            @Param("user") User user,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    long countByChildGoal(ChildGoal childGoal);

    // find latest evaluation for a child-goal
    @Query("SELECT e FROM Evaluation e WHERE e.childGoal = :childGoal " +
            "ORDER BY e.evaluationDate DESC, e.createdAt DESC")
    List<Evaluation> findLatestByChildGoal(@Param("childGoal") ChildGoal childGoal);
}