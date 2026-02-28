package org.evavdb1.includo.dto.response;

import java.time.LocalDate;

/**
 * Summary DTO for Child (used in lists/search results)
 * Contains only essential information
 */

public class ChildSummaryDTO {

    private Long id;
    private String childId;  // C-YYYY-NNNN
    private String fullName;
    private LocalDate dateOfBirth;
    private Integer age;
    private String schoolName;
    private Long schoolId;
    private int leerjaar;
    private String schoolYear;
    private boolean hasIacDocument;
    private boolean active;

    public ChildSummaryDTO() {    }


    public Long getId() {        return id;    }
    public void setId(Long id) {        this.id = id;    }
    public String getChildId() {        return childId;    }
    public void setChildId(String childId) {        this.childId = childId;    }
    public String getFullName() {        return fullName;    }
    public void setFullName(String fullName) {        this.fullName = fullName;    }
    public LocalDate getDateOfBirth() {        return dateOfBirth;    }
    public void setDateOfBirth(LocalDate dateOfBirth) {        this.dateOfBirth = dateOfBirth;    }
    public Integer getAge() {        return age;    }
    public void setAge(Integer age) {        this.age = age;    }
    public String getSchoolName() {        return schoolName;    }
    public void setSchoolName(String schoolName) {        this.schoolName = schoolName;    }
    public Long getSchoolId() { return schoolId; }
    public void setSchoolId(Long schoolId) { this.schoolId = schoolId; }
    public int getLeerjaar() {        return leerjaar;    }
    public void setLeerjaar(int leerjaar) {        this.leerjaar = leerjaar;    }
    public String getSchoolYear() {        return schoolYear;    }
    public void setSchoolYear(String schoolYear) {        this.schoolYear = schoolYear;    }
    public boolean isHasIacDocument() { return hasIacDocument; }
    public void setHasIacDocument(boolean hasIacDocument) { this.hasIacDocument = hasIacDocument; }
    public boolean isActive() {        return active;    }
    public void setActive(boolean active) {        this.active = active;    }
}