package org.evavdb1.includo.mappers;

import org.evavdb1.includo.dto.response.AuthResponse;
import org.evavdb1.includo.entities.User;

/**
 * Mapper for building authentication responses
 */

public class AuthMapper {

    /**
     * Create AuthResponse with JWT token and user info
     *
     * @param token JWT token
     * @param user User entity
     * @return AuthResponse DTO
     */
    public static AuthResponse toAuthResponse(String token, User user) {
        if (user == null) {
            return null;
        }

        return new AuthResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.getSchool() != null ? user.getSchool().getId() : null,
                user.getSchool() != null ? user.getSchool().getName() : null
        );
    }
}