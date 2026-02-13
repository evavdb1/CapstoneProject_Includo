package org.evavdb1.includo.mappers;

import org.evavdb1.includo.dto.response.GoalResponse;
import org.evavdb1.includo.dto.response.GoalSummaryDTO;
import org.evavdb1.includo.entities.Goal;

/**
 * Mapper for Goal entity <-> DTO conversions
 */

public class GoalMapper {

    /**
     * Convert Goal entity to GoalResponse DTO
     */
    public static GoalResponse toResponse(Goal goal) {
        if (goal == null) {
            return null;
        }

        GoalResponse response = new GoalResponse();
        response.setDoelId(goal.getDoelId());
        response.setTitel(goal.getTitel());
        response.setDoel(goal.getDoel());
        response.setDomein(goal.getDomein());
        response.setSubdomein(goal.getSubdomein());
        response.setTypeDoel(goal.getTypeDoel());
        response.setOnderwijsniveau(goal.getOnderwijsniveau());
        response.setType(goal.getType());
        response.setBron(goal.getBron());
        response.setActief(goal.getActief());
        response.setIsCustom(goal.getIsCustom());

        if (goal.getIsCustom() && goal.getCreatedBy() != null) {
            response.setCreatedBy(UserMapper.toSummary(goal.getCreatedBy()));
        }

        return response;
    }

    /**
     * Convert Goal entity to GoalSummaryDTO (for nested use in ChildGoal)
     */
    public static GoalSummaryDTO toSummary(Goal goal) {
        if (goal == null) {
            return null;
        }

        GoalSummaryDTO summary = new GoalSummaryDTO();
        summary.setDoelId(goal.getDoelId());
        summary.setTitel(goal.getTitel());
        summary.setDoel(goal.getDoel());
        summary.setDomein(goal.getDomein());
        summary.setSubdomein(goal.getSubdomein());
        summary.setIsCustom(goal.getIsCustom());

        return summary;
    }
}