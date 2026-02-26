package org.evavdb1.includo.controllers;

import jakarta.validation.Valid;
import org.evavdb1.includo.dto.request.CreateChildRequest;
import org.evavdb1.includo.dto.request.UpdateChildRequest;
import org.evavdb1.includo.dto.response.ChildResponse;
import org.evavdb1.includo.dto.response.ChildSummaryDTO;
import org.evavdb1.includo.entities.Child;
import org.evavdb1.includo.entities.ChildGoal;
import org.evavdb1.includo.entities.Evaluation;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.exceptions.ResourceNotFoundException;
import org.evavdb1.includo.mappers.ChildMapper;
import org.evavdb1.includo.security.JwtAuthenticationFilter;
import org.evavdb1.includo.services.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Child Controller
 * Handles child enrollment, search, and management
 */

@RestController
@RequestMapping("/api/children")
public class ChildController {

    private static final Logger logger = LoggerFactory.getLogger(ChildController.class);

    @Autowired
    private ChildService childService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private ChildGoalService childGoalService;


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
     *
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
     * Get child by child ID (C-YYYY-NNNN)
     * GET /api/children/by-child-id/{childId}
     *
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
    public ResponseEntity<List<ChildSummaryDTO>> getChildrenByLeerjaar(@PathVariable int leerjaar) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        List<Child> children = childService.getChildrenByLeerjaar(leerjaar, currentUser);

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
                .orElseThrow(() -> new ResourceNotFoundException("Child not found"));

        ChildResponse response = ChildMapper.toResponse(child);
        return ResponseEntity.ok(response);
    }

    /**
     * Batch update school year
     * PATCH /api/children/batch/school-year
     *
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
     * Batch update grade
     * PATCH /api/children/batch/grade
     *
     * Request body: {"childIds": [1,2,3], "grade": "3de leerjaar"}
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
     * Upload IAC document for a child
     * POST /api/children/{id}/upload-iac
     *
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
     *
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
     *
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
     * Check if IAC document exists for a child
     * GET /api/children/{id}/has-iac-document
     */
    @GetMapping("/{id}/has-iac-document")
    public ResponseEntity<Boolean> hasIacDocument(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.getChildById(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Child not found"));

        boolean hasDocument = child.getIacDocumentPath() != null
                && !child.getIacDocumentPath().isEmpty()
                && fileStorageService.fileExists(child.getIacDocumentPath());

        return ResponseEntity.ok(hasDocument);
    }

    /**
     * Generate progress report for a child
     * POST /api/children/{id}/report/progress
     *
     * Permissions: All authenticated users (with school access control)
     */
    @PostMapping("/{id}/report/progress")
    public ResponseEntity<Resource> generateProgressReport(
            @PathVariable Long id,
            @RequestBody ProgressReportRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.getChildById(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Leerling niet gevonden"));

        byte[] pdfBytes = reportService.generateProgressReport(
                id,
                request.isIncludeFullGoalText(),
                request.getEvaluationIds(),
                request.getStartDate(),
                request.getEndDate()
        );

        ByteArrayResource resource = new ByteArrayResource(pdfBytes);

        String filename = String.format("GroeiVerslag_%s_%s_%s.pdf",
                child.getChildId(),
                child.getFirstName(),
                child.getLastName());

        logger.info("Progress report generated for child {} by user {}",
                child.getChildId(), currentUser.getUsername());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    /**
     * Generate year-end batch report for a school (ZIP)
     * GET /api/children/report/year-end-batch/{schoolId}
     *
     * Permissions: ADMIN, DIRECTEUR, LEERONDERSTEUNER
     */
    @GetMapping("/report/year-end-batch/{schoolId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DIRECTEUR', 'LEERONDERSTEUNER')")
    public ResponseEntity<Resource> generateYearEndBatchReport(@PathVariable Long schoolId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        byte[] zipBytes = reportService.generateYearEndBatchReport(schoolId);

        ByteArrayResource resource = new ByteArrayResource(zipBytes);

        String filename = String.format("GroeiRapporten_School_%d_%s.zip",
                schoolId,
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        logger.info("Year-end batch report generated for school {} by user {}",
                schoolId, currentUser.getUsername());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    /**
     * Get available evaluations for report selection
     * GET /api/children/{id}/evaluations/for-report
     */
    @GetMapping("/{id}/evaluations/for-report")
    public ResponseEntity<List<EvaluationForReportDTO>> getEvaluationsForReport(@PathVariable Long id) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.getChildById(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Leerling niet gevonden"));

        List<ChildGoal> childGoals = childGoalService.getActiveChildGoals(child);
        List<EvaluationForReportDTO> evaluations = new ArrayList<>();

        for (ChildGoal cg : childGoals) {
            List<Evaluation> evals = evaluationService.getEvaluationsForChildGoal(cg.getId(), currentUser);

            for (Evaluation eval : evals) {
                EvaluationForReportDTO dto = new EvaluationForReportDTO();
                dto.setId(eval.getId());
                dto.setEvaluationDate(eval.getEvaluationDate());
                dto.setEvaluationType(eval.getEvaluationType());
                dto.setProgressLevel(eval.getProgressLevel());
                dto.setGoalId(cg.getGoal().getDoelId());
                dto.setGoalDescription(cg.getGoal().getDoel());
                dto.setRecommended("Formeel".equals(eval.getEvaluationType()) ||
                        "Test".equals(eval.getEvaluationType()));
                evaluations.add(dto);
            }
        }

        return ResponseEntity.ok(evaluations);
    }


    /**
     * Request DTO for progress report generation
     */
    public static class ProgressReportRequest {
        private boolean includeFullGoalText;
        private List<Long> evaluationIds;
        private LocalDate startDate;
        private LocalDate endDate;

        public boolean isIncludeFullGoalText() {            return includeFullGoalText;        }
        public void setIncludeFullGoalText(boolean includeFullGoalText) {            this.includeFullGoalText = includeFullGoalText;        }
        public List<Long> getEvaluationIds() {            return evaluationIds;        }
        public void setEvaluationIds(List<Long> evaluationIds) {            this.evaluationIds = evaluationIds;        }
        public LocalDate getStartDate() {            return startDate;        }
        public void setStartDate(LocalDate startDate) {            this.startDate = startDate;        }
        public LocalDate getEndDate() {            return endDate;        }
        public void setEndDate(LocalDate endDate) {            this.endDate = endDate;        }
    }

    /**
     * DTO for evaluation selection in reports
     */
    public static class EvaluationForReportDTO {
        private Long id;
        private LocalDate evaluationDate;
        private String evaluationType;
        private Integer progressLevel;
        private String goalId;
        private String goalDescription;
        private boolean recommended;

        public Long getId() {            return id;        }
        public void setId(Long id) {            this.id = id;        }
        public LocalDate getEvaluationDate() {            return evaluationDate;        }
        public void setEvaluationDate(LocalDate evaluationDate) {            this.evaluationDate = evaluationDate;        }
        public String getEvaluationType() {            return evaluationType;        }
        public void setEvaluationType(String evaluationType) {            this.evaluationType = evaluationType;        }
        public Integer getProgressLevel() {            return progressLevel;        }
        public void setProgressLevel(Integer progressLevel) {            this.progressLevel = progressLevel;        }
        public String getGoalId() {            return goalId;        }
        public void setGoalId(String goalId) {            this.goalId = goalId;        }
        public String getGoalDescription() {            return goalDescription;        }
        public void setGoalDescription(String goalDescription) {            this.goalDescription = goalDescription;        }
        public boolean isRecommended() {            return recommended;        }
        public void setRecommended(boolean recommended) {            this.recommended = recommended;        }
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