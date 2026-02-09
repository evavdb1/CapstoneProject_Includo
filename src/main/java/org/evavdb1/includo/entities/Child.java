package org.evavdb1.includo.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Child entity - represents a student (leerling) with IAC
 */

@Entity
@Table(name = "children")
public class Child {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "child_id", unique = true, nullable = false)
    private String childId;  // format: C-YYYY-NNNN

    @NotBlank
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @NotBlank
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "enrollment_date", nullable = false)
    private LocalDate enrollmentDate;  // registered on includo

    @Column(name = "current_grade")
    private String currentGrade;  // vb. "1ste leerjaar", "2de leerjaar"

    @Column(name = "school_year")
    private String schoolYear;  // vb. "2024-2025"

    @Column(name = "notes", length = 2000)
    private String notes;

    @Column(name = "active", nullable = false)
    private Boolean active;

    @Column(name = "iac_received_date")
    private LocalDate iacReceivedDate;

    @Column(name = "iac_document_path")
    private String iacDocumentPath;

    @Column(name = "parent_guardian_name")
    private String parentGuardianName;

    @Column(name = "parent_guardian_email")
    private String parentGuardianEmail;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ChildGoal> childGoals = new HashSet<>();


    public Child() {    }

    public Child(String childId, String firstName, String lastName, LocalDate dateOfBirth,
                 School school, LocalDate enrollmentDate) {
        this.childId = childId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.school = school;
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

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public Long getId() {        return id;    }
    public void setId(Long id) {        this.id = id;    }
    public String getChildId() {        return childId;    }
    public void setChildId(String childId) {        this.childId = childId;    }
    public String getFirstName() {        return firstName;    }
    public void setFirstName(String firstName) {        this.firstName = firstName;    }
    public String getLastName() {        return lastName;    }
    public void setLastName(String lastName) {        this.lastName = lastName;    }
    public School getSchool() {        return school;    }
    public void setSchool(School school) {        this.school = school;    }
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
    public String getParentGuardianName() {        return parentGuardianName;   }
    public void setParentGuardianName(String parentGuardianName) {        this.parentGuardianName = parentGuardianName;   }
    public String getParentGuardianEmail() {        return parentGuardianEmail;    }
    public void setParentGuardianEmail(String parentGuardianEmail) {        this.parentGuardianEmail = parentGuardianEmail;    }
    public LocalDateTime getCreatedAt() {        return createdAt;    }
    public void setCreatedAt(LocalDateTime createdAt) {        this.createdAt = createdAt;    }
    public LocalDateTime getUpdatedAt() {        return updatedAt;    }
    public void setUpdatedAt(LocalDateTime updatedAt) {        this.updatedAt = updatedAt;    }
    public Set<ChildGoal> getChildGoals() {        return childGoals;    }
    public void setChildGoals(Set<ChildGoal> childGoals) {        this.childGoals = childGoals;    }


    public void addChildGoal(ChildGoal childGoal) {
        childGoals.add(childGoal);
        childGoal.setChild(this);
    }

    public void removeChildGoal(ChildGoal childGoal) {
        childGoals.remove(childGoal);
        childGoal.setChild(null);
    }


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
                ", childId='" + childId + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", school=" + (school != null ? school.getName() : "null") +
                ", dateOfBirth=" + dateOfBirth +
                ", active=" + active +
                '}';
    }
}