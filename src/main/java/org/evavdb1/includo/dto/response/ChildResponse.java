package org.evavdb1.includo.dto.response;

import java.time.LocalDate;

/**
 * Response DTO for Child
 * Full details (for individual child view)
 */

public class ChildResponse {

    private Long id;
    private String childId;  // C-YYYY-NNNN
    private String firstName;
    private String lastName;
    private String fullName;
    private LocalDate dateOfBirth;
    private Integer age;  // Calculated
    private SchoolSummaryDTO school;
    private LocalDate enrollmentDate;
    private String currentGrade;
    private String schoolYear;
    private LocalDate iacReceivedDate;
    private String iacDocumentPath;
    private String parentGuardianName;
    private String parentGuardianEmail;
    private String notes;
    private Boolean active;
    private boolean hasIacDocument;


    public ChildResponse() {    }


    public Long getId() {        return id;    }
    public void setId(Long id) {        this.id = id;    }
    public String getChildId() {        return childId;    }
    public void setChildId(String childId) {        this.childId = childId;    }
    public String getFirstName() {        return firstName;    }
    public void setFirstName(String firstName) {        this.firstName = firstName;    }
    public String getLastName() {        return lastName;    }
    public void setLastName(String lastName) {        this.lastName = lastName;    }
    public String getFullName() {        return fullName;    }
    public void setFullName(String fullName) {        this.fullName = fullName;    }
    public LocalDate getDateOfBirth() {        return dateOfBirth;    }
    public void setDateOfBirth(LocalDate dateOfBirth) {        this.dateOfBirth = dateOfBirth;    }
    public Integer getAge() {        return age;    }
    public void setAge(Integer age) {        this.age = age;    }
    public SchoolSummaryDTO getSchool() {        return school;    }
    public void setSchool(SchoolSummaryDTO school) {        this.school = school;    }
    public LocalDate getEnrollmentDate() {        return enrollmentDate;    }
    public void setEnrollmentDate(LocalDate enrollmentDate) {        this.enrollmentDate = enrollmentDate;    }
    public String getCurrentGrade() {        return currentGrade;    }
    public void setCurrentGrade(String currentGrade) {        this.currentGrade = currentGrade;    }
    public String getSchoolYear() {        return schoolYear;    }
    public void setSchoolYear(String schoolYear) {        this.schoolYear = schoolYear;    }
    public LocalDate getIacReceivedDate() {        return iacReceivedDate;    }
    public void setIacReceivedDate(LocalDate iacReceivedDate) {        this.iacReceivedDate = iacReceivedDate;    }
    public String getIacDocumentPath() {        return iacDocumentPath;    }
    public void setIacDocumentPath(String iacDocumentPath) {        this.iacDocumentPath = iacDocumentPath;    }
    public String getParentGuardianName() {        return parentGuardianName;    }
    public void setParentGuardianName(String parentGuardianName) {        this.parentGuardianName = parentGuardianName;    }
    public String getParentGuardianEmail() {        return parentGuardianEmail;    }
    public void setParentGuardianEmail(String parentGuardianEmail) {        this.parentGuardianEmail = parentGuardianEmail;    }
    public String getNotes() {        return notes;    }
    public void setNotes(String notes) {        this.notes = notes;    }
    public Boolean getActive() {        return active;    }
    public void setActive(Boolean active) {        this.active = active;    }
    public boolean isHasIacDocument() {        return hasIacDocument;    }
    public void setHasIacDocument(boolean hasIacDocument) {        this.hasIacDocument = hasIacDocument;    }
}