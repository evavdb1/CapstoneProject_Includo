package org.evavdb1.includo.dto.response;

import org.evavdb1.includo.entities.UserRole;

/**
 * Response DTO after successful login
 * Contains JWT token and user information
 */

public class AuthResponse {

    private String token;
    private String type = "Bearer";
    private Long userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private UserRole role;
    private Long schoolId;
    private String schoolName;


    public AuthResponse() {    }

    public AuthResponse(String token, Long userId, String username, String email,
                        String firstName, String lastName, UserRole role,
                        Long schoolId, String schoolName) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.schoolId = schoolId;
        this.schoolName = schoolName;
    }


    public String getToken() {        return token;    }
    public void setToken(String token) {        this.token = token;    }
    public String getType() {        return type;    }
    public void setType(String type) {        this.type = type;    }
    public Long getUserId() {        return userId;    }
    public void setUserId(Long userId) {        this.userId = userId;    }
    public String getUsername() {        return username;    }
    public void setUsername(String username) {        this.username = username;    }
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
    public String getSchoolName() {        return schoolName;    }
    public void setSchoolName(String schoolName) {        this.schoolName = schoolName;    }
}