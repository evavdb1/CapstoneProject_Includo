package org.evavdb1.includo.controllers;

import jakarta.validation.Valid;
import org.evavdb1.includo.dto.request.CreateCustomGoalRequest;
import org.evavdb1.includo.dto.request.UpdateCustomGoalRequest;
import org.evavdb1.includo.dto.response.GoalResponse;
import org.evavdb1.includo.dto.response.GoalsImportStatusResponse;
import org.evavdb1.includo.dto.response.ImportResultResponse;
import org.evavdb1.includo.entities.AuditLog;
import org.evavdb1.includo.entities.Goal;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.exceptions.ResourceNotFoundException;
import org.evavdb1.includo.mappers.GoalMapper;
import org.evavdb1.includo.security.JwtAuthenticationFilter;
import org.evavdb1.includo.services.AuditService;
import org.evavdb1.includo.services.GoalService;
import org.evavdb1.includo.services.OdsImportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Optional;

/**
 * Goal Controller
 * Handles goal search, custom goal creation, and goal management
 */

@RestController
@RequestMapping("/api/goals")
public class GoalController {

    private static final Logger logger = LoggerFactory.getLogger(GoalController.class);

    @Autowired
    private GoalService goalService;

    @Autowired
    private OdsImportService odsImportService;

    @Autowired
    private AuditService auditService;

    /**
     * Get all active goals
     * GET /api/goals
     */
    @GetMapping
    public ResponseEntity<List<GoalResponse>> getAllGoals() {
        List<Goal> goals = goalService.getAllActiveGoals();

        List<GoalResponse> responses = goals.stream()
                .map(GoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get goal by ID
     * GET /api/goals/{doelId}
     */
    @GetMapping("/{doelId}")
    public ResponseEntity<GoalResponse> getGoal(@PathVariable String doelId) {
        Goal goal = goalService.getGoalById(doelId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal", "doelId", doelId));

        GoalResponse response = GoalMapper.toResponse(goal);
        return ResponseEntity.ok(response);
    }

    /**
     * Advanced search with all filters (Option 3)
     * GET /api/goals/search?domein=...&subdomein=...&keyword=...&typeDoel=...&isCustom=...
     */
    @GetMapping("/search")
    public ResponseEntity<List<GoalResponse>> advancedSearch(
            @RequestParam(required = false) String domein,
            @RequestParam(required = false) String subdomein,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String typeDoel,
            @RequestParam(required = false) Boolean isCustom) {

        List<Goal> goals = goalService.advancedSearch(domein, subdomein, keyword, typeDoel, isCustom);

        List<GoalResponse> responses = goals.stream()
                .map(GoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Simple keyword search
     * GET /api/goals/search/keyword?q={keyword}
     */
    @GetMapping("/search/keyword")
    public ResponseEntity<List<GoalResponse>> searchByKeyword(@RequestParam String q) {
        List<Goal> goals = goalService.searchByKeyword(q);

        List<GoalResponse> responses = goals.stream()
                .map(GoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get all unique domains (for dropdown)
     * GET /api/goals/domains
     */
    @GetMapping("/domains")
    public ResponseEntity<List<String>> getAllDomains() {
        List<String> domains = goalService.getAllDomains();
        return ResponseEntity.ok(domains);
    }

    /**
     * Get subdomains for a domain (cascading dropdown)
     * GET /api/goals/domains/{domein}/subdomains
     */
    @GetMapping("/domains/{domein}/subdomains")
    public ResponseEntity<List<String>> getSubdomains(@PathVariable String domein) {
        List<String> subdomains = goalService.getSubdomainsForDomain(domein);
        return ResponseEntity.ok(subdomains);
    }

    /**
     * Get goals by domain
     * GET /api/goals/by-domain/{domein}
     */
    @GetMapping("/by-domain/{domein}")
    public ResponseEntity<List<GoalResponse>> getGoalsByDomain(@PathVariable String domein) {
        List<Goal> goals = goalService.getGoalsByDomain(domein);

        List<GoalResponse> responses = goals.stream()
                .map(GoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get goals by domain and subdomain
     * GET /api/goals/by-domain/{domein}/subdomains/{subdomein}
     */
    @GetMapping("/by-domain/{domein}/subdomains/{subdomein}")
    public ResponseEntity<List<GoalResponse>> getGoalsByDomainAndSubdomain(
            @PathVariable String domein,
            @PathVariable String subdomein) {

        List<Goal> goals = goalService.getGoalsByDomainAndSubdomain(domein, subdomein);

        List<GoalResponse> responses = goals.stream()
                .map(GoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get goals by type
     * GET /api/goals/by-type/{typeDoel}
     */
    @GetMapping("/by-type/{typeDoel}")
    public ResponseEntity<List<GoalResponse>> getGoalsByType(@PathVariable String typeDoel) {
        List<Goal> goals = goalService.getGoalsByType(typeDoel);

        List<GoalResponse> responses = goals.stream()
                .map(GoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get government goals only
     * GET /api/goals/government
     */
    @GetMapping("/government")
    public ResponseEntity<List<GoalResponse>> getGovernmentGoals() {
        List<Goal> goals = goalService.getGovernmentGoals();

        List<GoalResponse> responses = goals.stream()
                .map(GoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get custom goals only
     * GET /api/goals/custom
     */
    @GetMapping("/custom")
    public ResponseEntity<List<GoalResponse>> getCustomGoals() {
        List<Goal> goals = goalService.getCustomGoals();

        List<GoalResponse> responses = goals.stream()
                .map(GoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get custom goals created by current user
     * GET /api/goals/custom/my-goals
     */
    @GetMapping("/custom/my-goals")
    public ResponseEntity<List<GoalResponse>> getMyCustomGoals() {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Goal> goals = goalService.getCustomGoalsByCreator(currentUser);

        List<GoalResponse> responses = goals.stream()
                .map(GoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Create custom goal (BD_XX_001)
     * POST /api/goals/custom
     *
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @PostMapping("/custom")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<GoalResponse> createCustomGoal(
            @Valid @RequestBody CreateCustomGoalRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Goal goal = goalService.createCustomGoal(
                request.getDoel(),
                request.getDomein(),
                request.getSubdomein(),
                currentUser
        );

        GoalResponse response = GoalMapper.toResponse(goal);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Import goals from ODS file
     * POST /api/goals/import
     *
     * Permissions: ADMIN only
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ImportResultResponse> importGoals(@RequestParam("file") MultipartFile file) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        logger.info("ADMIN {} importing goals from ODS", currentUser.getUsername());

        ImportResultResponse result = odsImportService.importGoalsFromOds(file);

        auditService.logAction(
                currentUser,
                "IMPORT_GOALS",
                "Imported " + result.getTotalImported() + " goals from ODS",
                "Goal",
                null
        );

        return ResponseEntity.ok(result);
    }

    /**
     * Get goals import status
     * GET /api/goals/import-status
     */
    @GetMapping("/import-status")
    public ResponseEntity<GoalsImportStatusResponse> getImportStatus() {
        Optional<AuditLog> lastImport = auditService.getLastGoalsImport();

        if (lastImport.isEmpty()) {
            return ResponseEntity.ok(new GoalsImportStatusResponse(false, null, null));
        }

        AuditLog audit = lastImport.get();
        GoalsImportStatusResponse response = new GoalsImportStatusResponse(
                true,
                audit.getActionDate().toString(),
                audit.getUsername()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Delete all government goals (prepare for re-import)
     * DELETE /api/goals/import
     *
     * Permissions: ADMIN only
     */
    @DeleteMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteGovernmentGoals() {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        logger.info("ADMIN {} deleting government goals for re-import", currentUser.getUsername());

        odsImportService.deleteGovernmentGoals();

        return ResponseEntity.ok("Government goals deleted. Ready for re-import.");
    }

    /**
     * Update custom goal
     * PUT /api/goals/{doelId}
     *
     * Can only update custom goals, not government goals
     * Permissions: Creator or ADMIN
     */
    @PutMapping("/{doelId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<GoalResponse> updateCustomGoal(
            @PathVariable String doelId,
            @Valid @RequestBody UpdateCustomGoalRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Goal goal = goalService.updateCustomGoal(
                doelId,
                request.getDoel(),
                request.getDomein(),
                request.getSubdomein(),
                currentUser
        );

        GoalResponse response = GoalMapper.toResponse(goal);
        return ResponseEntity.ok(response);
    }

    /**
     * Deactivate goal
     * DELETE /api/goals/{doelId}
     *
     * Permissions: ADMIN only
     */
    @DeleteMapping("/{doelId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateGoal(@PathVariable String doelId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        goalService.deactivateGoal(doelId, currentUser);

        return ResponseEntity.noContent().build();
    }

    /**
     * Reactivate goal
     * PATCH /api/goals/{doelId}/reactivate
     *
     * Permissions: ADMIN only
     */
    @PatchMapping("/{doelId}/reactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GoalResponse> reactivateGoal(@PathVariable String doelId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        goalService.reactivateGoal(doelId, currentUser);

        Goal goal = goalService.getGoalById(doelId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal", "doelId", doelId));

        GoalResponse response = GoalMapper.toResponse(goal);
        return ResponseEntity.ok(response);
    }

    /**
     * Count total active goals
     * GET /api/goals/count
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countGoals() {
        long count = goalService.countActiveGoals();
        return ResponseEntity.ok(count);
    }

    /**
     * Count custom goals
     * GET /api/goals/custom/count
     */
    @GetMapping("/custom/count")
    public ResponseEntity<Long> countCustomGoals() {
        long count = goalService.countCustomGoals();
        return ResponseEntity.ok(count);
    }

    /**
     * Count government goals
     * GET /api/goals/government/count
     */
    @GetMapping("/government/count")
    public ResponseEntity<Long> countGovernmentGoals() {
        long count = goalService.countGovernmentGoals();
        return ResponseEntity.ok(count);
    }
}