package org.evavdb1.includo.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * Request DTO for adding an evaluation
 */

public class AddEvaluationRequest {

    @NotBlank(message = "Evaluation comment is required")
    private String comment;

    private LocalDate evaluationDate;

    @Min(value = 1, message = "Progress level must be between 1 and 5")
    @Max(value = 5, message = "Progress level must be between 1 and 5")
    private Integer progressLevel;

    private String evaluationType;


    public AddEvaluationRequest() {    }

    public AddEvaluationRequest(String comment) {
        this.comment = comment;
    }


    public String getComment() {        return comment;    }
    public void setComment(String comment) {        this.comment = comment;    }
    public LocalDate getEvaluationDate() {        return evaluationDate;    }
    public void setEvaluationDate(LocalDate evaluationDate) {        this.evaluationDate = evaluationDate;    }
    public Integer getProgressLevel() {        return progressLevel;    }
    public void setProgressLevel(Integer progressLevel) {        this.progressLevel = progressLevel;   }
    public String getEvaluationType() {        return evaluationType;    }
    public void setEvaluationType(String evaluationType) {        this.evaluationType = evaluationType;    }
}