package org.evavdb1.includo.dto.response;

import org.evavdb1.includo.entities.GoalStatus;
import java.time.LocalDate;

/**
 * Response DTO for ChildGoal
 */

public class ChildGoalResponse {

    private Long id;
    private GoalSummaryDTO goal;
    private GoalStatus status;
    private String statusDisplayName;  // Dutch name
    private LocalDate assignedDate;
    private LocalDate targetDate;
    private LocalDate achievedDate;
    private String notes;
    private Integer priority;  // 1=high, 2=medium, 3=low
    private UserSummaryDTO assignedBy;
    private Integer evaluationCount;  // Number of evaluations


    public ChildGoalResponse() {    }


    public Long getId() {        return id;    }
    public void setId(Long id) {        this.id = id;    }
    public GoalSummaryDTO getGoal() {        return goal;    }
    public void setGoal(GoalSummaryDTO goal) {        this.goal = goal;    }
    public GoalStatus getStatus() {        return status;    }
    public void setStatus(GoalStatus status) {        this.status = status;    }
    public String getStatusDisplayName() {        return statusDisplayName;    }
    public void setStatusDisplayName(String statusDisplayName) {        this.statusDisplayName = statusDisplayName;    }
    public LocalDate getAssignedDate() {        return assignedDate;    }
    public void setAssignedDate(LocalDate assignedDate) {        this.assignedDate = assignedDate;    }
    public LocalDate getTargetDate() {        return targetDate;    }
    public void setTargetDate(LocalDate targetDate) {        this.targetDate = targetDate;    }
    public LocalDate getAchievedDate() {        return achievedDate;    }
    public void setAchievedDate(LocalDate achievedDate) {        this.achievedDate = achievedDate;    }
    public String getNotes() {        return notes;    }
    public void setNotes(String notes) {        this.notes = notes;    }
    public Integer getPriority() {        return priority;    }
    public void setPriority(Integer priority) {        this.priority = priority;    }
    public UserSummaryDTO getAssignedBy() {        return assignedBy;    }
    public void setAssignedBy(UserSummaryDTO assignedBy) {        this.assignedBy = assignedBy;    }
    public Integer getEvaluationCount() {        return evaluationCount;    }
    public void setEvaluationCount(Integer evaluationCount) {        this.evaluationCount = evaluationCount;    }
}