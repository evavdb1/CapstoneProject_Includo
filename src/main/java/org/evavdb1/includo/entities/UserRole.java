package org.evavdb1.includo.entities;

public enum UserRole {


        ADMIN("Admin", "Volledige toegang tot systeem"),
        ZORGLEERKRACHT("Zorgleerkracht", "Kan kinderen toevoegen, doelen beheren, evaluaties maken"),
        LEERKRACHT("Leerkracht", "Kan kinderen volgen, evaluaties maken, commentaar toevoegen"),
        ZORGONDERSTEUNER("Zorgondersteuner", "Externe begeleider, kan kinderen volgen en evalueren"),
        DIRECTEUR("Directeur", "Kan alle kinddossiers bekijken en rapporten genereren"),
        CLB("CLB", "Kan kinddossiers bekijken"),
        SCHOOL("School", "Kan kinddossiers bekijken");

        private final String displayName;
        private final String description;

        UserRole(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        public String getDisplayName() {            return displayName;        }
        public String getDescription() {            return description;        }

    }
