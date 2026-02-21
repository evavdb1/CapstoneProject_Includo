package org.evavdb1.includo.controllers;

import jakarta.validation.Valid;
import org.evavdb1.includo.dto.request.AddEvaluationRequest;
import org.evavdb1.includo.dto.request.UpdateEvaluationRequest;
import org.evavdb1.includo.dto.response.EvaluationResponse;
import org.evavdb1.includo.entities.Evaluation;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.mappers.EvaluationMapper;
import org.evavdb1.includo.security.JwtAuthenticationFilter;
import org.evavdb1.includo.services.EvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Evaluation Controller
 * Handles adding and managing evaluations/assessments
 */

@RestController
@RequestMapping("/api")
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    /**
     * Add evaluation to child-goal
     * POST /api/child-goals/{childGoalId}/evaluations
     *
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @PostMapping("/child-goals/{childGoalId}/evaluations")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<EvaluationResponse> addEvaluation(
            @PathVariable Long childGoalId,
            @Valid @RequestBody AddEvaluationRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Evaluation evaluation = evaluationService.addEvaluation(
                childGoalId,
                request.getComment(),
                request.getEvaluationDate(),
                request.getProgressLevel(),
                request.getEvaluationType(),
                currentUser
        );

        EvaluationResponse response = EvaluationMapper.toResponse(evaluation);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all evaluations for a child-goal
     * GET /api/child-goals/{childGoalId}/evaluations
     */
    @GetMapping("/child-goals/{childGoalId}/evaluations")
    public ResponseEntity<List<EvaluationResponse>> getEvaluations(@PathVariable Long childGoalId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Evaluation> evaluations = evaluationService.getEvaluationsForChildGoal(childGoalId, currentUser);

        List<EvaluationResponse> responses = evaluations.stream()
                .map(EvaluationMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get recent evaluations for a child-goal (last 5)
     * GET /api/child-goals/{childGoalId}/evaluations/recent
     */
    @GetMapping("/child-goals/{childGoalId}/evaluations/recent")
    public ResponseEntity<List<EvaluationResponse>> getRecentEvaluations(@PathVariable Long childGoalId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Evaluation> evaluations = evaluationService.getRecentEvaluations(childGoalId, currentUser);

        List<EvaluationResponse> responses = evaluations.stream()
                .map(EvaluationMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get latest evaluation for a child-goal
     * GET /api/child-goals/{childGoalId}/evaluations/latest
     */
    @GetMapping("/child-goals/{childGoalId}/evaluations/latest")
    public ResponseEntity<EvaluationResponse> getLatestEvaluation(@PathVariable Long childGoalId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Evaluation evaluation = evaluationService.getLatestEvaluation(childGoalId, currentUser)
                .orElseThrow(() -> new RuntimeException("No evaluations found"));

        EvaluationResponse response = EvaluationMapper.toResponse(evaluation);
        return ResponseEntity.ok(response);
    }

    /**
     * Get evaluations by date range
     * GET /api/child-goals/{childGoalId}/evaluations/by-date?from={from}&to={to}
     */
    @GetMapping("/child-goals/{childGoalId}/evaluations/by-date")
    public ResponseEntity<List<EvaluationResponse>> getEvaluationsByDateRange(
            @PathVariable Long childGoalId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Evaluation> evaluations = evaluationService.getEvaluationsByDateRange(
                childGoalId, from, to, currentUser
        );

        List<EvaluationResponse> responses = evaluations.stream()
                .map(EvaluationMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get evaluations by progress level
     * GET /api/child-goals/{childGoalId}/evaluations/by-level/{level}
     */
    @GetMapping("/child-goals/{childGoalId}/evaluations/by-level/{level}")
    public ResponseEntity<List<EvaluationResponse>> getEvaluationsByProgressLevel(
            @PathVariable Long childGoalId,
            @PathVariable Integer level) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Evaluation> evaluations = evaluationService.getEvaluationsByProgressLevel(
                childGoalId, level, currentUser
        );

        List<EvaluationResponse> responses = evaluations.stream()
                .map(EvaluationMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get my evaluations (current user)
     * GET /api/evaluations/my-evaluations
     */
    @GetMapping("/evaluations/my-evaluations")
    public ResponseEntity<List<EvaluationResponse>> getMyEvaluations() {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Evaluation> evaluations = evaluationService.getEvaluationsByUser(currentUser);

        List<EvaluationResponse> responses = evaluations.stream()
                .map(EvaluationMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get my evaluations in date range
     * GET /api/evaluations/my-evaluations/by-date?from={from}&to={to}
     */
    @GetMapping("/evaluations/my-evaluations/by-date")
    public ResponseEntity<List<EvaluationResponse>> getMyEvaluationsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Evaluation> evaluations = evaluationService.getEvaluationsByUserAndDateRange(
                currentUser, from, to
        );

        List<EvaluationResponse> responses = evaluations.stream()
                .map(EvaluationMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get evaluations by type
     * GET /api/evaluations/by-type?type={type}
     */
    @GetMapping("/evaluations/by-type")
    public ResponseEntity<List<EvaluationResponse>> getEvaluationsByType(@RequestParam String type) {
        List<Evaluation> evaluations = evaluationService.getEvaluationsByType(type);

        List<EvaluationResponse> responses = evaluations.stream()
                .map(EvaluationMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get evaluation by ID
     * GET /api/evaluations/{id}
     */
    @GetMapping("/evaluations/{id}")
    public ResponseEntity<EvaluationResponse> getEvaluation(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Evaluation evaluation = evaluationService.getEvaluationById(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Evaluation not found"));

        EvaluationResponse response = EvaluationMapper.toResponse(evaluation);
        return ResponseEntity.ok(response);
    }

    /**
     * Update evaluation
     * PUT /api/evaluations/{id}
     *
     * Only creator or ADMIN can update
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @PutMapping("/evaluations/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<EvaluationResponse> updateEvaluation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEvaluationRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Evaluation evaluation = evaluationService.updateEvaluation(
                id,
                request.getComment(),
                request.getEvaluationDate(),
                request.getProgressLevel(),
                request.getEvaluationType(),
                currentUser
        );

        EvaluationResponse response = EvaluationMapper.toResponse(evaluation);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete evaluation
     * DELETE /api/evaluations/{id}
     *
     * Only creator or ADMIN can delete
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @DeleteMapping("/evaluations/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<Void> deleteEvaluation(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        evaluationService.deleteEvaluation(id, currentUser);

        return ResponseEntity.noContent().build();
    }

    /**
     * Count evaluations for a child-goal
     * GET /api/child-goals/{childGoalId}/evaluations/count
     */
    @GetMapping("/child-goals/{childGoalId}/evaluations/count")
    public ResponseEntity<Long> countEvaluations(@PathVariable Long childGoalId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        long count = evaluationService.countEvaluations(childGoalId, currentUser);

        return ResponseEntity.ok(count);
    }
}