package org.evavdb1.includo.entities;


public enum GoalStatus {
    NOT_STARTED("Niet begonnen"),
    IN_PROGRESS("Bezig"),
    ACHIEVED("Behaald"),
    ADJUSTED("Aangepast"),
    DISCONTINUED("Stopgezet");

    private final String dutchName;

    GoalStatus(String dutchName) {
        this.dutchName = dutchName;
    }

    public String getDutchName() {        return dutchName;    }

}