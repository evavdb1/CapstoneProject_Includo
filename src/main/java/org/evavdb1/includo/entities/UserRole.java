package org.evavdb1.includo.entities;

/**
 * Status of a goal assigned to a child
 */

public enum UserRole {
    ADMIN("Admin", "Volledige toegang - alles"),
    LEERONDERSTEUNER("Leerondersteuner", "Kan kinderen inschrijven, doelen toewijzen, evalueren, custom doelen maken"),
    ZORGLEERKRACHT("Zorgleerkracht", "Kan kinderen inschrijven, doelen toewijzen, evalueren, custom doelen maken"),
    LEERKRACHT("Leerkracht", "Kan kinderen inschrijven, doelen toewijzen, evalueren, custom doelen maken"),
    DIRECTEUR("Directeur", "Kan kinderen opzoeken en bekijken (enkel lezen)"),
    CLB("CLB", "Kan kinderen opzoeken en bekijken (enkel lezen)"),
    SCHOOL("School", "Kan kinderen opzoeken en bekijken (enkel lezen)");

    private final String displayName;
    private final String description;

    UserRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {        return displayName;    }
    public String getDescription() {        return description;    }

}