package org.evavdb1.includo.controllers;

import jakarta.validation.Valid;
import org.evavdb1.includo.dto.request.CreateChildRequest;
import org.evavdb1.includo.dto.request.UpdateChildRequest;
import org.evavdb1.includo.dto.response.ChildResponse;
import org.evavdb1.includo.dto.response.ChildSummaryDTO;
import org.evavdb1.includo.entities.Child;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.exceptions.ResourceNotFoundException;
import org.evavdb1.includo.mappers.ChildMapper;
import org.evavdb1.includo.security.JwtAuthenticationFilter;
import org.evavdb1.includo.services.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/children")
public class ChildController {

    private static final Logger logger = LoggerFactory.getLogger(ChildController.class);

    @Autowired
    private ChildService childService;

    @Autowired
    private FileStorageService fileStorageService;


    /**
     * Enroll a new child
     * POST /api/children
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
                request.getLeerjaar(),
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
     * Permissions: All authenticated users (school access control in service)
     */
    @GetMapping("/{id}")
    public ResponseEntity<ChildResponse> getChild(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.getChildById(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Child not found"));

        ChildResponse response = ChildMapper.toResponse(child);
        return ResponseEntity.ok(response);
    }

    /**
     * Get child by child ID (LL-YYYY-NNNN)
     * GET /api/children/by-child-id/{childId}
     * Permissions: All authenticated users
     */
    @GetMapping("/by-child-id/{childId}")
    public ResponseEntity<ChildResponse> getChildByChildId(@PathVariable String childId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.getChildByChildId(childId, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Child not found"));

        ChildResponse response = ChildMapper.toResponse(child);
        return ResponseEntity.ok(response);
    }

    /**
     * Search children
     * GET /api/children/search?q={query}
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
     * Update child
     * PUT /api/children/{id}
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
                request.getLeerjaar(),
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
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @PatchMapping("/{id}/reactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<ChildResponse> reactivateChild(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        childService.reactivateChild(id, currentUser);

        Child child = childService.getChildById(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Child not found"));

        ChildResponse response = ChildMapper.toResponse(child);
        return ResponseEntity.ok(response);
    }

    /**
     * Batch update school year
     * PATCH /api/children/batch/school-year
     * Request body: {"childIds": [1,2,3], "schoolYear": "2024-2025"}
     * Permissions: ('ADMIN', 'LEERONDERSTEUNER', 'DIRECTEUR')
     */
    @PatchMapping("/batch/school-year")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'DIRECTEUR')")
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
     * Batch update leerjaar
     * PATCH /api/children/batch/grade
     * Permissions: ('ADMIN', 'LEERONDERSTEUNER', 'DIRECTEUR')
     */
    @PatchMapping("/batch/grade")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'DIRECTEUR')")
    public ResponseEntity<Void> batchUpdateLeerjaar(
            @RequestBody BatchUpdateGradeRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        childService.batchUpdateLeerjaar(
                request.getChildIds(),
                request.getLeerjaar(),
                currentUser
        );

        return ResponseEntity.ok().build();
    }

    /**
     * Upload IAC document for a child
     * POST /api/children/{id}/upload-iac
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @PostMapping("/{id}/upload-iac")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<ChildResponse> uploadIacDocument(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.getChildById(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Child not found"));

        if (child.getIacDocumentPath() != null && !child.getIacDocumentPath().isEmpty()) {
            try {
                fileStorageService.deleteFile(child.getIacDocumentPath());
            } catch (Exception e) {
                logger.warn("Could not delete old IAC document: {}", e.getMessage());
            }
        }

        String filePath = fileStorageService.storeFile(file, child.getChildId());

        Child updatedChild = childService.updateIacDocument(id, filePath, LocalDate.now(), currentUser);

        logger.info("IAC document uploaded for child {} by user {}", child.getChildId(), currentUser.getUsername());

        ChildResponse response = ChildMapper.toResponse(child);
        return ResponseEntity.ok(response);
    }

    /**
     * Download IAC document for a child
     * GET /api/children/{id}/download-iac
     * Permissions: All authenticated users (with school access control)
     */
    @GetMapping("/{id}/download-iac")
    public ResponseEntity<Resource> downloadIacDocument(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.getChildById(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Child not found"));

        if (child.getIacDocumentPath() == null || child.getIacDocumentPath().isEmpty()) {
            throw new ResourceNotFoundException("IAC document not found for this child");
        }

        Resource resource = fileStorageService.loadFileAsResource(child.getIacDocumentPath());

        String contentType = "application/pdf";

        String downloadFilename = String.format("IAC_%s_%s_%s.pdf",
                child.getChildId(),
                child.getFirstName(),
                child.getLastName());

        logger.info("IAC document downloaded for child {} by user {}", child.getChildId(), currentUser.getUsername());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + downloadFilename + "\"")
                .body(resource);
    }

    /**
     * Delete IAC document for a child
     * DELETE /api/children/{id}/iac-document
     * Permissions: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT
     */
    @DeleteMapping("/{id}/iac-document")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEERONDERSTEUNER', 'ZORGLEERKRACHT', 'LEERKRACHT')")
    public ResponseEntity<Void> deleteIacDocument(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.getChildById(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Child not found"));

        if (child.getIacDocumentPath() == null || child.getIacDocumentPath().isEmpty()) {
            throw new ResourceNotFoundException("IAC document not found for this child");
        }

        fileStorageService.deleteFile(child.getIacDocumentPath());

        childService.removeIacDocument(id, currentUser);

        logger.info("IAC document deleted for child {} by user {}", child.getChildId(), currentUser.getUsername());

        return ResponseEntity.noContent().build();
    }


    /**
     * Request DTO for batch school year update
     */
    public static class BatchUpdateSchoolYearRequest {
        private List<Long> childIds;
        private String schoolYear;

        public List<Long> getChildIds() {            return childIds;        }
        public void setChildIds(List<Long> childIds) {            this.childIds = childIds;        }
        public String getSchoolYear() {            return schoolYear;        }
        public void setSchoolYear(String schoolYear) {            this.schoolYear = schoolYear;        }
    }

    /**
     * Request DTO for batch grade update
     */
    public static class BatchUpdateGradeRequest {
        private List<Long> childIds;
        private int leerjaar;

        public List<Long> getChildIds() {            return childIds;        }
        public void setChildIds(List<Long> childIds) {            this.childIds = childIds;        }
        public int getLeerjaar() {            return leerjaar;        }
        public void setLeerjaar(int leerjaar) {            this.leerjaar = this.leerjaar;        }
    }

}