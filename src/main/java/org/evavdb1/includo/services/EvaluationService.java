package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.ChildGoal;
import org.evavdb1.includo.entities.Evaluation;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.repositories.ChildGoalRepository;
import org.evavdb1.includo.repositories.EvaluationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service for Evaluation management
 * Handles adding and viewing evaluations/assessments
 */
@Service
@Transactional
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final ChildGoalRepository childGoalRepository;
    private final AuditService auditService;

    @Autowired
    public EvaluationService(EvaluationRepository evaluationRepository,
                             ChildGoalRepository childGoalRepository,
                             AuditService auditService) {
        this.evaluationRepository = evaluationRepository;
        this.childGoalRepository = childGoalRepository;
        this.auditService = auditService;
    }

    // ========== ADD EVALUATION ==========

    /**
     * Add an evaluation to a child-goal
     * Frontend: evaluation form with comment, date, progress level, type
     *
     * @param childGoalId - Which child-goal to evaluate
     * @param comment - Evaluation comment (required)
     * @param evaluationDate - Date of evaluation (defaults to today)
     * @param progressLevel - Progress level 1-5 (optional)
     * @param evaluationType - e.g. "Formele evaluatie", "Informele observatie", "Oudercontact"
     * @param currentUser - Who is evaluating
     */
    public Evaluation addEvaluation(Long childGoalId, String comment, LocalDate evaluationDate,
                                    Integer progressLevel, String evaluationType, User currentUser) {

        // Check permission
        if (!currentUser.canModifyData()) {
            throw new RuntimeException("User does not have permission to add evaluations");
        }

        // Validate comment
        if (comment == null || comment.trim().isEmpty()) {
            throw new RuntimeException("Evaluation comment is required");
        }

        // Get child-goal
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new RuntimeException("Child-goal not found"));

        // Check school access
        if (!canAccessChild(currentUser, childGoal)) {
            throw new RuntimeException("Access denied: Child not in your school");
        }

        // Validate progress level
        if (progressLevel != null && (progressLevel < 1 || progressLevel > 5)) {
            throw new RuntimeException("Progress level must be between 1 and 5");
        }

        // Create evaluation
        Evaluation evaluation = new Evaluation(childGoal, comment,
                evaluationDate != null ? evaluationDate : LocalDate.now());
        evaluation.setProgressLevel(progressLevel);
        evaluation.setEvaluationType(evaluationType);
        evaluation.setEvaluatedBy(currentUser);

        Evaluation savedEvaluation = evaluationRepository.save(evaluation);

        // Audit log
        auditService.logChildAction(currentUser, childGoal.getChild(), "ADD_EVALUATION",
                "Added evaluation for goal: " + childGoal.getGoal().getDoelId() +
                        " (Progress: " + (progressLevel != null ? progressLevel : "N/A") + ")");

        return savedEvaluation;
    }

    // ========== UPDATE EVALUATION ==========

    /**
     * Update an existing evaluation
     * Frontend: edit evaluation form
     */
    public Evaluation updateEvaluation(Long evaluationId, String comment, LocalDate evaluationDate,
                                       Integer progressLevel, String evaluationType, User currentUser) {

        Evaluation evaluation = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new RuntimeException("Evaluation not found"));

        // Check access
        if (!canAccessChild(currentUser, evaluation.getChildGoal())) {
            throw new RuntimeException("Access denied");
        }

        // Check permission (only creator or ADMIN can edit)
        if (!currentUser.getRole().name().equals("ADMIN") &&
                !evaluation.getEvaluatedBy().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only the creator or admin can edit this evaluation");
        }

        // Validate
        if (comment != null && comment.trim().isEmpty()) {
            throw new RuntimeException("Comment cannot be empty");
        }
        if (progressLevel != null && (progressLevel < 1 || progressLevel > 5)) {
            throw new RuntimeException("Progress level must be between 1 and 5");
        }

        // Update fields
        if (comment != null) {
            evaluation.setComment(comment);
        }
        if (evaluationDate != null) {
            evaluation.setEvaluationDate(evaluationDate);
        }
        evaluation.setProgressLevel(progressLevel);
        evaluation.setEvaluationType(evaluationType);

        Evaluation updated = evaluationRepository.save(evaluation);

        auditService.logChildAction(currentUser, evaluation.getChildGoal().getChild(), "UPDATE_EVALUATION",
                "Updated evaluation for goal: " + evaluation.getChildGoal().getGoal().getDoelId());

        return updated;
    }

    // ========== DELETE EVALUATION ==========

    /**
     * Delete an evaluation
     * Frontend: delete button with confirmation
     */
    public void deleteEvaluation(Long evaluationId, User currentUser) {
        Evaluation evaluation = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new RuntimeException("Evaluation not found"));

        if (!canAccessChild(currentUser, evaluation.getChildGoal())) {
            throw new RuntimeException("Access denied");
        }

        // Only creator or ADMIN can delete
        if (!currentUser.getRole().name().equals("ADMIN") &&
                !evaluation.getEvaluatedBy().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only the creator or admin can delete this evaluation");
        }

        ChildGoal childGoal = evaluation.getChildGoal();
        evaluationRepository.delete(evaluation);

        auditService.logChildAction(currentUser, childGoal.getChild(), "DELETE_EVALUATION",
                "Deleted evaluation for goal: " + childGoal.getGoal().getDoelId());
    }

    // ========== GET EVALUATIONS ==========

    /**
     * Get all evaluations for a child-goal
     * Frontend: evaluation history for a specific goal
     */
    public List<Evaluation> getEvaluationsForChildGoal(Long childGoalId, User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new RuntimeException("Child-goal not found"));

        if (!canAccessChild(currentUser, childGoal)) {
            throw new RuntimeException("Access denied");
        }

        return evaluationRepository.findByChildGoalOrderByEvaluationDateDesc(childGoal);
    }

    /**
     * Get recent evaluations for a child-goal (last 5)
     * Frontend: quick view of recent progress
     */
    public List<Evaluation> getRecentEvaluations(Long childGoalId, User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new RuntimeException("Child-goal not found"));

        if (!canAccessChild(currentUser, childGoal)) {
            throw new RuntimeException("Access denied");
        }

        return evaluationRepository.findTop5ByChildGoalOrderByEvaluationDateDesc(childGoal);
    }

    /**
     * Get evaluations in a date range for a child-goal
     * Frontend: filter evaluations by date range
     */
    public List<Evaluation> getEvaluationsByDateRange(Long childGoalId, LocalDate fromDate,
                                                      LocalDate toDate, User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new RuntimeException("Child-goal not found"));

        if (!canAccessChild(currentUser, childGoal)) {
            throw new RuntimeException("Access denied");
        }

        return evaluationRepository.findByChildGoalAndDateBetween(childGoal, fromDate, toDate);
    }

    /**
     * Get evaluations by a specific user
     * Frontend: "My Evaluations" page
     */
    public List<Evaluation> getEvaluationsByUser(User user) {
        return evaluationRepository.findByEvaluatedBy(user);
    }

    /**
     * Get evaluations by user in date range
     * Frontend: filter my evaluations by date
     */
    public List<Evaluation> getEvaluationsByUserAndDateRange(User user, LocalDate fromDate,
                                                             LocalDate toDate) {
        return evaluationRepository.findByUserAndDateBetween(user, fromDate, toDate);
    }

    /**
     * Get evaluations by type
     * Frontend: filter by evaluation type
     */
    public List<Evaluation> getEvaluationsByType(String evaluationType) {
        return evaluationRepository.findByEvaluationType(evaluationType);
    }

    /**
     * Get evaluations by progress level for a child-goal
     * Frontend: filter evaluations showing specific progress level
     */
    public List<Evaluation> getEvaluationsByProgressLevel(Long childGoalId, Integer progressLevel,
                                                          User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new RuntimeException("Child-goal not found"));

        if (!canAccessChild(currentUser, childGoal)) {
            throw new RuntimeException("Access denied");
        }

        return evaluationRepository.findByChildGoalAndProgressLevel(childGoal, progressLevel);
    }

    /**
     * Get latest evaluation for a child-goal
     * Frontend: show most recent evaluation on goal card
     */
    public Optional<Evaluation> getLatestEvaluation(Long childGoalId, User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new RuntimeException("Child-goal not found"));

        if (!canAccessChild(currentUser, childGoal)) {
            throw new RuntimeException("Access denied");
        }

        List<Evaluation> latest = evaluationRepository.findLatestByChildGoal(childGoal);
        return latest.isEmpty() ? Optional.empty() : Optional.of(latest.get(0));
    }

    // ========== STATISTICS ==========

    /**
     * Count evaluations for a child-goal
     * Frontend: show "X evaluations" on goal card
     */
    public long countEvaluations(Long childGoalId, User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new RuntimeException("Child-goal not found"));

        if (!canAccessChild(currentUser, childGoal)) {
            throw new RuntimeException("Access denied");
        }

        return evaluationRepository.countByChildGoal(childGoal);
    }

    /**
     * Get evaluation by ID with access control
     */
    public Optional<Evaluation> getEvaluationById(Long evaluationId, User currentUser) {
        Optional<Evaluation> evaluationOpt = evaluationRepository.findById(evaluationId);

        if (evaluationOpt.isEmpty()) {
            return Optional.empty();
        }

        Evaluation evaluation = evaluationOpt.get();

        if (!canAccessChild(currentUser, evaluation.getChildGoal())) {
            throw new RuntimeException("Access denied");
        }

        return Optional.of(evaluation);
    }

    // ========== ACCESS CONTROL HELPER ==========

    /**
     * Check if user can access a child-goal
     */
    private boolean canAccessChild(User user, ChildGoal childGoal) {
        if (user.canAccessAllSchools()) {
            return true;
        }

        if (user.isSchoolRestricted()) {
            return childGoal.getChild().getSchool().getId().equals(user.getSchool().getId());
        }

        return false;
    }
}