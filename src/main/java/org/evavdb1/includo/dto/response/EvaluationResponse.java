package org.evavdb1.includo.dto.response;

import java.time.LocalDate;

/**
 * Response DTO for Evaluation
 */

public class EvaluationResponse {

    private Long id;
    private String comment;
    private LocalDate evaluationDate;
    private Integer progressLevel;
    private String evaluationType;
    private UserSummaryDTO evaluatedBy;


    public EvaluationResponse() {    }


    public Long getId() {        return id;    }
    public void setId(Long id) {        this.id = id;    }
    public String getComment() {        return comment;    }
    public void setComment(String comment) {        this.comment = comment;    }
    public LocalDate getEvaluationDate() {        return evaluationDate;    }
    public void setEvaluationDate(LocalDate evaluationDate) {        this.evaluationDate = evaluationDate;    }
    public Integer getProgressLevel() {        return progressLevel;    }
    public void setProgressLevel(Integer progressLevel) {        this.progressLevel = progressLevel;    }
    public String getEvaluationType() {        return evaluationType;    }
    public void setEvaluationType(String evaluationType) {        this.evaluationType = evaluationType;    }
    public UserSummaryDTO getEvaluatedBy() {        return evaluatedBy;    }
    public void setEvaluatedBy(UserSummaryDTO evaluatedBy) {        this.evaluatedBy = evaluatedBy;    }
}