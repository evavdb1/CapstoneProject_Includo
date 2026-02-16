package org.evavdb1.includo.mappers;

import org.evavdb1.includo.dto.response.ChildResponse;
import org.evavdb1.includo.dto.response.ChildSummaryDTO;
import org.evavdb1.includo.dto.response.SchoolSummaryDTO;
import org.evavdb1.includo.entities.Child;
import java.time.LocalDate;
import java.time.Period;

/**
 * Mapper for Child entity <-> DTO conversions
 */

public class ChildMapper {

    /**
     * Convert Child entity to ChildResponse DTO
     */
    public static ChildResponse toResponse(Child child) {
        if (child == null) return null;

        ChildResponse response = new ChildResponse();
        response.setId(child.getId());
        response.setChildId(child.getChildId());
        response.setFirstName(child.getFirstName());
        response.setLastName(child.getLastName());
        response.setDateOfBirth(child.getDateOfBirth());
        response.setEnrollmentDate(child.getEnrollmentDate());
        response.setCurrentGrade(child.getCurrentGrade());
        response.setSchoolYear(child.getSchoolYear());
        response.setNotes(child.getNotes());
        response.setActive(child.getActive());

        // IAC document fields - ADD THESE
        response.setIacReceivedDate(child.getIacReceivedDate());
        response.setIacDocumentPath(child.getIacDocumentPath());
        response.setHasIacDocument(child.getIacDocumentPath() != null && !child.getIacDocumentPath().isEmpty());

        response.setParentGuardianName(child.getParentGuardianName());
        response.setParentGuardianEmail(child.getParentGuardianEmail());

        if (child.getSchool() != null) {
            response.setSchool(SchoolMapper.toSummary(child.getSchool()));
        }

        return response;
    }

    /**
     * Convert Child entity to ChildSummaryDTO (for lists)
     */
    public static ChildSummaryDTO toSummary(Child child) {
        if (child == null) {
            return null;
        }

        ChildSummaryDTO summary = new ChildSummaryDTO();
        summary.setId(child.getId());
        summary.setChildId(child.getChildId());
        summary.setFullName(child.getFullName());
        summary.setDateOfBirth(child.getDateOfBirth());
        summary.setAge(calculateAge(child.getDateOfBirth()));
        summary.setSchoolName(child.getSchool() != null ? child.getSchool().getName() : null);
        summary.setCurrentGrade(child.getCurrentGrade());
        summary.setSchoolYear(child.getSchoolYear());

        return summary;
    }

    /**
     * Calculate age from date of birth
     */
    private static Integer calculateAge(LocalDate dateOfBirth) {
        if (dateOfBirth == null) {
            return null;
        }
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
}