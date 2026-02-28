package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.Goal;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.exceptions.BusinessRuleException;
import org.evavdb1.includo.exceptions.ResourceNotFoundException;
import org.evavdb1.includo.exceptions.ValidationException;
import org.evavdb1.includo.repositories.GoalRepository;
import org.evavdb1.includo.util.DomainAbbreviationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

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

    public Optional<Goal> getGoalById(String doelId) {
        return goalRepository.findByDoelId(doelId);
    }

    public List<Goal> getAllActiveGoals() {
        return goalRepository.findByActiefTrue();
    }

    public void deactivateGoal(String doelId, User currentUser) {
        Goal goal = goalRepository.findByDoelId(doelId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found: " + doelId));

        goal.setActief(false);
        goalRepository.save(goal);

        auditService.logAction(currentUser, "DEACTIVATE_GOAL",
                "Deactivated goal: " + doelId, "Goal", goal.getDoelId());
    }

    public void reactivateGoal(String doelId, User currentUser) {
        Goal goal = goalRepository.findByDoelId(doelId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found: " + doelId));

        goal.setActief(true);
        goalRepository.save(goal);

        auditService.logAction(currentUser, "REACTIVATE_GOAL",
                "Reactivated goal: " + doelId, "Goal", goal.getDoelId());
    }

    /**
     * Advanced search with all filters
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

    public List<Goal> searchByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllActiveGoals();
        }
        return goalRepository.searchByKeyword(keyword);
    }

    public List<String> getAllDomains() {
        return goalRepository.findAllUniqueDomains();
    }

    public List<String> getSubdomainsForDomain(String domein) {
        if (domein == null || domein.trim().isEmpty()) {
            return List.of();
        }
        return goalRepository.findUniqueSubdomainsByDomain(domein);
    }

    public List<Goal> getGoalsByDomain(String domein) {
        return goalRepository.findByDomeinAndActiefTrue(domein);
    }

    public List<Goal> getGoalsByDomainAndSubdomain(String domein, String subdomein) {
        return goalRepository.findByDomeinAndSubdomeinAndActiefTrue(domein, subdomein);
    }

    public List<Goal> getGoalsByType(String typeDoel) {
        return goalRepository.findByTypeDoel(typeDoel);
    }

    public List<Goal> getGovernmentGoals() {
        return goalRepository.findByTypeDoel("Leerdoel");
    }

    public List<Goal> getCustomGoals() {
        return goalRepository.findByIsCustomTrueAndActiefTrue();
    }

    public Goal createCustomGoal(String doel, String domein, String subdomein, User currentUser) {
        if (!currentUser.canCreateCustomGoals()) {
            throw new BusinessRuleException("User does not have permission to create custom goals");
        }
        if (doel == null || doel.trim().isEmpty()) {
            throw new ValidationException("Goal", "Goal descriptions is required");
        }
        if (domein == null || domein.trim().isEmpty()) {
            throw new ValidationException("domein", "Domain is required");
        }

        long count = goalRepository.countByDomeinAndIsCustom(domein);
        int sequenceNumber = (int) (count + 1);

        String customId = DomainAbbreviationMapper.generateCustomGoalId(domein, sequenceNumber);

        while (goalRepository.existsByDoelIdAndActiefTrue(customId)) {
            sequenceNumber++;
            customId = DomainAbbreviationMapper.generateCustomGoalId(domein, sequenceNumber);
        }

        Goal goal = new Goal(customId, doel, domein, subdomein, currentUser);
        Goal savedGoal = goalRepository.save(goal);

        auditService.logAction(currentUser, "CREATE_CUSTOM_GOAL",
                "Created custom goal: " + customId + " in domain: " + domein,
                "Goal", customId);

        return savedGoal;
    }

    public Goal updateCustomGoal(String doelId, String doel, String domein,
                                 String subdomein, User currentUser) {
        Goal goal = goalRepository.findByDoelId(doelId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal", "doelId", doelId));

        if (!goal.getIsCustom()) {
            throw new BusinessRuleException("Cannot update government goals");
        }
        if (!currentUser.getRole().name().equals("ADMIN") &&
                !goal.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new BusinessRuleException("Only admin can update this goal");
        }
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


    public long countActiveGoals() {
        return goalRepository.findByActiefTrue().size();
    }

    public long countCustomGoals() {
        return goalRepository.findByIsCustomTrueAndActiefTrue().size();
    }

    public long countGovernmentGoals() {
        return goalRepository.findByTypeDoel("Leerdoel").size();
    }
}