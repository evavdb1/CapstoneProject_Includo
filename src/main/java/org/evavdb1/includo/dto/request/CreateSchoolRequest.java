package org.evavdb1.includo.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for creating a school (ADMIN only)
 */

public class CreateSchoolRequest {

    @NotBlank(message = "School name is required")
    private String name;

    private String address;
    private String phone;

    @Email(message = "Invalid email format")
    private String email;


    public CreateSchoolRequest() {    }

    public CreateSchoolRequest(String name) {
        this.name = name;
    }


    public String getName() {        return name;    }
    public void setName(String name) {        this.name = name;    }
    public String getAddress() {        return address;    }
    public void setAddress(String address) {        this.address = address;    }
    public String getPhone() {        return phone;    }
    public void setPhone(String phone) {        this.phone = phone;    }
    public String getEmail() {        return email;    }
    public void setEmail(String email) {        this.email = email;    }
}