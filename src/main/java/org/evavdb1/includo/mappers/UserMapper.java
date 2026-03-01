package org.evavdb1.includo.mappers;

import org.evavdb1.includo.dto.response.SchoolSummaryDTO;
import org.evavdb1.includo.dto.response.UserResponse;
import org.evavdb1.includo.dto.response.UserSummaryDTO;
import org.evavdb1.includo.entities.User;

public class UserMapper {


    public static UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole());
        response.setRoleDisplayName(user.getRole().getDisplayName());

        if (user.getSchool() != null) {
            response.setSchool(new SchoolSummaryDTO(
                    user.getSchool().getId(),
                    user.getSchool().getName()
            ));
        }

        response.setActive(user.getActive());
        response.setLastLogin(user.getLastLogin());

        return response;
    }


    public static UserSummaryDTO toSummary(User user) {
        if (user == null) {
            return null;
        }

        return new UserSummaryDTO(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getRole()
        );
    }
}