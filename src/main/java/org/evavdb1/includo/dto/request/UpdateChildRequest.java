package org.evavdb1.includo.dto.request;

import jakarta.validation.constraints.Email;
import java.time.LocalDate;

/**
 * Request DTO for updating child information
 * All fields optional - only send what needs to be updated
 */

public class UpdateChildRequest {

    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private int currentLeerjaar;
    private String schoolYear;
    private LocalDate iacReceivedDate;
    private String parentGuardianName;

    @Email(message = "Invalid email format")
    private String parentGuardianEmail;

    private String notes;


    public UpdateChildRequest() {    }


    public String getFirstName() {        return firstName;    }
    public void setFirstName(String firstName) {        this.firstName = firstName;    }
    public String getLastName() {        return lastName;    }
    public void setLastName(String lastName) {        this.lastName = lastName;    }
    public LocalDate getDateOfBirth() {        return dateOfBirth;    }
    public void setDateOfBirth(LocalDate dateOfBirth) {        this.dateOfBirth = dateOfBirth;    }
    public int getCurrentLeerjaar() {        return currentLeerjaar;    }
    public void setCurrentLeerjaar(int currentLeerjaar) {        this.currentLeerjaar = currentLeerjaar;    }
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