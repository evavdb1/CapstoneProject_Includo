package org.evavdb1.includo.util;

import java.time.Year;

public class ChildIdGenerator {

    /**
     * Generate a child ID based on enrollment year and sequence number
     * @param enrollmentYear The year the child was enrolled in Includo (e.g. 2024)
     * @param sequenceNumber The sequence number for this year (1, 2, 3, etc.)
     * @return Formatted child ID (e.g. "LL-2024-0001")
     */
    public static String generateChildId(int enrollmentYear, int sequenceNumber) {
        return String.format("LL-%d-%04d", enrollmentYear, sequenceNumber);
    }

    /**
     * Generate a child ID using current year and sequence number
     * @param sequenceNumber The sequence number for this year
     * @return Formatted child ID (e.g. "LL-2024-0001")
     */
    public static String generateChildId(int sequenceNumber) {
        int currentYear = Year.now().getValue();
        return generateChildId(currentYear, sequenceNumber);
    }

    /**
     * Extract the enrollment year from a child ID
     * @param childId The child ID (e.g. "LL-2024-0001")
     * @return The enrollment year (e.g. 2024), or -1 if invalid format
     */
    public static int extractEnrollmentYear(String childId) {
        if (childId == null || !childId.matches("LL-\\d{4}-\\d{4}")) {
            return -1;
        }
        try {
            String yearPart = childId.substring(2, 6);
            return Integer.parseInt(yearPart);
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Extract the sequence number from a child ID
     * @param childId The child ID (e.g. "LL-2024-0001")
     * @return The sequence number (e.g. 1), or -1 if invalid format
     */
    public static int extractSequenceNumber(String childId) {
        if (childId == null || !childId.matches("LL-\\d{4}-\\d{4}")) {
            return -1;
        }
        try {
            String sequencePart = childId.substring(7);
            return Integer.parseInt(sequencePart);
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Validate if a string is a valid child ID format
     * @param childId The child ID to validate
     * @return true if valid format, false otherwise
     */
    public static boolean isValidChildId(String childId) {
        return childId != null && childId.matches("LL-\\d{4}-\\d{4}");
    }
}