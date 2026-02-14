package org.evavdb1.includo.controllers;

import jakarta.validation.Valid;
import org.evavdb1.includo.dto.request.CreateChildRequest;
import org.evavdb1.includo.dto.request.UpdateChildRequest;
import org.evavdb1.includo.dto.response.ChildResponse;
import org.evavdb1.includo.dto.response.ChildSummaryDTO;
import org.evavdb1.includo.entities.Child;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.mappers.ChildMapper;
import org.evavdb1.includo.security.JwtAuthenticationFilter;
import org.evavdb1.includo.services.ChildService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Child Controller
 * Handles child enrollment, search, and management
 */

@RestController
@RequestMapping("/api/children")
public class ChildController {

    @Autowired
    private ChildService childService;

    /**
     * Enroll a new child
     * POST /api/children
     *
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<ChildResponse> enrollChild(@Valid @RequestBody CreateChildRequest request) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.enrollChild(
                request.getFirstName(),
                request.getLastName(),
                request.getDateOfBirth(),
                request.getSchoolId(),
                request.getCurrentGrade(),
                request.getSchoolYear(),
                request.getIacReceivedDate(),
                request.getParentGuardianName(),
                request.getParentGuardianEmail(),
                request.getNotes(),
                currentUser
        );

        ChildResponse response = ChildMapper.toResponse(child);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get child by ID
     * GET /api/children/{id}
     *
     * Permissions: All authenticated users (school access control in service)
     */
    @GetMapping("/{id}")
    public ResponseEntity<ChildResponse> getChild(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.getChildById(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Child not found"));

        ChildResponse response = ChildMapper.toResponse(child);
        return ResponseEntity.ok(response);
    }

    /**
     * Get child by child ID (C-YYYY-NNNN)
     * GET /api/children/by-child-id/{childId}
     *
     * Permissions: All authenticated users
     */
    @GetMapping("/by-child-id/{childId}")
    public ResponseEntity<ChildResponse> getChildByChildId(@PathVariable String childId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.getChildByChildId(childId, currentUser)
                .orElseThrow(() -> new RuntimeException("Child not found"));

        ChildResponse response = ChildMapper.toResponse(child);
        return ResponseEntity.ok(response);
    }

    /**
     * Search children
     * GET /api/children/search?q={query}
     *
     * Searches by name or child ID
     * School-based filtering applied automatically
     */
    @GetMapping("/search")
    public ResponseEntity<List<ChildSummaryDTO>> searchChildren(@RequestParam(required = false) String q) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Child> children = childService.searchChildren(q, currentUser);

        List<ChildSummaryDTO> summaries = children.stream()
                .map(ChildMapper::toSummary)
                .toList();

        return ResponseEntity.ok(summaries);
    }

    /**
     * Get all accessible children
     * GET /api/children
     *
     * Returns all children accessible to current user (school-filtered)
     */
    @GetMapping
    public ResponseEntity<List<ChildSummaryDTO>> getAllChildren() {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Child> children = childService.getAllAccessibleChildren(currentUser);

        List<ChildSummaryDTO> summaries = children.stream()
                .map(ChildMapper::toSummary)
                .toList();

        return ResponseEntity.ok(summaries);
    }

    /**
     * Get children by school
     * GET /api/children/school/{schoolId}
     *
     * Permissions: ADMIN, LEERONDERSTEUNER, CLB (all schools)
     *              Others can only see their own school
     */
    @GetMapping("/school/{schoolId}")
    public ResponseEntity<List<ChildSummaryDTO>> getChildrenBySchool(@PathVariable Long schoolId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Child> children = childService.getChildrenBySchool(schoolId, currentUser);

        List<ChildSummaryDTO> summaries = children.stream()
                .map(ChildMapper::toSummary)
                .toList();

        return ResponseEntity.ok(summaries);
    }

    /**
     * Get children by school year
     * GET /api/children/school-year/{schoolYear}
     */
    @GetMapping("/school-year/{schoolYear}")
    public ResponseEntity<List<ChildSummaryDTO>> getChildrenBySchoolYear(@PathVariable String schoolYear) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Child> children = childService.getChildrenBySchoolYear(schoolYear, currentUser);

        List<ChildSummaryDTO> summaries = children.stream()
                .map(ChildMapper::toSummary)
                .toList();

        return ResponseEntity.ok(summaries);
    }

    /**
     * Get children by grade
     * GET /api/children/grade/{grade}
     */
    @GetMapping("/grade/{grade}")
    public ResponseEntity<List<ChildSummaryDTO>> getChildrenByGrade(@PathVariable String grade) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Child> children = childService.getChildrenByGrade(grade, currentUser);

        List<ChildSummaryDTO> summaries = children.stream()
                .map(ChildMapper::toSummary)
                .toList();

        return ResponseEntity.ok(summaries);
    }

    /**
     * Update child
     * PUT /api/children/{id}
     *
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<ChildResponse> updateChild(
            @PathVariable Long id,
            @Valid @RequestBody UpdateChildRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.updateChild(
                id,
                request.getFirstName(),
                request.getLastName(),
                request.getDateOfBirth(),
                request.getCurrentGrade(),
                request.getSchoolYear(),
                request.getIacReceivedDate(),
                request.getParentGuardianName(),
                request.getParentGuardianEmail(),
                request.getNotes(),
                currentUser
        );

        ChildResponse response = ChildMapper.toResponse(child);
        return ResponseEntity.ok(response);
    }

    /**
     * Deactivate child
     * DELETE /api/children/{id}
     *
     * Soft delete - sets active = false
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<Void> deactivateChild(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        childService.deactivateChild(id, currentUser);

        return ResponseEntity.noContent().build();
    }

    /**
     * Reactivate child
     * PATCH /api/children/{id}/reactivate
     *
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @PatchMapping("/{id}/reactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<ChildResponse> reactivateChild(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        childService.reactivateChild(id, currentUser);

        Child child = childService.getChildById(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Child not found"));

        ChildResponse response = ChildMapper.toResponse(child);
        return ResponseEntity.ok(response);
    }

    /**
     * Batch update school year
     * PATCH /api/children/batch/school-year
     *
     * Request body: {"childIds": [1,2,3], "schoolYear": "2024-2025"}
     * Permissions: ADMIN, ZORGLEERKRACHT
     */
    @PatchMapping("/batch/school-year")
    @PreAuthorize("hasAnyRole('ADMIN', 'ZORGLEERKRACHT')")
    public ResponseEntity<Void> batchUpdateSchoolYear(
            @RequestBody BatchUpdateSchoolYearRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        childService.batchUpdateSchoolYear(
                request.getChildIds(),
                request.getSchoolYear(),
                currentUser
        );

        return ResponseEntity.ok().build();
    }

    /**
     * Batch update grade
     * PATCH /api/children/batch/grade
     *
     * Request body: {"childIds": [1,2,3], "grade": "3de leerjaar"}
     * Permissions: ADMIN, ZORGLEERKRACHT
     */
    @PatchMapping("/batch/grade")
    @PreAuthorize("hasAnyRole('ADMIN', 'ZORGLEERKRACHT')")
    public ResponseEntity<Void> batchUpdateGrade(
            @RequestBody BatchUpdateGradeRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        childService.batchUpdateGrade(
                request.getChildIds(),
                request.getGrade(),
                currentUser
        );

        return ResponseEntity.ok().build();
    }

    /**
     * Count accessible children
     * GET /api/children/count
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countChildren() {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        long count = childService.countAccessibleChildren(currentUser);

        return ResponseEntity.ok(count);
    }


    /**
     * Request DTO for batch school year update
     */
    public static class BatchUpdateSchoolYearRequest {
        private List<Long> childIds;
        private String schoolYear;

        public List<Long> getChildIds() {
            return childIds;
        }

        public void setChildIds(List<Long> childIds) {
            this.childIds = childIds;
        }

        public String getSchoolYear() {
            return schoolYear;
        }

        public void setSchoolYear(String schoolYear) {
            this.schoolYear = schoolYear;
        }
    }

    /**
     * Request DTO for batch grade update
     */
    public static class BatchUpdateGradeRequest {
        private List<Long> childIds;
        private String grade;

        public List<Long> getChildIds() {
            return childIds;
        }

        public void setChildIds(List<Long> childIds) {
            this.childIds = childIds;
        }

        public String getGrade() {
            return grade;
        }

        public void setGrade(String grade) {
            this.grade = grade;
        }
    }
}