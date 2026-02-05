package org.evavdb1.includo.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/* This is the junction table between Child and Goal with additional tracking information */
@Entity
@Table(name = "child_goals")
public class ChildGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many child-goals belong to one child
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private Child child;

    // Many child-goals reference one goal
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goal_id", nullable = false)
    private Goal goal;


    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private GoalStatus status;

    @Column(name = "assigned_date", nullable = false)
    private LocalDate assignedDate;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "achieved_date")
    private LocalDate achievedDate;

    @Column(name = "notes", length = 2000)
    private String notes;

    @Column(name = "priority")
    private Integer priority;  // Optional: priority level (1=high, 2=medium, 3=low)

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by_user_id")
    private User assignedBy;

    // One child-goal has many evaluations
    @OneToMany(mappedBy = "childGoal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Evaluation> evaluations = new ArrayList<>();


    public ChildGoal() {    }

    public ChildGoal(Child child, Goal goal, GoalStatus status, LocalDate assignedDate) {
        this.child = child;
        this.goal = goal;
        this.status = status;
        this.assignedDate = assignedDate;
    }

    // JPA Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = GoalStatus.NOT_STARTED;
        }
        if (assignedDate == null) {
            assignedDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();

        if (status == GoalStatus.ACHIEVED && achievedDate == null) {
            achievedDate = LocalDate.now();
        }
    }

    // helper methods for managing evaluations
    public void addEvaluation(Evaluation evaluation) {
        evaluations.add(evaluation);
        evaluation.setChildGoal(this);
    }

    public void removeEvaluation(Evaluation evaluation) {
        evaluations.remove(evaluation);
        evaluation.setChildGoal(null);
    }


    public Long getId() {        return id;    }
    public void setId(Long id) {        this.id = id;    }
    public Child getChild() {        return child;    }
    public void setChild(Child child) {        this.child = child;    }
    public Goal getGoal() {        return goal;    }
    public void setGoal(Goal goal) {        this.goal = goal;    }
    public GoalStatus getStatus() {        return status;    }
    public void setStatus(GoalStatus status) {        this.status = status;    }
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
    public LocalDateTime getCreatedAt() {        return createdAt;    }
    public void setCreatedAt(LocalDateTime createdAt) {        this.createdAt = createdAt;    }
    public LocalDateTime getUpdatedAt() {        return updatedAt;    }
    public void setUpdatedAt(LocalDateTime updatedAt) {        this.updatedAt = updatedAt;    }
    public User getAssignedBy() {        return assignedBy;    }
    public void setAssignedBy(User assignedBy) {        this.assignedBy = assignedBy;    }
    public List<Evaluation> getEvaluations() {        return evaluations;    }
    public void setEvaluations(List<Evaluation> evaluations) {        this.evaluations = evaluations;    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChildGoal childGoal = (ChildGoal) o;
        return id != null && id.equals(childGoal.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ChildGoal{" +
                "id=" + id +
                ", status=" + status +
                ", assignedDate=" + assignedDate +
                ", achievedDate=" + achievedDate +
                '}';
    }
}