package org.evavdb1.includo.mappers;

import org.evavdb1.includo.dto.response.EvaluationResponse;
import org.evavdb1.includo.entities.Evaluation;

/**
 * Mapper for Evaluation entity <-> DTO conversions
 */

public class EvaluationMapper {

    /**
     * Convert Evaluation entity to EvaluationResponse DTO
     */
    public static EvaluationResponse toResponse(Evaluation evaluation) {
        if (evaluation == null) {
            return null;
        }

        EvaluationResponse response = new EvaluationResponse();
        response.setId(evaluation.getId());
        response.setComment(evaluation.getComment());
        response.setEvaluationDate(evaluation.getEvaluationDate());
        response.setProgressLevel(evaluation.getProgressLevel());
        response.setEvaluationType(evaluation.getEvaluationType());
        response.setEvaluatedBy(UserMapper.toSummary(evaluation.getEvaluatedBy()));

        return response;
    }
}