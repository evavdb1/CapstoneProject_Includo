package org.evavdb1.includo.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "children")
public class Child {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @NotBlank
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "enrollment_date", nullable = false)
    private LocalDate enrollmentDate;

    @Column(name = "current_grade")
    private String currentGrade;

    @Column(name = "school_year")
    private String schoolYear;  // e.g. "2024-2025"

    @Column(name = "notes", length = 2000)
    private String notes;

    @Column(name = "active", nullable = false)
    private Boolean active;  // Is the child still enrolled?

    @Column(name = "iac_received_date")
    private LocalDate iacReceivedDate;  // Date when IAC was officially received from CLB

    @Column(name = "iac_document_path")
    private String iacDocumentPath;  // Path to uploaded IAC PDF/document

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ChildGoal> childGoals = new HashSet<>();

    // Constructors
    public Child() {
    }

    public Child(String firstName, String lastName, LocalDate dateOfBirth, LocalDate enrollmentDate) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.enrollmentDate = enrollmentDate;
        this.active = true;
    }

    // JPA Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (active == null) {
            active = true;
        }
        if (enrollmentDate == null) {
            enrollmentDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {        return id;    }
    public void setId(Long id) {        this.id = id;    }
    public String getFirstName() {        return firstName;    }
    public void setFirstName(String firstName) {        this.firstName = firstName;    }
    public String getLastName() {        return lastName;    }
    public void setLastName(String lastName) {        this.lastName = lastName;    }
    public LocalDate getDateOfBirth() {        return dateOfBirth;    }
    public void setDateOfBirth(LocalDate dateOfBirth) {        this.dateOfBirth = dateOfBirth;    }
    public LocalDate getEnrollmentDate() {        return enrollmentDate;    }
    public void setEnrollmentDate(LocalDate enrollmentDate) {        this.enrollmentDate = enrollmentDate;    }
    public String getCurrentGrade() {        return currentGrade;    }
    public void setCurrentGrade(String currentGrade) {        this.currentGrade = currentGrade;    }
    public String getSchoolYear() {        return schoolYear;    }
    public void setSchoolYear(String schoolYear) {        this.schoolYear = schoolYear;    }
    public String getNotes() {        return notes;    }
    public void setNotes(String notes) {        this.notes = notes;    }
    public Boolean getActive() {        return active;    }
    public void setActive(Boolean active) {        this.active = active;    }
    public LocalDate getIacReceivedDate() {        return iacReceivedDate;    }
    public void setIacReceivedDate(LocalDate iacReceivedDate) {        this.iacReceivedDate = iacReceivedDate;    }
    public String getIacDocumentPath() {        return iacDocumentPath;    }
    public void setIacDocumentPath(String iacDocumentPath) {        this.iacDocumentPath = iacDocumentPath;    }
    public LocalDateTime getCreatedAt() {        return createdAt;    }
    public void setCreatedAt(LocalDateTime createdAt) {        this.createdAt = createdAt;    }
    public LocalDateTime getUpdatedAt() {        return updatedAt;    }
    public void setUpdatedAt(LocalDateTime updatedAt) {        this.updatedAt = updatedAt;    }
    public Set<ChildGoal> getChildGoals() {        return childGoals;    }
    public void setChildGoals(Set<ChildGoal> childGoals) {        this.childGoals = childGoals;    }

    // helper method to get full name
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Utility methods for managing child goals
    public void addChildGoal(ChildGoal childGoal) {
        childGoals.add(childGoal);
        childGoal.setChild(this);
    }

    public void removeChildGoal(ChildGoal childGoal) {
        childGoals.remove(childGoal);
        childGoal.setChild(null);
    }

    // equals and hashCode based on id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Child child = (Child) o;
        return id != null && id.equals(child.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Child{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", active=" + active +
                '}';
    }
}
