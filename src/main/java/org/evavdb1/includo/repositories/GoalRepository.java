package org.evavdb1.includo.repositories;

import org.evavdb1.includo.entities.Goal;
import org.evavdb1.includo.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Goal entity
 * Handles government goals (leerdoelen, ontwikkelingsdoelen) and custom goals (BD_XX_001)
 */

@Repository
public interface GoalRepository extends JpaRepository<Goal, String> {

    Optional<Goal> findByDoelId(String doelId);
    List<Goal> findByActiefTrue();
    List<Goal> findByDomeinAndActiefTrue(String domein);
    List<Goal> findByDomeinAndSubdomeinAndActiefTrue(String domein, String subdomein);
    List<Goal> findByTypeDoel(String typeDoel);
    List<Goal> findByIsCustomTrueAndActiefTrue();
    List<Goal> findByIsCustomFalseAndActiefTrue();
    List<Goal> findByCreatedByAndIsCustomTrue(User createdBy);


    @Query("SELECT COUNT(g) FROM Goal g WHERE g.domein = :domein AND g.isCustom = true")
    long countByDomeinAndIsCustom(@Param("domein") String domein);


    @Query("SELECT g FROM Goal g WHERE LOWER(g.doel) LIKE LOWER(CONCAT('%', :keyword, '%')) AND g.actief = true")
    List<Goal> searchByKeyword(@Param("keyword") String keyword);


    @Query("SELECT g FROM Goal g WHERE " +
            "(:domein IS NULL OR g.domein = :domein) AND " +
            "(:subdomein IS NULL OR g.subdomein = :subdomein) AND " +
            "(:keyword IS NULL OR LOWER(g.doel) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
            "(:typeDoel IS NULL OR g.typeDoel = :typeDoel) AND " +
            "(:isCustom IS NULL OR g.isCustom = :isCustom) AND " +
            "g.actief = true")
    List<Goal> findByAdvancedSearch(
            @Param("domein") String domein,
            @Param("subdomein") String subdomein,
            @Param("keyword") String keyword,
            @Param("typeDoel") String typeDoel,
            @Param("isCustom") Boolean isCustom
    );

    // get all unique domains (for dropdown)
    @Query("SELECT DISTINCT g.domein FROM Goal g WHERE g.actief = true ORDER BY g.domein")
    List<String> findAllUniqueDomains();

    // get all unique subdomains for a domain (for cascading dropdown)
    @Query("SELECT DISTINCT g.subdomein FROM Goal g WHERE g.domein = :domein AND g.actief = true ORDER BY g.subdomein")
    List<String> findUniqueSubdomainsByDomain(@Param("domein") String domein);


    boolean existsByDoelIdAndActiefTrue(String doelId);
    long countByActiefTrue();
    long countByIsCustomTrue();
    long countByIsCustomFalse();

    @Modifying
    @Query("DELETE FROM Goal g WHERE g.isCustom = false")
    int deleteByIsCustomFalse();

}