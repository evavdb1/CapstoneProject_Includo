package org.evavdb1.includo.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * User entity - represents users of the Includo system
 * (Zorgleerkracht, Leerkracht, Zorgondersteuner, Directeur, CLB, Admin)
 */

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "username", unique = true, nullable = false)
    private String username;

    @NotBlank
    @Email
    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @NotBlank
    @Column(name = "password", nullable = false)
    private String password;

    @NotBlank
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @NotBlank
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private UserRole role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id")
    private School school;  // school (null for ADMIN and LEERONDERSTEUNER)

    @Column(name = "active", nullable = false)
    private Boolean active;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;


    public User() {    }

    public User(String username, String email, String password, String firstName,
                String lastName, UserRole role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.active = true;
        this.school = null;
    }


    // JPA Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (active == null) {
            active = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }


    public String getFullName() {
        return firstName + " " + lastName;
    }

    public boolean canModifyData() {
        return role == UserRole.ADMIN ||
                role == UserRole.LEERONDERSTEUNER ||
                role == UserRole.ZORGLEERKRACHT ||
                role == UserRole.LEERKRACHT;
    }

    public boolean isViewOnly() {
        return role == UserRole.DIRECTEUR ||
                role == UserRole.CLB ||
                role == UserRole.SCHOOL;
    }

    public boolean canCreateCustomGoals() {
        return role == UserRole.ADMIN ||
                role == UserRole.LEERONDERSTEUNER ||
                role == UserRole.ZORGLEERKRACHT ||
                role == UserRole.LEERKRACHT;
    }

    public boolean canEnrollChildren() {
        return role == UserRole.ADMIN ||
                role == UserRole.LEERONDERSTEUNER ||
                role == UserRole.ZORGLEERKRACHT ||
                role == UserRole.LEERKRACHT;
    }

    public boolean isSchoolRestricted() {
        return role == UserRole.LEERKRACHT ||
                role == UserRole.ZORGLEERKRACHT ||
                role == UserRole.DIRECTEUR ||
                role == UserRole.SCHOOL;
    }

    public boolean canAccessAllSchools() {
        return role == UserRole.ADMIN ||
                role == UserRole.LEERONDERSTEUNER ||
                role == UserRole.CLB;
    }

    public Long getId() {        return id;    }
    public void setId(Long id) {        this.id = id;    }
    public String getUsername() {        return username;    }
    public void setUsername(String username) {        this.username = username;    }
    public String getEmail() {        return email;    }
    public void setEmail(String email) {        this.email = email;    }
    public String getPassword() {        return password;    }
    public void setPassword(String password) {        this.password = password;    }
    public String getFirstName() {        return firstName;    }
    public void setFirstName(String firstName) {        this.firstName = firstName;    }
    public String getLastName() {        return lastName;    }
    public void setLastName(String lastName) {        this.lastName = lastName;    }
    public UserRole getRole() {        return role;    }
    public void setRole(UserRole role) {        this.role = role;    }
    public School getSchool() {        return school;    }
    public void setSchool(School school) {        this.school = school;    }
    public Boolean getActive() {        return active;    }
    public void setActive(Boolean active) {        this.active = active;    }
    public LocalDateTime getLastLogin() {        return lastLogin;    }
    public void setLastLogin(LocalDateTime lastLogin) {        this.lastLogin = lastLogin;    }
    public LocalDateTime getCreatedAt() {        return createdAt;    }
    public void setCreatedAt(LocalDateTime createdAt) {        this.createdAt = createdAt;    }
    public LocalDateTime getUpdatedAt() {        return updatedAt;    }
    public void setUpdatedAt(LocalDateTime updatedAt) {        this.updatedAt = updatedAt;    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return username != null && username.equals(user.username);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", role=" + role +
                ", active=" + active +
                '}';
    }
}