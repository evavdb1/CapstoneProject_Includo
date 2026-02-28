package org.evavdb1.includo.util;

import java.util.HashMap;
import java.util.Map;

public class DomainAbbreviationMapper {

    private static final Map<String, String> DOMAIN_ABBREVIATIONS = new HashMap<>();

    static {
        DOMAIN_ABBREVIATIONS.put("Communicatie & Taal", "CT");
        DOMAIN_ABBREVIATIONS.put("Leren leren", "LL");
        DOMAIN_ABBREVIATIONS.put("Motorische ontwikkeling & LO", "LO");
        DOMAIN_ABBREVIATIONS.put("Muzische vorming", "MV");
        DOMAIN_ABBREVIATIONS.put("Sociaal-emotionele ontwikkeling", "SEO");
        DOMAIN_ABBREVIATIONS.put("Wereldoriëntatie", "WO");
        DOMAIN_ABBREVIATIONS.put("Dovencultuur", "WO");
        DOMAIN_ABBREVIATIONS.put("Wiskunde", "WI");
        DOMAIN_ABBREVIATIONS.put("Nederlands", "NL");
        DOMAIN_ABBREVIATIONS.put("Vlaamse Gebarentaal", "VG");
        DOMAIN_ABBREVIATIONS.put("ICT", "ICT");
    }


    public static String getAbbreviation(String domein) {
        if (domein == null || domein.trim().isEmpty()) {
            return "XX";
        }
        return DOMAIN_ABBREVIATIONS.getOrDefault(domein.trim(), "XX");
    }


    public static String generateCustomGoalId(String domein, int sequenceNumber) {
        String abbreviation = getAbbreviation(domein);
        return String.format("BD_%s_%03d", abbreviation, sequenceNumber);
    }

}