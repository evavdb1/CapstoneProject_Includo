package org.evavdb1.includo.dto.request;

import jakarta.validation.constraints.Email;
import org.evavdb1.includo.entities.UserRole;

/**
 * Request DTO for updating user information (ADMIN only)
 * All fields optional - only update what's provided
 */

public class UpdateUserRequest {

    @Email(message = "Invalid email format")
    private String email;

    private String firstName;
    private String lastName;
    private UserRole role;
    private Long schoolId;


    public UpdateUserRequest() {    }


    public String getEmail() {        return email;    }
    public void setEmail(String email) {        this.email = email;    }
    public String getFirstName() {        return firstName;    }
    public void setFirstName(String firstName) {        this.firstName = firstName;    }
    public String getLastName() {        return lastName;    }
    public void setLastName(String lastName) {        this.lastName = lastName;    }
    public UserRole getRole() {        return role;    }
    public void setRole(UserRole role) {        this.role = role;    }
    public Long getSchoolId() {        return schoolId;    }
    public void setSchoolId(Long schoolId) {        this.schoolId = schoolId;    }
}