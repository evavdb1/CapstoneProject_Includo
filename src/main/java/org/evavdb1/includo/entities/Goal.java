package org.evavdb1.includo.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * Goal entity - represents both Leerdoelen (GC) and Ontwikkelingsdoelen (Type 1,2,7,8)
 * Can be imported from government database OR created by teachers (custom ontwikkelingsdoelen)
 */

@Entity
@Table(name = "goals", indexes = {
        @Index(name = "idx_domein", columnList = "domein"),
        @Index(name = "idx_subdomein", columnList = "subdomein"),
        @Index(name = "idx_actief", columnList = "actief"),
        @Index(name = "idx_is_custom", columnList = "is_custom")
})
public class Goal {

    @Id
    @Column(name = "doel_id", nullable = false, unique = true)
    private String doelId;  // format: "T2_CT_001" or "GC4_4.1.1" or "BD_XX_001"

    @Column(name = "titel", length = 500)
    private String titel;

    @Column(name = "doel", length = 5000, nullable = false)
    private String doel;

    @Column(name = "domein", nullable = false)
    private String domein;

    @Column(name = "subdomein")
    private String subdomein;

    @Column(name = "type_doel")
    private String typeDoel;

    @Column(name = "onderwijsniveau")
    private String onderwijsniveau;

    @Column(name = "type")
    private String type;

    @Column(name = "bron")
    private String bron;

    @Column(name = "actief", nullable = false)
    private Boolean actief;

    @Column(name = "is_custom", nullable = false)
    private Boolean isCustom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;


    public Goal() {    }

    public Goal(String doelId, String doel, String domein, String subdomein,
                String typeDoel, String onderwijsniveau, String type, String bron, Boolean actief) {
        this.doelId = doelId;
        this.doel = doel;
        this.domein = domein;
        this.subdomein = subdomein;
        this.typeDoel = typeDoel;
        this.onderwijsniveau = onderwijsniveau;
        this.type = type;
        this.bron = bron;
        this.actief = actief;
        this.isCustom = false;  // Default for government goals
    }

    public Goal(String doelId, String doel, String domein, String subdomein, User createdBy) {
        this.doelId = doelId;
        this.doel = doel;
        this.domein = domein;
        this.subdomein = subdomein;
        this.typeDoel = "Ontwikkelingsdoel";
        this.type = "Custom";
        this.bron = "School";
        this.actief = true;
        this.isCustom = true;
        this.createdBy = createdBy;
    }

    // JPA Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (actief == null) {
            actief = true;
        }
        if (isCustom == null) {
            isCustom = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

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
    public LocalDateTime getCreatedAt() {        return createdAt;    }
    public void setCreatedAt(LocalDateTime createdAt) {        this.createdAt = createdAt;    }
    public LocalDateTime getUpdatedAt() {        return updatedAt;    }
    public void setUpdatedAt(LocalDateTime updatedAt) {        this.updatedAt = updatedAt;    }
    public Boolean getIsCustom() {        return isCustom;    }
    public void setIsCustom(Boolean isCustom) {        this.isCustom = isCustom;    }
    public User getCreatedBy() {        return createdBy;    }
    public void setCreatedBy(User createdBy) {        this.createdBy = createdBy;    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Goal goal = (Goal) o;
        return doelId != null && doelId.equals(goal.doelId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Goal{" +
                "doelId='" + doelId + '\'' +
                ", domein='" + domein + '\'' +
                ", subdomein='" + subdomein + '\'' +
                ", typeDoel='" + typeDoel + '\'' +
                ", actief=" + actief +
                ", isCustom=" + isCustom +
                '}';
    }
}