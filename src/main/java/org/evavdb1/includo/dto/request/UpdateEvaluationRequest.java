package org.evavdb1.includo.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;

/**
 * Request DTO for updating an evaluation
 * All fields optional
 */

public class UpdateEvaluationRequest {

    private String comment;
    private LocalDate evaluationDate;

    @Min(value = 1, message = "Progress level must be between 1 and 5")
    @Max(value = 5, message = "Progress level must be between 1 and 5")
    private Integer progressLevel;

    private String evaluationType;


    public UpdateEvaluationRequest() {    }


    public String getComment() {        return comment;    }
    public void setComment(String comment) {        this.comment = comment;    }
    public LocalDate getEvaluationDate() {        return evaluationDate;    }
    public void setEvaluationDate(LocalDate evaluationDate) {        this.evaluationDate = evaluationDate;    }
    public Integer getProgressLevel() {        return progressLevel;    }
    public void setProgressLevel(Integer progressLevel) {        this.progressLevel = progressLevel;    }
    public String getEvaluationType() {        return evaluationType;    }
    public void setEvaluationType(String evaluationType) {        this.evaluationType = evaluationType;    }
}