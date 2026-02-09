package org.evavdb1.includo.repositories;

import org.evavdb1.includo.entities.School;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository for School entity
 * Manages schools in the system
 */

@Repository
public interface SchoolRepository extends JpaRepository<School, Long> {

    Optional<School> findByName(String name);
    List<School> findByActiveTrue();
    boolean existsByName(String name);
    List<School> findByNameContainingIgnoreCase(String name);
}