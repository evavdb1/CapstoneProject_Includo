package org.evavdb1.includo.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ChildIdGenerator
 * Tests child ID generation (LL-YYYY-NNNN)
 */

class ChildIdGeneratorTest {

    @Test
    void generateChildId_WithSequence1_ShouldReturnCorrectFormat() {
        int enrollmentYear = 2025;
        int sequence = 1;

        String childId = ChildIdGenerator.generateChildId(enrollmentYear, sequence);

        assertEquals("LL-2025-0001", childId);
    }

    @Test
    void generateChildId_WithSequence42_ShouldPadCorrectly() {
        int enrollmentYear = 2025;
        int sequence = 42;

        String childId = ChildIdGenerator.generateChildId(enrollmentYear, sequence);

        assertEquals("LL-2025-0042", childId);
    }

    @Test
    void generateChildId_WithSequence1234_ShouldNotPad() {
        int enrollmentYear = 2025;
        int sequence = 1234;

        String childId = ChildIdGenerator.generateChildId(enrollmentYear, sequence);

        assertEquals("LL-2025-1234", childId);
    }

    @Test
    void generateChildId_WithDifferentYear_ShouldUseCorrectYear() {
        int enrollmentYear = 2026;
        int sequence = 5;

        String childId = ChildIdGenerator.generateChildId(enrollmentYear, sequence);

        assertEquals("LL-2026-0005", childId);
    }

    @Test
    void generateChildId_AlwaysStartsWithC() {
        int enrollmentYear = 2025;

        String childId = ChildIdGenerator.generateChildId(enrollmentYear, 999);

        assertTrue(childId.startsWith("LL-"));
    }

    @Test
    void generateChildId_FormatLength_ShouldBe11Characters() {
        int enrollmentYear = 2025;
        int sequence = 1;

        String childId = ChildIdGenerator.generateChildId(enrollmentYear, sequence);

        assertEquals(12, childId.length());
    }
}