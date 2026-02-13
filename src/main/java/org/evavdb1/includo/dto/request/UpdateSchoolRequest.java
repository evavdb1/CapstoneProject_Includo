package org.evavdb1.includo.dto.request;

import jakarta.validation.constraints.Email;

/**
 * Request DTO for updating school (ADMIN only)
 * All fields optional
 */

public class UpdateSchoolRequest {

    private String name;
    private String address;
    private String phone;

    @Email(message = "Invalid email format")
    private String email;


    public UpdateSchoolRequest() {    }


    public String getName() {        return name;    }
    public void setName(String name) {        this.name = name;    }
    public String getAddress() {        return address;    }
    public void setAddress(String address) {        this.address = address;    }
    public String getPhone() {        return phone;    }
    public void setPhone(String phone) {        this.phone = phone;    }
    public String getEmail() {        return email;    }
    public void setEmail(String email) {        this.email = email;    }
}