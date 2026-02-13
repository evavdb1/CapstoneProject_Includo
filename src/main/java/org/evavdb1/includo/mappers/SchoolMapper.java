package org.evavdb1.includo.mappers;

import org.evavdb1.includo.dto.response.SchoolResponse;
import org.evavdb1.includo.dto.response.SchoolSummaryDTO;
import org.evavdb1.includo.entities.School;

/**
 * Mapper for School entity <-> DTO conversions
 */

public class SchoolMapper {

    /**
     * Convert School entity to SchoolResponse DTO
     */
    public static SchoolResponse toResponse(School school) {
        if (school == null) {
            return null;
        }

        SchoolResponse response = new SchoolResponse();
        response.setId(school.getId());
        response.setName(school.getName());
        response.setAddress(school.getAddress());
        response.setPhone(school.getPhone());
        response.setEmail(school.getEmail());
        response.setActive(school.getActive());

        return response;
    }

    /**
     * Convert School entity to SchoolSummaryDTO (for nested/dropdowns)
     */
    public static SchoolSummaryDTO toSummary(School school) {
        if (school == null) {
            return null;
        }

        return new SchoolSummaryDTO(
                school.getId(),
                school.getName()
        );
    }
}