package org.evavdb1.includo.controllers;

import jakarta.validation.Valid;
import org.evavdb1.includo.dto.request.CreateSchoolRequest;
import org.evavdb1.includo.dto.request.UpdateSchoolRequest;
import org.evavdb1.includo.dto.response.SchoolResponse;
import org.evavdb1.includo.dto.response.SchoolSummaryDTO;
import org.evavdb1.includo.entities.School;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.exceptions.ResourceNotFoundException;
import org.evavdb1.includo.mappers.SchoolMapper;
import org.evavdb1.includo.security.JwtAuthenticationFilter;
import org.evavdb1.includo.services.SchoolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * School Controller
 * Handles school management (ADMIN only for mutations)
 */

@RestController
@RequestMapping("/api/schools")
public class SchoolController {

    @Autowired
    private SchoolService schoolService;

    /**
     * Get all active schools
     * GET /api/schools
     */
    @GetMapping
    public ResponseEntity<List<SchoolResponse>> getAllSchools() {
        List<School> schools = schoolService.getAllActiveSchools();

        List<SchoolResponse> responses = schools.stream()
                .map(SchoolMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Get all schools as summary (for dropdowns)
     * GET /api/schools/summary
     */
    @GetMapping("/summary")
    public ResponseEntity<List<SchoolSummaryDTO>> getAllSchoolsSummary() {
        List<School> schools = schoolService.getAllActiveSchools();

        List<SchoolSummaryDTO> summaries = schools.stream()
                .map(SchoolMapper::toSummary)
                .toList();

        return ResponseEntity.ok(summaries);
    }

    /**
     * Get school by ID
     * GET /api/schools/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<SchoolResponse> getSchool(@PathVariable Long id) {
        School school = schoolService.getSchoolById(id)
                .orElseThrow(() -> new ResourceNotFoundException("School", "schoolId", id));
        ;

        SchoolResponse response = SchoolMapper.toResponse(school);
        return ResponseEntity.ok(response);
    }

    /**
     * Get school by name
     * GET /api/schools/by-name/{name}
     */
    @GetMapping("/by-name/{name}")
    public ResponseEntity<SchoolResponse> getSchoolByName(@PathVariable String name) {
        School school = schoolService.getSchoolByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("School not found"));

        SchoolResponse response = SchoolMapper.toResponse(school);
        return ResponseEntity.ok(response);
    }

    /**
     * Search schools
     * GET /api/schools/search?q={query}
     */
    @GetMapping("/search")
    public ResponseEntity<List<SchoolResponse>> searchSchools(@RequestParam String q) {
        List<School> schools = schoolService.searchSchools(q);

        List<SchoolResponse> responses = schools.stream()
                .map(SchoolMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    /**
     * Create school
     * POST /api/schools
     *
     * Permissions: ADMIN only
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SchoolResponse> createSchool(@Valid @RequestBody CreateSchoolRequest request) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        School school = schoolService.createSchool(
                request.getName(),
                request.getAddress(),
                request.getPhone(),
                request.getEmail(),
                currentUser
        );

        SchoolResponse response = SchoolMapper.toResponse(school);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Update school
     * PUT /api/schools/{id}
     *
     * Permissions: ADMIN only
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SchoolResponse> updateSchool(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSchoolRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        School school = schoolService.updateSchool(
                id,
                request.getName(),
                request.getAddress(),
                request.getPhone(),
                request.getEmail(),
                currentUser
        );

        SchoolResponse response = SchoolMapper.toResponse(school);
        return ResponseEntity.ok(response);
    }

    /**
     * Deactivate school
     * DELETE /api/schools/{id}
     *
     * Permissions: ADMIN only
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateSchool(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        schoolService.deactivateSchool(id, currentUser);

        return ResponseEntity.noContent().build();
    }

    /**
     * Reactivate school
     * PATCH /api/schools/{id}/reactivate
     *
     * Permissions: ADMIN only
     */
    @PatchMapping("/{id}/reactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SchoolResponse> reactivateSchool(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        schoolService.reactivateSchool(id, currentUser);

        School school = schoolService.getSchoolById(id)
                .orElseThrow(() -> new ResourceNotFoundException("School not found"));

        SchoolResponse response = SchoolMapper.toResponse(school);
        return ResponseEntity.ok(response);
    }

    /**
     * Check if school exists by name
     * GET /api/schools/check-name?name={name}
     */
    @GetMapping("/check-name")
    public ResponseEntity<Boolean> checkSchoolName(@RequestParam String name) {
        boolean exists = schoolService.schoolExists(name);
        return ResponseEntity.ok(exists);
    }
}