package org.evavdb1.includo.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.evavdb1.includo.entities.GoalStatus;
import java.time.LocalDate;

/**
 * Request DTO for updating child-goal details
 */

public class UpdateChildGoalRequest {

    private GoalStatus status;
    private LocalDate targetDate;

    @Min(value = 1, message = "Priority must be 1 (high), 2 (medium), or 3 (low)")
    @Max(value = 3, message = "Priority must be 1 (high), 2 (medium), or 3 (low)")
    private Integer priority;

    private String notes;


    public UpdateChildGoalRequest() {    }


    public GoalStatus getStatus() {        return status;    }
    public void setStatus(GoalStatus status) {        this.status = status;    }
    public LocalDate getTargetDate() {        return targetDate;    }
    public void setTargetDate(LocalDate targetDate) {        this.targetDate = targetDate;    }
    public Integer getPriority() {        return priority;    }
    public void setPriority(Integer priority) {        this.priority = priority;    }
    public String getNotes() {        return notes;    }
    public void setNotes(String notes) {        this.notes = notes;    }
}