package org.evavdb1.includo.util;

public class ChildIdGenerator {

    public static String generateChildId(int enrollmentYear, int sequenceNumber) {
        return String.format("LL-%d-%04d", enrollmentYear, sequenceNumber);
    }

}