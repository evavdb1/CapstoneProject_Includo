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

    /**
     * Get abbreviation for a domain name
     * @param domein The domain name (e.g. "Nederlands", "Wiskunde")
     * @return The abbreviation (e.g. "NL", "WI") or "XX" if not found
     */
    public static String getAbbreviation(String domein) {
        if (domein == null || domein.trim().isEmpty()) {
            return "XX";
        }
        return DOMAIN_ABBREVIATIONS.getOrDefault(domein.trim(), "XX");
    }

    /**
     * Generate a custom goal ID in format BD_XX_001
     * BD = Bijkomend Doel (Additional Goal)
     * @param domein The domain name
     * @param sequenceNumber The sequence number for this domain
     * @return Formatted ID (e.g. "BD_NL_001", "BD_WI_042")
     */
    public static String generateCustomGoalId(String domein, int sequenceNumber) {
        String abbreviation = getAbbreviation(domein);
        return String.format("BD_%s_%03d", abbreviation, sequenceNumber);
    }

    /**
     * Check if a domain has a known abbreviation
     * @param domein The domain name
     * @return true if the domain has a mapping, false otherwise
     */
    public static boolean hasAbbreviation(String domein) {
        return domein != null && DOMAIN_ABBREVIATIONS.containsKey(domein.trim());
    }
}