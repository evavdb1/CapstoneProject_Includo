package org.evavdb1.includo.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Evaluation entity - represents an evaluation/assessment of a child's progress on a goal
 */

@Entity
@Table(name = "evaluations")
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "child_goal_id", nullable = false)
    private ChildGoal childGoal;

    @NotBlank
    @Column(name = "comment", length = 3000, nullable = false)
    private String comment;

    @Column(name = "evaluation_date", nullable = false)
    private LocalDate evaluationDate;

    @Column(name = "progress_level")
    private Integer progressLevel;

    @Column(name = "evaluation_type")
    private String evaluationType;  // vb. "Formele evaluatie", "Informele observatie", "Oudercontact"

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluated_by_user_id")
    private User evaluatedBy;


    public Evaluation() {    }

    public Evaluation(ChildGoal childGoal, String comment, LocalDate evaluationDate) {
        this.childGoal = childGoal;
        this.comment = comment;
        this.evaluationDate = evaluationDate;
    }

    // JPA Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (evaluationDate == null) {
            evaluationDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {        return id;    }
    public void setId(Long id) {        this.id = id;    }
    public ChildGoal getChildGoal() {        return childGoal;    }
    public void setChildGoal(ChildGoal childGoal) {        this.childGoal = childGoal;    }
    public String getComment() {        return comment;    }
    public void setComment(String comment) {        this.comment = comment;    }
    public LocalDate getEvaluationDate() {        return evaluationDate;    }
    public void setEvaluationDate(LocalDate evaluationDate) {        this.evaluationDate = evaluationDate;  }
    public Integer getProgressLevel() {        return progressLevel;    }
    public void setProgressLevel(Integer progressLevel) {        this.progressLevel = progressLevel;    }
    public String getEvaluationType() {        return evaluationType;    }
    public void setEvaluationType(String evaluationType) {        this.evaluationType = evaluationType;    }
    public LocalDateTime getCreatedAt() {        return createdAt;    }
    public void setCreatedAt(LocalDateTime createdAt) {        this.createdAt = createdAt;    }
    public LocalDateTime getUpdatedAt() {        return updatedAt;    }
    public void setUpdatedAt(LocalDateTime updatedAt) {        this.updatedAt = updatedAt;    }
    public User getEvaluatedBy() {        return evaluatedBy;    }
    public void setEvaluatedBy(User evaluatedBy) {        this.evaluatedBy = evaluatedBy;    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Evaluation that = (Evaluation) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Evaluation{" +
                "id=" + id +
                ", evaluationDate=" + evaluationDate +
                ", progressLevel=" + progressLevel +
                ", evaluationType='" + evaluationType + '\'' +
                '}';
    }
}