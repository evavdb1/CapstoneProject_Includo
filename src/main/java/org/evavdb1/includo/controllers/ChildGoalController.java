package org.evavdb1.includo.controllers;

import jakarta.validation.Valid;
import org.evavdb1.includo.dto.request.AssignGoalRequest;
import org.evavdb1.includo.dto.request.UpdateChildGoalRequest;
import org.evavdb1.includo.dto.response.ChildGoalResponse;
import org.evavdb1.includo.entities.ChildGoal;
import org.evavdb1.includo.entities.GoalStatus;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.exceptions.ResourceNotFoundException;
import org.evavdb1.includo.mappers.ChildGoalMapper;
import org.evavdb1.includo.security.JwtAuthenticationFilter;
import org.evavdb1.includo.services.ChildGoalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * ChildGoal Controller
 * Handles goal assignment to children and progress tracking
 */
@RestController
@RequestMapping("/api")
public class ChildGoalController {

    @Autowired
    private ChildGoalService childGoalService;

    @Autowired
    private ChildGoalMapper childGoalMapper;

    /**
     * Assign goal to child
     * POST /api/children/{childId}/goals
     *
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @PostMapping("/children/{childId}/goals")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<ChildGoalResponse> assignGoal(
            @PathVariable Long childId,
            @Valid @RequestBody AssignGoalRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        ChildGoal childGoal = childGoalService.assignGoal(
                childId,
                request.getGoalId(),
                request.getTargetDate(),
                request.getPriority(),
                request.getNotes(),
                currentUser
        );

        ChildGoalResponse response = childGoalMapper.toResponse(childGoal);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Assign multiple goals to child
     * POST /api/children/{childId}/goals/batch
     *
     * Request body: {"goalIds": ["T2_NL_001", "T2_NL_002"]}
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @PostMapping("/children/{childId}/goals/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<List<ChildGoalResponse>> assignMultipleGoals(
            @PathVariable Long childId,
            @RequestBody BatchAssignGoalsRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<ChildGoal> childGoals = childGoalService.assignMultipleGoals(
                childId,
                request.getGoalIds(),
                currentUser
        );

        List<ChildGoalResponse> responses = childGoals.stream()
                .map(childGoalMapper::toResponse)
                .toList();

        return ResponseEntity.status(HttpStatus.CREATED).body(responses);
    }

    /**
     * Get all goals for a child
     * GET /api/children/{childId}/goals
     */
    @GetMapping("/children/{childId}/goals")
    public ResponseEntity<List<ChildGoalResponse>> getChildGoals(@PathVariable Long childId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<ChildGoal> childGoals = childGoalService.getGoalsForChild(childId, currentUser);

        List<ChildGoalResponse> responses = childGoals.stream()
                .map(childGoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get child's goals with evaluations (for reports)
     * GET /api/children/{childId}/goals/with-evaluations
     */
    @GetMapping("/children/{childId}/goals/with-evaluations")
    public ResponseEntity<List<ChildGoalResponse>> getChildGoalsWithEvaluations(@PathVariable Long childId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<ChildGoal> childGoals = childGoalService.getGoalsWithEvaluations(childId, currentUser);

        List<ChildGoalResponse> responses = childGoals.stream()
                .map(childGoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get child's goals by status
     * GET /api/children/{childId}/goals/by-status/{status}
     */
    @GetMapping("/children/{childId}/goals/by-status/{status}")
    public ResponseEntity<List<ChildGoalResponse>> getChildGoalsByStatus(
            @PathVariable Long childId,
            @PathVariable GoalStatus status) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<ChildGoal> childGoals = childGoalService.getGoalsByStatus(childId, status, currentUser);

        List<ChildGoalResponse> responses = childGoals.stream()
                .map(childGoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get upcoming goals for a child
     * GET /api/children/{childId}/goals/upcoming
     */
    @GetMapping("/children/{childId}/goals/upcoming")
    public ResponseEntity<List<ChildGoalResponse>> getUpcomingGoals(@PathVariable Long childId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<ChildGoal> childGoals = childGoalService.getUpcomingGoals(childId, currentUser);

        List<ChildGoalResponse> responses = childGoals.stream()
                .map(childGoalMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get child-goal by ID
     * GET /api/child-goals/{id}
     */
    @GetMapping("/child-goals/{id}")
    public ResponseEntity<ChildGoalResponse> getChildGoal(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        ChildGoal childGoal = childGoalService.getChildGoalById(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("ChildGoal not found"));

        ChildGoalResponse response = childGoalMapper.toResponse(childGoal);
        return ResponseEntity.ok(response);
    }

    /**
     * Update child-goal details
     * PUT /api/child-goals/{id}
     *
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @PutMapping("/child-goals/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<ChildGoalResponse> updateChildGoal(
            @PathVariable Long id,
            @Valid @RequestBody UpdateChildGoalRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        ChildGoal childGoal = childGoalService.updateChildGoal(
                id,
                request.getStatus(),
                request.getTargetDate(),
                request.getPriority(),
                request.getNotes(),
                currentUser
        );

        ChildGoalResponse response = childGoalMapper.toResponse(childGoal);
        return ResponseEntity.ok(response);
    }

    /**
     * Update child-goal status
     * PATCH /api/child-goals/{id}/status
     *
     * Request body: {"status": "IN_PROGRESS"}
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @PatchMapping("/child-goals/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<ChildGoalResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody UpdateStatusRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        ChildGoal childGoal = childGoalService.updateStatus(id, request.getStatus(), currentUser);

        ChildGoalResponse response = childGoalMapper.toResponse(childGoal);
        return ResponseEntity.ok(response);
    }

    /**
     * Remove goal from child (discontinue)
     * DELETE /api/child-goals/{id}
     *
     * Sets status to DISCONTINUED
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @DeleteMapping("/child-goals/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<Void> removeGoal(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        childGoalService.removeGoal(id, currentUser);

        return ResponseEntity.noContent().build();
    }

    /**
     * Permanently delete child-goal
     * DELETE /api/child-goals/{id}/permanent
     *
     * Permissions: ADMIN only
     */
    @DeleteMapping("/child-goals/{id}/permanent")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteChildGoal(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        childGoalService.deleteChildGoal(id, currentUser);

        return ResponseEntity.noContent().build();
    }

    /**
     * Count goals by status for a child
     * GET /api/children/{childId}/goals/count-by-status/{status}
     */
    @GetMapping("/children/{childId}/goals/count-by-status/{status}")
    public ResponseEntity<Long> countGoalsByStatus(
            @PathVariable Long childId,
            @PathVariable GoalStatus status) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        long count = childGoalService.countGoalsByStatus(childId, status, currentUser);

        return ResponseEntity.ok(count);
    }


    /**
     * Request DTO for batch goal assignment
     */
    public static class BatchAssignGoalsRequest {
        private List<String> goalIds;

        public List<String> getGoalIds() {            return goalIds;        }
        public void setGoalIds(List<String> goalIds) {            this.goalIds = goalIds;        }
    }

    /**
     * Request DTO for status update
     */
    public static class UpdateStatusRequest {
        private GoalStatus status;

        public GoalStatus getStatus() {            return status;        }
        public void setStatus(GoalStatus status) {            this.status = status;        }
    }

}