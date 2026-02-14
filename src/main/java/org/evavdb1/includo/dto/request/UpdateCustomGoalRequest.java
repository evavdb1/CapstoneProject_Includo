package org.evavdb1.includo.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for updating custom goal
 */

public class UpdateCustomGoalRequest {

    @NotBlank(message = "Doel description is required")
    private String doel;

    @NotBlank(message = "Domein is required")
    private String domein;

    private String subdomein;

    public String getDoel() {        return doel;    }
    public void setDoel(String doel) {        this.doel = doel;    }
    public String getDomein() {        return domein;    }
    public void setDomein(String domein) {        this.domein = domein;    }
    public String getSubdomein() {        return subdomein;    }
    public void setSubdomein(String subdomein) {        this.subdomein = subdomein;    }
}