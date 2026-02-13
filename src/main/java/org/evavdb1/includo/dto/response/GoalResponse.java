package org.evavdb1.includo.dto.response;

/**
 * Response DTO for Goal
 */

public class GoalResponse {

    private String doelId;  // Primary key
    private String titel;
    private String doel;
    private String domein;
    private String subdomein;
    private String typeDoel;  // "Leerdoel" or "Ontwikkelingsdoel"
    private String onderwijsniveau;
    private String type;  // GC4, GC6, TB, T2, T7, etc.
    private String bron;
    private Boolean actief;
    private Boolean isCustom;
    private UserSummaryDTO createdBy;  // Only for custom goals


    public GoalResponse() {    }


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
    public String getTypeDoel() {        return typeDoel;    }
    public void setTypeDoel(String typeDoel) {        this.typeDoel = typeDoel;    }
    public String getOnderwijsniveau() {        return onderwijsniveau;    }
    public void setOnderwijsniveau(String onderwijsniveau) {        this.onderwijsniveau = onderwijsniveau;    }
    public String getType() {        return type;    }
    public void setType(String type) {        this.type = type;    }
    public String getBron() {        return bron;    }
    public void setBron(String bron) {        this.bron = bron;    }
    public Boolean getActief() {        return actief;    }
    public void setActief(Boolean actief) {        this.actief = actief;    }
    public Boolean getIsCustom() {        return isCustom;    }
    public void setIsCustom(Boolean isCustom) {        this.isCustom = isCustom;    }
    public UserSummaryDTO getCreatedBy() {        return createdBy;    }
    public void setCreatedBy(UserSummaryDTO createdBy) {        this.createdBy = createdBy;    }
}