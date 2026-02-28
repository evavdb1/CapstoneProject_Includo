package org.evavdb1.includo.controllers;

import org.evavdb1.includo.entities.Child;
import org.evavdb1.includo.entities.ChildGoal;
import org.evavdb1.includo.entities.Evaluation;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.exceptions.ResourceNotFoundException;
import org.evavdb1.includo.mappers.ChildMapper;
import org.evavdb1.includo.security.JwtAuthenticationFilter;
import org.evavdb1.includo.services.ChildGoalService;
import org.evavdb1.includo.services.ChildService;
import org.evavdb1.includo.services.EvaluationService;
import org.evavdb1.includo.services.ReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Report Controller
 * Handles all report generation: progress reports, batch ZIP reports
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);

    @Autowired
    private ReportService reportService;

    @Autowired
    private ChildService childService;

    @Autowired
    private ChildGoalService childGoalService;

    @Autowired
    private EvaluationService evaluationService;

    /**
     * Generate progress report for a child
     * POST /api/reports/{childId}/progress
     *
     * Permissions: All authenticated users (school access control in service)
     */
    @PostMapping("/{childId}/progress")
    public ResponseEntity<Resource> generateProgressReport(
            @PathVariable Long childId,
            @RequestBody ProgressReportRequest request) {

        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.getChildById(childId, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Leerling niet gevonden"));

        byte[] pdfBytes = reportService.generateProgressReport(
                childId,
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
     * GET /api/reports/year-end-batch/{schoolId}
     *
     * Permissions: ADMIN, DIRECTEUR, LEERONDERSTEUNER
     */
    @GetMapping("/year-end-batch/{schoolId}")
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
     * GET /api/reports/{childId}/evaluations
     */
    @GetMapping("/{childId}/evaluations")
    public ResponseEntity<List<EvaluationForReportDTO>> getEvaluationsForReport(@PathVariable Long childId) {
        User currentUser = JwtAuthenticationFilter.getCurrentUser();

        Child child = childService.getChildById(childId, currentUser)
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

    // Inner DTOs
    public static class ProgressReportRequest {
        private boolean includeFullGoalText;
        private List<Long> evaluationIds;
        private LocalDate startDate;
        private LocalDate endDate;

        public boolean isIncludeFullGoalText() { return includeFullGoalText; }
        public void setIncludeFullGoalText(boolean v) { this.includeFullGoalText = v; }
        public List<Long> getEvaluationIds() { return evaluationIds; }
        public void setEvaluationIds(List<Long> v) { this.evaluationIds = v; }
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate v) { this.startDate = v; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate v) { this.endDate = v; }
    }

    public static class EvaluationForReportDTO {
        private Long id;
        private LocalDate evaluationDate;
        private String evaluationType;
        private Integer progressLevel;
        private String goalId;
        private String goalDescription;
        private boolean recommended;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public LocalDate getEvaluationDate() { return evaluationDate; }
        public void setEvaluationDate(LocalDate v) { this.evaluationDate = v; }
        public String getEvaluationType() { return evaluationType; }
        public void setEvaluationType(String v) { this.evaluationType = v; }
        public Integer getProgressLevel() { return progressLevel; }
        public void setProgressLevel(Integer v) { this.progressLevel = v; }
        public String getGoalId() { return goalId; }
        public void setGoalId(String v) { this.goalId = v; }
        public String getGoalDescription() { return goalDescription; }
        public void setGoalDescription(String v) { this.goalDescription = v; }
        public boolean isRecommended() { return recommended; }
        public void setRecommended(boolean v) { this.recommended = v; }
    }
}