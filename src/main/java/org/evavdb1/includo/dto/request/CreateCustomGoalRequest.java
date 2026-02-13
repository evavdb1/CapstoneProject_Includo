package org.evavdb1.includo.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for creating a custom goal (BD_XX_001)
 */

public class CreateCustomGoalRequest {

    @NotBlank(message = "Goal description is required")
    private String doel;

    @NotBlank(message = "Domain is required")
    private String domein;

    private String subdomein;


    public CreateCustomGoalRequest() {    }

    public CreateCustomGoalRequest(String doel, String domein) {
        this.doel = doel;
        this.domein = domein;
    }


    public String getDoel() {        return doel;    }
    public void setDoel(String doel) {        this.doel = doel;    }
    public String getDomein() {        return domein;    }
    public void setDomein(String domein) {        this.domein = domein;    }
    public String getSubdomein() {        return subdomein;    }
    public void setSubdomein(String subdomein) {        this.subdomein = subdomein;    }
}