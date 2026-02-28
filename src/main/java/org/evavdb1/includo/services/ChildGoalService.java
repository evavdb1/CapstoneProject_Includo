package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.*;
import org.evavdb1.includo.exceptions.AccessDeniedException;
import org.evavdb1.includo.exceptions.BusinessRuleException;
import org.evavdb1.includo.exceptions.DuplicateResourceException;
import org.evavdb1.includo.exceptions.ResourceNotFoundException;
import org.evavdb1.includo.repositories.ChildGoalRepository;
import org.evavdb1.includo.repositories.ChildRepository;
import org.evavdb1.includo.repositories.GoalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ChildGoalService {

    private final ChildGoalRepository childGoalRepository;
    private final ChildRepository childRepository;
    private final GoalRepository goalRepository;
    private final AuditService auditService;

    @Autowired
    public ChildGoalService(ChildGoalRepository childGoalRepository, ChildRepository childRepository,
                            GoalRepository goalRepository, AuditService auditService) {
        this.childGoalRepository = childGoalRepository;
        this.childRepository = childRepository;
        this.goalRepository = goalRepository;
        this.auditService = auditService;
    }

    /**
     * Assign a goal to a child
     * Frontend: goal browser → select goal → set target date, priority, notes
     *
     * @param childId - Child ID
     * @param goalId - Goal ID (doelId)
     * @param targetDate - Optional target date
     * @param priority - Optional priority (1=high, 2=medium, 3=low)
     * @param notes - Optional notes
     * @param currentUser - Who is assigning
     */
    public ChildGoal assignGoal(Long childId, String goalId, LocalDate targetDate,
                                Integer priority, String notes, User currentUser) {

        if (!currentUser.canModifyData()) {
            throw new BusinessRuleException("User does not have permission to assign goals");
        }

        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new ResourceNotFoundException("Child", "id", childId));

        if (!canAccessChild(currentUser, child)) {
            throw new AccessDeniedException("Access denied: Child not in your school");
        }

        Goal goal = goalRepository.findByDoelId(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal", "doelId", goalId));

        if (!goal.getActief()) {
            throw new BusinessRuleException("Cannot assign inactive goal");
        }

        if (childGoalRepository.existsByChildAndGoal(child, goal)) {
            throw new DuplicateResourceException("Goal already assigned to this child");
        }

        ChildGoal childGoal = new ChildGoal(child, goal, GoalStatus.NOT_STARTED, LocalDate.now());
        childGoal.setTargetDate(targetDate);
        childGoal.setPriority(priority);
        childGoal.setNotes(notes);
        childGoal.setAssignedBy(currentUser);

        ChildGoal savedChildGoal = childGoalRepository.save(childGoal);

        auditService.logChildAction(currentUser, child, "ASSIGN_GOAL",
                "Assigned goal: " + goal.getDoelId() + " to " + child.getFullName());

        return savedChildGoal;
    }

    public List<ChildGoal> assignMultipleGoals(Long childId, List<String> goalIds, User currentUser) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new ResourceNotFoundException("Child", "id", childId));

        if (!canAccessChild(currentUser, child)) {
            throw new AccessDeniedException("Access denied");
        }

        if (!currentUser.canModifyData()) {
            throw new BusinessRuleException("No permission to assign goals");
        }

        List<ChildGoal> assigned = new java.util.ArrayList<>();

        for (String goalId : goalIds) {
            Goal goal = goalRepository.findByDoelId(goalId).orElse(null);
            if (goal != null && goal.getActief() &&
                    !childGoalRepository.existsByChildAndGoal(child, goal)) {

                ChildGoal childGoal = new ChildGoal(child, goal, GoalStatus.NOT_STARTED, LocalDate.now());
                childGoal.setAssignedBy(currentUser);
                assigned.add(childGoalRepository.save(childGoal));
            }
        }

        auditService.logChildAction(currentUser, child, "ASSIGN_MULTIPLE_GOALS",
                "Assigned " + assigned.size() + " goals to " + child.getFullName());

        return assigned;
    }

    public ChildGoal updateStatus(Long childGoalId, GoalStatus newStatus, User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new ResourceNotFoundException("ChildGoal", "id", childGoalId));

        if (!canAccessChild(currentUser, childGoal.getChild())) {
            throw new AccessDeniedException("Access denied");
        }

        if (!currentUser.canModifyData()) {
            throw new BusinessRuleException("No permission to modify");
        }

        GoalStatus oldStatus = childGoal.getStatus();
        childGoal.setStatus(newStatus);

        if (newStatus == GoalStatus.ACHIEVED && childGoal.getAchievedDate() == null) {
            childGoal.setAchievedDate(LocalDate.now());
        }

        ChildGoal updated = childGoalRepository.save(childGoal);

        auditService.logChildAction(currentUser, childGoal.getChild(), "UPDATE_GOAL_STATUS",
                "Changed goal status from " + oldStatus + " to " + newStatus +
                        " for goal: " + childGoal.getGoal().getDoelId());

        return updated;
    }

    public ChildGoal updateChildGoal(Long childGoalId, GoalStatus status,LocalDate targetDate, Integer priority,
                                     String notes, User currentUser) {

        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new ResourceNotFoundException("ChildGoal", "id", childGoalId));

        if (!canAccessChild(currentUser, childGoal.getChild())) {
            throw new AccessDeniedException("Access denied");
        }

        if (!currentUser.canModifyData()) {
            throw new BusinessRuleException("No permission to modify");
        }

        if (status != null) {
            childGoal.setStatus(status);
        }

        childGoal.setTargetDate(targetDate);
        childGoal.setPriority(priority);
        childGoal.setNotes(notes);

        ChildGoal updated = childGoalRepository.save(childGoal);

        auditService.logChildAction(currentUser, childGoal.getChild(), "UPDATE_CHILD_GOAL",
                "Updated child-goal details for goal: " + childGoal.getGoal().getDoelId());

        return updated;
    }

    public List<ChildGoal> getGoalsForChild(Long childId, User currentUser) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new ResourceNotFoundException("Child", "childId", childId));

        if (!canAccessChild(currentUser, child)) {
            throw new AccessDeniedException("Access denied");
        }

        auditService.logChildAction(currentUser, child, "VIEW_CHILD_GOALS",
                "Viewed goals for " + child.getFullName());

        return childGoalRepository.findByChildOrderByAssignedDateDesc(child);
    }

    public List<ChildGoal> getGoalsWithEvaluations(Long childId, User currentUser) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new ResourceNotFoundException("Child", "childId", childId));

        if (!canAccessChild(currentUser, child)) {
            throw new AccessDeniedException("Access denied");
        }

        return childGoalRepository.findByChildWithEvaluations(child);
    }

    public List<ChildGoal> getGoalsByStatus(Long childId, GoalStatus status, User currentUser) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new ResourceNotFoundException("Child",  "childId", childId));

        if (!canAccessChild(currentUser, child)) {
            throw new AccessDeniedException("Access denied");
        }

        return childGoalRepository.findByChildAndStatus(child, status);
    }

    public List<ChildGoal> getUpcomingGoals(Long childId, User currentUser) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new ResourceNotFoundException("Child", "childId", childId));

        if (!canAccessChild(currentUser, child)) {
            throw new AccessDeniedException("Access denied");
        }

        LocalDate today = LocalDate.now();
        LocalDate endOfYear = LocalDate.of(today.getYear(), 12, 31);

        return childGoalRepository.findUpcomingGoalsByChild(child, today, endOfYear);
    }

    public List<ChildGoal> getActiveChildGoals(Child child) {
        return childGoalRepository.findByChildAndStatusNot(child, GoalStatus.DISCONTINUED);
    }

    public void removeGoal(Long childGoalId, User currentUser) {
        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new ResourceNotFoundException("ChildGoal", "childGoalId", childGoalId));

        if (!canAccessChild(currentUser, childGoal.getChild())) {
            throw new AccessDeniedException("Access denied");
        }

        if (!currentUser.canModifyData()) {
            throw new BusinessRuleException("No permission to remove goals");
        }

        childGoal.setStatus(GoalStatus.DISCONTINUED);
        childGoalRepository.save(childGoal);

        auditService.logChildAction(currentUser, childGoal.getChild(), "DISCONTINUE_GOAL",
                "Discontinued goal: " + childGoal.getGoal().getDoelId() +
                        " for " + childGoal.getChild().getFullName());
    }

    public void deleteChildGoal(Long childGoalId, User currentUser) {
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new BusinessRuleException("Only admin can permanently delete child-goals");
        }

        ChildGoal childGoal = childGoalRepository.findById(childGoalId)
                .orElseThrow(() -> new ResourceNotFoundException("ChildGoal", "id", childGoalId));

        Child child = childGoal.getChild();
        String goalId = childGoal.getGoal().getDoelId();

        childGoalRepository.delete(childGoal);

        auditService.logChildAction(currentUser, child, "DELETE_CHILD_GOAL",
                "Permanently deleted child-goal: " + goalId);
    }

    public Optional<ChildGoal> getChildGoalById(Long childGoalId, User currentUser) {
        Optional<ChildGoal> childGoalOpt = childGoalRepository.findById(childGoalId);

        if (childGoalOpt.isEmpty()) {
            return Optional.empty();
        }

        ChildGoal childGoal = childGoalOpt.get();

        if (!canAccessChild(currentUser, childGoal.getChild())) {
            throw new AccessDeniedException("Access denied");
        }

        return Optional.of(childGoal);
    }

    private boolean canAccessChild(User user, Child child) {
        if (user.canAccessAllSchools()) {
            return true;
        }

        if (user.isSchoolRestricted()) {
            return child.getSchool().getId().equals(user.getSchool().getId());
        }

        return false;
    }
}