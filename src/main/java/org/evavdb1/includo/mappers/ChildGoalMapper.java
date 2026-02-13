package org.evavdb1.includo.mappers;

import org.evavdb1.includo.dto.response.ChildGoalResponse;
import org.evavdb1.includo.entities.ChildGoal;
import org.evavdb1.includo.repositories.EvaluationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Mapper for ChildGoal entity <-> DTO conversions
 * Uses @Component because it needs EvaluationRepository for counting
 */

@Component
public class ChildGoalMapper {

    private final EvaluationRepository evaluationRepository;

    @Autowired
    public ChildGoalMapper(EvaluationRepository evaluationRepository) {
        this.evaluationRepository = evaluationRepository;
    }

    /**
     * Convert ChildGoal entity to ChildGoalResponse DTO
     */
    public ChildGoalResponse toResponse(ChildGoal childGoal) {
        if (childGoal == null) {
            return null;
        }

        ChildGoalResponse response = new ChildGoalResponse();
        response.setId(childGoal.getId());
        response.setGoal(GoalMapper.toSummary(childGoal.getGoal()));
        response.setStatus(childGoal.getStatus());
        response.setStatusDisplayName(childGoal.getStatus().getDutchName());
        response.setAssignedDate(childGoal.getAssignedDate());
        response.setTargetDate(childGoal.getTargetDate());
        response.setAchievedDate(childGoal.getAchievedDate());
        response.setNotes(childGoal.getNotes());
        response.setPriority(childGoal.getPriority());
        response.setAssignedBy(UserMapper.toSummary(childGoal.getAssignedBy()));

        // Count evaluations for this child-goal
        long evaluationCount = evaluationRepository.countByChildGoal(childGoal);
        response.setEvaluationCount((int) evaluationCount);

        return response;
    }
}