package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.ChildGoal;
import org.evavdb1.includo.entities.Evaluation;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.exceptions.AccessDeniedException;
import org.evavdb1.includo.exceptions.BusinessRuleException;
import org.evavdb1.includo.exceptions.ResourceNotFoundException;
import org.evavdb1.includo.exceptions.ValidationException;
import org.evavdb1.includo.repositories.ChildGoalRepository;
import org.evavdb1.includo.repositories.EvaluationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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

        if (!currentUser.canModifyData()) {
            throw new BusinessRuleException("User does not have permission to add evaluations");
        }

        if (comment == null || comment.trim().isEmpty()) {
            throw new ValidationException("comment","Evaluation comment is required");
        }

        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new ResourceNotFoundException("ChildGoal", "id",  childGoalId));

        if (!canAccessChild(currentUser, childGoal)) {
            throw new AccessDeniedException("Access denied: Child not in your school");
        }

        if (progressLevel != null && (progressLevel < 1 || progressLevel > 5)) {
            throw new ValidationException("progressLevel", "Progress level must be between 1 and 5");
        }

        Evaluation evaluation = new Evaluation(childGoal, comment,
                evaluationDate != null ? evaluationDate : LocalDate.now());
        evaluation.setProgressLevel(progressLevel);
        evaluation.setEvaluationType(evaluationType);
        evaluation.setEvaluatedBy(currentUser);

        Evaluation savedEvaluation = evaluationRepository.save(evaluation);

        auditService.logChildAction(currentUser, childGoal.getChild(), "ADD_EVALUATION",
                "Added evaluation for goal: " + childGoal.getGoal().getDoelId() +
                        " (Progress: " + (progressLevel != null ? progressLevel : "N/A") + ")");

        return savedEvaluation;
    }


    public void deleteEvaluation(Long evaluationId, User currentUser) {
        Evaluation evaluation = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new ResourceNotFoundException("Evaluation", "id", evaluationId));

        if (!canAccessChild(currentUser, evaluation.getChildGoal())) {
            throw new AccessDeniedException("Access denied");
        }

        if (!currentUser.getRole().name().equals("ADMIN") &&
                !evaluation.getEvaluatedBy().getId().equals(currentUser.getId())) {
            throw new BusinessRuleException("Only the creator or admin can delete this evaluation");
        }

        ChildGoal childGoal = evaluation.getChildGoal();
        evaluationRepository.delete(evaluation);

        auditService.logChildAction(currentUser, childGoal.getChild(), "DELETE_EVALUATION",
                "Deleted evaluation for goal: " + childGoal.getGoal().getDoelId());
    }


    public List<Evaluation> getEvaluationsForChildGoal(Long childGoalId, User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new ResourceNotFoundException("ChildGoal", "id", childGoalId));

        if (!canAccessChild(currentUser, childGoal)) {
            throw new AccessDeniedException("Access denied");
        }

        return evaluationRepository.findByChildGoalOrderByEvaluationDateDesc(childGoal);
    }


    public List<Evaluation> getRecentEvaluations(Long childGoalId, User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new ResourceNotFoundException("ChildGoal", "id", childGoalId));

        if (!canAccessChild(currentUser, childGoal)) {
            throw new AccessDeniedException("Access denied");
        }

        return evaluationRepository.findTop5ByChildGoalOrderByEvaluationDateDesc(childGoal);
    }


    public List<Evaluation> getEvaluationsByDateRange(Long childGoalId, LocalDate fromDate,
                                                      LocalDate toDate, User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new ResourceNotFoundException("ChildGoal", "id", childGoalId));

        if (!canAccessChild(currentUser, childGoal)) {
            throw new AccessDeniedException("Access denied");
        }

        return evaluationRepository.findByChildGoalAndDateBetween(childGoal, fromDate, toDate);
    }


    public List<Evaluation> getEvaluationsByType(String evaluationType) {
        return evaluationRepository.findByEvaluationType(evaluationType);
    }


    public List<Evaluation> getEvaluationsByProgressLevel(Long childGoalId, Integer progressLevel,
                                                          User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new ResourceNotFoundException("ChildGoal", "id", childGoalId));

        if (!canAccessChild(currentUser, childGoal)) {
            throw new AccessDeniedException("Access denied");
        }

        return evaluationRepository.findByChildGoalAndProgressLevel(childGoal, progressLevel);
    }


    public Optional<Evaluation> getLatestEvaluation(Long childGoalId, User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new ResourceNotFoundException("ChildGoal", "id", childGoalId));

        if (!canAccessChild(currentUser, childGoal)) {
            throw new AccessDeniedException("Access denied");
        }

        List<Evaluation> latest = evaluationRepository.findLatestByChildGoal(childGoal);
        return latest.isEmpty() ? Optional.empty() : Optional.of(latest.get(0));
    }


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