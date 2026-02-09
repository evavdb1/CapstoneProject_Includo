package org.evavdb1.includo.repositories;

import org.evavdb1.includo.entities.Child;
import org.evavdb1.includo.entities.School;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Child entity
 * Handles school-based filtering for access control
 */

@Repository
public interface ChildRepository extends JpaRepository<Child, Long> {

    Optional<Child> findByChildId(String childId);
    List<Child> findByActiveTrue();
    List<Child> findBySchoolAndActiveTrue(School school);
    List<Child> findBySchool(School school);

    // count children enrolled in a specific year (for generating Child IDs)
    @Query("SELECT COUNT(c) FROM Child c WHERE YEAR(c.enrollmentDate) = :year")
    long countByEnrollmentYear(@Param("year") int year);

    // search by name
    @Query("SELECT c FROM Child c WHERE " +
            "(LOWER(c.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(CONCAT(c.firstName, ' ', c.lastName)) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
            "c.active = true")
    List<Child> searchByName(@Param("query") String query);

    // search by name within a specific school
    @Query("SELECT c FROM Child c WHERE " +
            "(LOWER(c.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(CONCAT(c.firstName, ' ', c.lastName)) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
            "c.school = :school AND " +
            "c.active = true")
    List<Child> searchByNameAndSchool(@Param("query") String query, @Param("school") School school);

    // search by child ID
    @Query("SELECT c FROM Child c WHERE LOWER(c.childId) LIKE LOWER(CONCAT('%', :query, '%')) AND c.active = true")
    List<Child> searchByChildId(@Param("query") String query);

    // search by child ID within a specific school
    @Query("SELECT c FROM Child c WHERE " +
            "LOWER(c.childId) LIKE LOWER(CONCAT('%', :query, '%')) AND " +
            "c.school = :school AND " +
            "c.active = true")
    List<Child> searchByChildIdAndSchool(@Param("query") String query, @Param("school") School school);

    // general search
    @Query("SELECT c FROM Child c WHERE " +
            "(LOWER(c.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(CONCAT(c.firstName, ' ', c.lastName)) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(c.childId) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
            "c.active = true")
    List<Child> searchGeneral(@Param("query") String query);

    // general search within a specific school
    @Query("SELECT c FROM Child c WHERE " +
            "(LOWER(c.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(CONCAT(c.firstName, ' ', c.lastName)) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(c.childId) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
            "c.school = :school AND " +
            "c.active = true")
    List<Child> searchGeneralAndSchool(@Param("query") String query, @Param("school") School school);

    List<Child> findByCurrentGradeAndActiveTrue(String currentGrade);
    List<Child> findBySchoolYearAndActiveTrue(String schoolYear);
    List<Child> findBySchoolYearAndSchoolAndActiveTrue(String schoolYear, School school);
    boolean existsByChildId(String childId);
}