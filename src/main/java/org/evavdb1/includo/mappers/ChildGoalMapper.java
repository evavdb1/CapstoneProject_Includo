package org.evavdb1.includo.mappers;

import org.evavdb1.includo.dto.response.ChildGoalResponse;
import org.evavdb1.includo.entities.ChildGoal;
import org.evavdb1.includo.repositories.EvaluationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class ChildGoalMapper {

    private final EvaluationRepository evaluationRepository;

    @Autowired
    public ChildGoalMapper(EvaluationRepository evaluationRepository) {
        this.evaluationRepository = evaluationRepository;
    }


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

        long evaluationCount = evaluationRepository.countByChildGoal(childGoal);
        response.setEvaluationCount((int) evaluationCount);

        return response;
    }
}