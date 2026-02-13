package org.evavdb1.includo.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * Request DTO for assigning a goal to a child
 */

public class AssignGoalRequest {

    @NotBlank(message = "Goal ID is required")
    private String goalId;  // doelId

    private LocalDate targetDate;

    @Min(value = 1, message = "Priority must be 1 (high), 2 (medium), or 3 (low)")
    @Max(value = 3, message = "Priority must be 1 (high), 2 (medium), or 3 (low)")
    private Integer priority;

    private String notes;


    public AssignGoalRequest() {    }

    public AssignGoalRequest(String goalId) {
        this.goalId = goalId;
    }


    public String getGoalId() {        return goalId;    }
    public void setGoalId(String goalId) {        this.goalId = goalId;    }
    public LocalDate getTargetDate() {        return targetDate;    }
    public void setTargetDate(LocalDate targetDate) {        this.targetDate = targetDate;    }
    public Integer getPriority() {        return priority;    }
    public void setPriority(Integer priority) {        this.priority = priority;    }
    public String getNotes() {        return notes;    }
    public void setNotes(String notes) {        this.notes = notes;    }
}