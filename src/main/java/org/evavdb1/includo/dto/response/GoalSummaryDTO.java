package org.evavdb1.includo.dto.response;

/**
 * Summary DTO for Goal (used in nested responses like ChildGoal)
 */

public class GoalSummaryDTO {

    private String doelId;
    private String titel;
    private String doel;
    private String domein;
    private String subdomein;
    private Boolean isCustom;


    public GoalSummaryDTO() {    }


    public String getDoelId() {        return doelId;    }
    public void setDoelId(String doelId) {        this.doelId = doelId;    }
    public String getTitel() {        return titel;    }
    public void setTitel(String titel) {        this.titel = titel;    }
    public String getDoel() {        return doel;    }
    public void setDoel(String doel) {        this.doel = doel;    }
    public String getDomein() {        return domein;    }
    public void setDomein(String domein) {        this.domein = domein;    }
    public String getSubdomein() {        return subdomein;    }
    public void setSubdomein(String subdomein) {        this.subdomein = subdomein;    }
    public Boolean getIsCustom() {        return isCustom;    }
    public void setIsCustom(Boolean isCustom) {        this.isCustom = isCustom;    }
}