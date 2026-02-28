package org.evavdb1.includo.repositories;

import org.evavdb1.includo.entities.School;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.entities.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByUsernameAndActiveTrue(String username);
    List<User> findByActiveTrue();
    List<User> findByRoleAndActiveTrue(UserRole role);
    List<User> findBySchool(School school);
    List<User> findBySchoolAndActiveTrue(School school);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}