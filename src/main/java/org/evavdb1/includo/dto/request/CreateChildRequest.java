package org.evavdb1.includo.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * Request DTO for enrolling a new child
 */

public class CreateChildRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    private LocalDate dateOfBirth;

    private Long schoolId;

    private String currentGrade;  // e.g. "1ste leerjaar"

    private String schoolYear;  // e.g. "2024-2025"

    private LocalDate iacReceivedDate;

    private String parentGuardianName;

    @Email(message = "Invalid email format")
    private String parentGuardianEmail;

    private String notes;

    public CreateChildRequest() {    }


    public String getFirstName() {        return firstName;    }
    public void setFirstName(String firstName) {        this.firstName = firstName;    }
    public String getLastName() {        return lastName;    }
    public void setLastName(String lastName) {        this.lastName = lastName;    }
    public LocalDate getDateOfBirth() {        return dateOfBirth;    }
    public void setDateOfBirth(LocalDate dateOfBirth) {        this.dateOfBirth = dateOfBirth;    }
    public Long getSchoolId() {        return schoolId;    }
    public void setSchoolId(Long schoolId) {        this.schoolId = schoolId;    }
    public String getCurrentGrade() {        return currentGrade;    }
    public void setCurrentGrade(String currentGrade) {        this.currentGrade = currentGrade;    }
    public String getSchoolYear() {        return schoolYear;    }
    public void setSchoolYear(String schoolYear) {        this.schoolYear = schoolYear;    }
    public LocalDate getIacReceivedDate() {        return iacReceivedDate;    }
    public void setIacReceivedDate(LocalDate iacReceivedDate) {        this.iacReceivedDate = iacReceivedDate;    }
    public String getParentGuardianName() {        return parentGuardianName;    }
    public void setParentGuardianName(String parentGuardianName) {        this.parentGuardianName = parentGuardianName;    }
    public String getParentGuardianEmail() {        return parentGuardianEmail;    }
    public void setParentGuardianEmail(String parentGuardianEmail) {        this.parentGuardianEmail = parentGuardianEmail;    }
    public String getNotes() {        return notes;    }
    public void setNotes(String notes) {        this.notes = notes;    }
}