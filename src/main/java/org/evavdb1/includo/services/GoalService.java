package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.Goal;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.repositories.GoalRepository;
import org.evavdb1.includo.util.DomainAbbreviationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * Service for Goal management
 * Handles government goals and custom goal creation
 */
@Service
@Transactional
public class GoalService {

    private final GoalRepository goalRepository;
    private final AuditService auditService;

    @Autowired
    public GoalService(GoalRepository goalRepository, AuditService auditService) {
        this.goalRepository = goalRepository;
        this.auditService = auditService;
    }

    // ========== BASIC CRUD ==========

    /**
     * Get goal by ID
     */
    public Optional<Goal> getGoalById(String doelId) {
        return goalRepository.findByDoelId(doelId);
    }

    /**
     * Get all active goals
     */
    public List<Goal> getAllActiveGoals() {
        return goalRepository.findByActiefTrue();
    }

    /**
     * Save or update goal (used for import)
     */
    public Goal saveGoal(Goal goal) {
        return goalRepository.save(goal);
    }

    /**
     * Deactivate goal (soft delete)
     */
    public void deactivateGoal(String doelId, User currentUser) {
        Goal goal = goalRepository.findByDoelId(doelId)
                .orElseThrow(() -> new RuntimeException("Goal not found: " + doelId));

        goal.setActief(false);
        goalRepository.save(goal);

        auditService.logAction(currentUser, "DEACTIVATE_GOAL",
                "Deactivated goal: " + doelId, "Goal", goal.getDoelId());
    }

    /**
     * Reactivate goal
     */
    public void reactivateGoal(String doelId, User currentUser) {
        Goal goal = goalRepository.findByDoelId(doelId)
                .orElseThrow(() -> new RuntimeException("Goal not found: " + doelId));

        goal.setActief(true);
        goalRepository.save(goal);

        auditService.logAction(currentUser, "REACTIVATE_GOAL",
                "Reactivated goal: " + doelId, "Goal", goal.getDoelId());
    }

    // ========== ADVANCED SEARCH (OPTION 3) ==========

    /**
     * Advanced search with all filters (Option 3)
     * Frontend: dropdowns + keyword input + checkboxes
     *
     * @param domein - Selected domain (can be null)
     * @param subdomein - Selected subdomain (can be null)
     * @param keyword - Search keyword in goal description (can be null)
     * @param typeDoel - "Leerdoel" or "Ontwikkelingsdoel" (can be null)
     * @param isCustom - true for custom, false for government, null for all
     * @return List of matching goals
     */
    public List<Goal> advancedSearch(String domein, String subdomein, String keyword,
                                     String typeDoel, Boolean isCustom) {
        return goalRepository.findByAdvancedSearch(domein, subdomein, keyword, typeDoel, isCustom);
    }

    /**
     * Simple keyword search (search box)
     */
    public List<Goal> searchByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllActiveGoals();
        }
        return goalRepository.searchByKeyword(keyword);
    }

    // ========== DOMAIN/SUBDOMAIN DROPDOWNS ==========

    /**
     * Get all unique domains for dropdown
     * Frontend: populate domain dropdown
     */
    public List<String> getAllDomains() {
        return goalRepository.findAllUniqueDomains();
    }

    /**
     * Get subdomains for a domain (cascading dropdown)
     * Frontend: when domain selected, populate subdomain dropdown
     */
    public List<String> getSubdomainsForDomain(String domein) {
        if (domein == null || domein.trim().isEmpty()) {
            return List.of();
        }
        return goalRepository.findUniqueSubdomainsByDomain(domein);
    }

    // ========== FILTERING ==========

    /**
     * Get goals by domain
     */
    public List<Goal> getGoalsByDomain(String domein) {
        return goalRepository.findByDomeinAndActiefTrue(domein);
    }

    /**
     * Get goals by domain and subdomain
     */
    public List<Goal> getGoalsByDomainAndSubdomain(String domein, String subdomein) {
        return goalRepository.findByDomeinAndSubdomeinAndActiefTrue(domein, subdomein);
    }

    /**
     * Get goals by type (Leerdoel vs Ontwikkelingsdoel)
     */
    public List<Goal> getGoalsByType(String typeDoel) {
        return goalRepository.findByTypeDoel(typeDoel);
    }

    /**
     * Get government goals only
     */
    public List<Goal> getGovernmentGoals() {
        return goalRepository.findByIsCustomFalseAndActiefTrue();
    }

    /**
     * Get custom goals only
     */
    public List<Goal> getCustomGoals() {
        return goalRepository.findByIsCustomTrueAndActiefTrue();
    }

    /**
     * Get custom goals created by a user
     */
    public List<Goal> getCustomGoalsByCreator(User creator) {
        return goalRepository.findByCreatedByAndIsCustomTrue(creator);
    }

    // ========== CREATE CUSTOM GOAL ==========

    /**
     * Create a custom ontwikkelingsdoel (BD_XX_001 format)
     * Frontend: form with domain, subdomain, goal description
     *
     * @param doel - Goal description (required)
     * @param domein - Domain (required)
     * @param subdomein - Subdomain (optional)
     * @param currentUser - Who is creating (must be LEERKRACHT/ZORGLEERKRACHT/LEERONDERSTEUNER/ADMIN)
     * @return Created goal
     */
    public Goal createCustomGoal(String doel, String domein, String subdomein, User currentUser) {
        // Validate permissions
        if (!currentUser.canCreateCustomGoals()) {
            throw new RuntimeException("User does not have permission to create custom goals");
        }

        // Validate required fields
        if (doel == null || doel.trim().isEmpty()) {
            throw new RuntimeException("Goal description is required");
        }
        if (domein == null || domein.trim().isEmpty()) {
            throw new RuntimeException("Domain is required");
        }

        // Get next sequence number for this domain
        long count = goalRepository.countByDomeinAndIsCustom(domein);
        int sequenceNumber = (int) (count + 1);

        // Generate custom goal ID: BD_XX_001
        String customId = DomainAbbreviationMapper.generateCustomGoalId(domein, sequenceNumber);

        // Check if ID already exists (shouldn't happen, but safety check)
        while (goalRepository.existsByDoelIdAndActiefTrue(customId)) {
            sequenceNumber++;
            customId = DomainAbbreviationMapper.generateCustomGoalId(domein, sequenceNumber);
        }

        // Create goal
        Goal goal = new Goal(customId, doel, domein, subdomein, currentUser);
        Goal savedGoal = goalRepository.save(goal);

        // Audit log
        auditService.logAction(currentUser, "CREATE_CUSTOM_GOAL",
                "Created custom goal: " + customId + " in domain: " + domein,
                "Goal", customId);

        return savedGoal;
    }

    /**
     * Update custom goal
     * Only creator or ADMIN can update
     */
    public Goal updateCustomGoal(String doelId, String doel, String domein,
                                 String subdomein, User currentUser) {
        Goal goal = goalRepository.findByDoelId(doelId)
                .orElseThrow(() -> new RuntimeException("Goal not found: " + doelId));

        // Check if it's a custom goal
        if (!goal.getIsCustom()) {
            throw new RuntimeException("Cannot update government goals");
        }

        // Check permissions (creator or admin)
        if (!currentUser.getRole().name().equals("ADMIN") &&
                !goal.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only the creator or admin can update this goal");
        }

        // Update fields
        if (doel != null && !doel.trim().isEmpty()) {
            goal.setDoel(doel);
        }
        if (domein != null && !domein.trim().isEmpty()) {
            goal.setDomein(domein);
        }
        if (subdomein != null) {
            goal.setSubdomein(subdomein);
        }

        Goal updatedGoal = goalRepository.save(goal);

        auditService.logAction(currentUser, "UPDATE_CUSTOM_GOAL",
                "Updated custom goal: " + doelId, "Goal", doelId);

        return updatedGoal;
    }

    // ========== BULK IMPORT (FOR ADMIN) ==========

    /**
     * Import goals from Excel (ADMIN only)
     * This will be used by the import utility
     */
    public void importGoals(List<Goal> goals, User currentUser) {
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Only ADMIN can import goals");
        }

        for (Goal goal : goals) {
            goalRepository.save(goal);
        }

        auditService.logAction(currentUser, "IMPORT_GOALS",
                "Imported " + goals.size() + " goals from Excel", "Goal", null);
    }

    /**
     * Check if goal exists
     */
    public boolean goalExists(String doelId) {
        return goalRepository.existsByDoelIdAndActiefTrue(doelId);
    }

    /**
     * Count total active goals
     */
    public long countActiveGoals() {
        return goalRepository.findByActiefTrue().size();
    }

    /**
     * Count custom goals
     */
    public long countCustomGoals() {
        return goalRepository.findByIsCustomTrueAndActiefTrue().size();
    }

    /**
     * Count government goals
     */
    public long countGovernmentGoals() {
        return goalRepository.findByIsCustomFalseAndActiefTrue().size();
    }
}