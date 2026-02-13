package org.evavdb1.includo.dto.response;

import org.evavdb1.includo.entities.UserRole;
import java.time.LocalDateTime;

/**
 * Response DTO for User (without password)
 */

public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String fullName;
    private UserRole role;
    private String roleDisplayName;
    private SchoolSummaryDTO school;
    private Boolean active;
    private LocalDateTime lastLogin;


    public UserResponse() {    }


    public Long getId() {        return id;    }
    public void setId(Long id) {        this.id = id;    }
    public String getUsername() {        return username;    }
    public void setUsername(String username) {        this.username = username;    }
    public String getEmail() {        return email;    }
    public void setEmail(String email) {        this.email = email;    }
    public String getFirstName() {        return firstName;    }
    public void setFirstName(String firstName) {        this.firstName = firstName;    }
    public String getLastName() {        return lastName;    }
    public void setLastName(String lastName) {        this.lastName = lastName;    }
    public String getFullName() {        return fullName;    }
    public void setFullName(String fullName) {        this.fullName = fullName;    }
    public UserRole getRole() {        return role;    }
    public void setRole(UserRole role) {        this.role = role;    }
    public String getRoleDisplayName() {        return roleDisplayName;    }
    public void setRoleDisplayName(String roleDisplayName) {        this.roleDisplayName = roleDisplayName;    }
    public SchoolSummaryDTO getSchool() {        return school;    }
    public void setSchool(SchoolSummaryDTO school) {        this.school = school;    }
    public Boolean getActive() {        return active;    }
    public void setActive(Boolean active) {        this.active = active;    }
    public LocalDateTime getLastLogin() {        return lastLogin;    }
    public void setLastLogin(LocalDateTime lastLogin) {        this.lastLogin = lastLogin;    }
}