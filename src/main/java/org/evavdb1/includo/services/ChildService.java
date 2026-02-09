package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.Child;
import org.evavdb1.includo.entities.School;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.repositories.ChildRepository;
import org.evavdb1.includo.repositories.SchoolRepository;
import org.evavdb1.includo.util.ChildIdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service for Child management
 * Handles enrollment, search with school-based access control
 */
@Service
@Transactional
public class ChildService {

    private final ChildRepository childRepository;
    private final SchoolRepository schoolRepository;
    private final AuditService auditService;

    @Autowired
    public ChildService(ChildRepository childRepository, SchoolRepository schoolRepository,
                        AuditService auditService) {
        this.childRepository = childRepository;
        this.schoolRepository = schoolRepository;
        this.auditService = auditService;
    }

    // ========== ENROLL CHILD ==========

    /**
     * Enroll a new child in the system
     * Frontend: enrollment form with all child details
     *
     * @param firstName - Required
     * @param lastName - Required
     * @param dateOfBirth - Optional
     * @param schoolId - School ID (auto-filled for school-restricted users)
     * @param currentGrade - e.g. "1ste leerjaar"
     * @param schoolYear - e.g. "2024-2025"
     * @param iacReceivedDate - When IAC was received from CLB
     * @param parentGuardianName - Parent/guardian name for reports
     * @param parentGuardianEmail - Email for sending reports
     * @param notes - General notes
     * @param currentUser - Who is enrolling the child
     */
    public Child enrollChild(String firstName, String lastName, LocalDate dateOfBirth,
                             Long schoolId, String currentGrade, String schoolYear,
                             LocalDate iacReceivedDate, String parentGuardianName,
                             String parentGuardianEmail, String notes, User currentUser) {

        // Check permission
        if (!currentUser.canEnrollChildren()) {
            throw new RuntimeException("User does not have permission to enroll children");
        }

        // Validate required fields
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new RuntimeException("First name is required");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new RuntimeException("Last name is required");
        }

        // Determine school
        School school;
        if (currentUser.isSchoolRestricted()) {
            // User must use their assigned school
            school = currentUser.getSchool();
            if (school == null) {
                throw new RuntimeException("User is not assigned to a school");
            }
        } else {
            // ADMIN or LEERONDERSTEUNER can select school
            if (schoolId == null) {
                throw new RuntimeException("School is required");
            }
            school = schoolRepository.findById(schoolId)
                    .orElseThrow(() -> new RuntimeException("School not found"));
        }

        // Generate Child ID: C-YYYY-NNNN
        LocalDate enrollmentDate = LocalDate.now();
        int year = enrollmentDate.getYear();
        long count = childRepository.countByEnrollmentYear(year);
        String childId = ChildIdGenerator.generateChildId(year, (int) (count + 1));

        // Ensure unique ID (safety check)
        while (childRepository.existsByChildId(childId)) {
            count++;
            childId = ChildIdGenerator.generateChildId(year, (int) (count + 1));
        }

        // Create child
        Child child = new Child(childId, firstName, lastName, dateOfBirth, school, enrollmentDate);
        child.setCurrentGrade(currentGrade);
        child.setSchoolYear(schoolYear);
        child.setIacReceivedDate(iacReceivedDate);
        child.setParentGuardianName(parentGuardianName);
        child.setParentGuardianEmail(parentGuardianEmail);
        child.setNotes(notes);

        Child savedChild = childRepository.save(child);

        // Audit log
        auditService.logChildAction(currentUser, savedChild, "ENROLL_CHILD",
                "Enrolled child: " + savedChild.getFullName() + " (ID: " + childId + ")");

        return savedChild;
    }

    // ========== GET CHILD ==========

    /**
     * Get child by ID with access control
     * Checks if user has permission to view this child
     */
    public Optional<Child> getChildById(Long id, User currentUser) {
        Optional<Child> childOpt = childRepository.findById(id);

        if (childOpt.isEmpty()) {
            return Optional.empty();
        }

        Child child = childOpt.get();

        // Check access
        if (!canAccessChild(currentUser, child)) {
            throw new RuntimeException("Access denied: Child not in your school");
        }

        // Audit log (track who viewed)
        auditService.logChildAction(currentUser, child, "VIEW_CHILD",
                "Viewed child: " + child.getFullName());

        return Optional.of(child);
    }

    /**
     * Get child by child ID (C-YYYY-NNNN) with access control
     */
    public Optional<Child> getChildByChildId(String childId, User currentUser) {
        Optional<Child> childOpt = childRepository.findByChildId(childId);

        if (childOpt.isEmpty()) {
            return Optional.empty();
        }

        Child child = childOpt.get();

        // Check access
        if (!canAccessChild(currentUser, child)) {
            throw new RuntimeException("Access denied: Child not in your school");
        }

        // Audit log
        auditService.logChildAction(currentUser, child, "VIEW_CHILD",
                "Viewed child: " + child.getFullName());

        return Optional.of(child);
    }

    // ========== SEARCH WITH ACCESS CONTROL ==========

    /**
     * General search (name OR child ID) with school-based access control
     * Frontend: single search box
     */
    public List<Child> searchChildren(String query, User currentUser) {
        if (query == null || query.trim().isEmpty()) {
            return getAllAccessibleChildren(currentUser);
        }

        if (currentUser.isSchoolRestricted()) {
            // Search within user's school only
            return childRepository.searchGeneralAndSchool(query, currentUser.getSchool());
        } else {
            // ADMIN, LEERONDERSTEUNER, CLB can search all schools
            return childRepository.searchGeneral(query);
        }
    }

    /**
     * Search by name with access control
     */
    public List<Child> searchByName(String name, User currentUser) {
        if (name == null || name.trim().isEmpty()) {
            return getAllAccessibleChildren(currentUser);
        }

        if (currentUser.isSchoolRestricted()) {
            return childRepository.searchByNameAndSchool(name, currentUser.getSchool());
        } else {
            return childRepository.searchByName(name);
        }
    }

    /**
     * Get all children accessible to the current user
     */
    public List<Child> getAllAccessibleChildren(User currentUser) {
        if (currentUser.isSchoolRestricted()) {
            // Return only children from user's school
            return childRepository.findBySchoolAndActiveTrue(currentUser.getSchool());
        } else {
            // ADMIN, LEERONDERSTEUNER, CLB see all children
            return childRepository.findByActiveTrue();
        }
    }

    /**
     * Get children by school (for ADMIN/LEERONDERSTEUNER/CLB)
     */
    public List<Child> getChildrenBySchool(Long schoolId, User currentUser) {
        if (currentUser.isSchoolRestricted()) {
            // Can only see their own school
            if (!currentUser.getSchool().getId().equals(schoolId)) {
                throw new RuntimeException("Access denied: Cannot view other schools");
            }
        }

        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new RuntimeException("School not found"));

        return childRepository.findBySchoolAndActiveTrue(school);
    }

    // ========== UPDATE CHILD ==========

    /**
     * Update child information
     * Frontend: edit form with all fields
     */
    public Child updateChild(Long id, String firstName, String lastName, LocalDate dateOfBirth,
                             String currentGrade, String schoolYear, LocalDate iacReceivedDate,
                             String parentGuardianName, String parentGuardianEmail,
                             String notes, User currentUser) {

        Child child = childRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Child not found"));

        // Check access
        if (!canAccessChild(currentUser, child)) {
            throw new RuntimeException("Access denied: Child not in your school");
        }

        // Check permission to modify
        if (!currentUser.canModifyData()) {
            throw new RuntimeException("User does not have permission to modify child data");
        }

        // Update fields
        if (firstName != null && !firstName.trim().isEmpty()) {
            child.setFirstName(firstName);
        }
        if (lastName != null && !lastName.trim().isEmpty()) {
            child.setLastName(lastName);
        }
        if (dateOfBirth != null) {
            child.setDateOfBirth(dateOfBirth);
        }
        child.setCurrentGrade(currentGrade);
        child.setSchoolYear(schoolYear);
        child.setIacReceivedDate(iacReceivedDate);
        child.setParentGuardianName(parentGuardianName);
        child.setParentGuardianEmail(parentGuardianEmail);
        child.setNotes(notes);

        Child updatedChild = childRepository.save(child);

        // Audit log
        auditService.logChildAction(currentUser, updatedChild, "UPDATE_CHILD",
                "Updated child: " + updatedChild.getFullName());

        return updatedChild;
    }

    /**
     * Update IAC document path
     */
    public void updateIacDocument(Long id, String iacDocumentPath, User currentUser) {
        Child child = childRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Child not found"));

        if (!canAccessChild(currentUser, child)) {
            throw new RuntimeException("Access denied");
        }

        if (!currentUser.canModifyData()) {
            throw new RuntimeException("No permission to modify");
        }

        child.setIacDocumentPath(iacDocumentPath);
        childRepository.save(child);

        auditService.logChildAction(currentUser, child, "UPDATE_IAC_DOCUMENT",
                "Updated IAC document for: " + child.getFullName());
    }

    // ========== BATCH OPERATIONS ==========

    /**
     * Batch update school year for multiple children
     * Frontend: multi-select + new school year input
     */
    public void batchUpdateSchoolYear(List<Long> childIds, String newSchoolYear, User currentUser) {
        if (!currentUser.getRole().name().equals("ADMIN") &&
                !currentUser.getRole().name().equals("ZORGLEERKRACHT")) {
            throw new RuntimeException("Only ADMIN and ZORGLEERKRACHT can batch update");
        }

        for (Long childId : childIds) {
            Child child = childRepository.findById(childId).orElse(null);
            if (child != null && canAccessChild(currentUser, child)) {
                child.setSchoolYear(newSchoolYear);
                childRepository.save(child);
            }
        }

        auditService.logAction(currentUser, "BATCH_UPDATE_SCHOOL_YEAR",
                "Updated school year for " + childIds.size() + " children to: " + newSchoolYear,
                "Child", null);
    }

    /**
     * Batch update current grade
     */
    public void batchUpdateGrade(List<Long> childIds, String newGrade, User currentUser) {
        if (!currentUser.getRole().name().equals("ADMIN") &&
                !currentUser.getRole().name().equals("ZORGLEERKRACHT")) {
            throw new RuntimeException("Only ADMIN and ZORGLEERKRACHT can batch update");
        }

        for (Long childId : childIds) {
            Child child = childRepository.findById(childId).orElse(null);
            if (child != null && canAccessChild(currentUser, child)) {
                child.setCurrentGrade(newGrade);
                childRepository.save(child);
            }
        }

        auditService.logAction(currentUser, "BATCH_UPDATE_GRADE",
                "Updated grade for " + childIds.size() + " children to: " + newGrade,
                "Child", null);
    }

    // ========== DEACTIVATE (SOFT DELETE) ==========

    /**
     * Deactivate child (when leaving school)
     */
    public void deactivateChild(Long id, User currentUser) {
        Child child = childRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Child not found"));

        if (!canAccessChild(currentUser, child)) {
            throw new RuntimeException("Access denied");
        }

        if (!currentUser.canModifyData()) {
            throw new RuntimeException("No permission to modify");
        }

        child.setActive(false);
        childRepository.save(child);

        auditService.logChildAction(currentUser, child, "DEACTIVATE_CHILD",
                "Deactivated child: " + child.getFullName());
    }

    /**
     * Reactivate child
     */
    public void reactivateChild(Long id, User currentUser) {
        Child child = childRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Child not found"));

        if (!canAccessChild(currentUser, child)) {
            throw new RuntimeException("Access denied");
        }

        if (!currentUser.canModifyData()) {
            throw new RuntimeException("No permission to modify");
        }

        child.setActive(true);
        childRepository.save(child);

        auditService.logChildAction(currentUser, child, "REACTIVATE_CHILD",
                "Reactivated child: " + child.getFullName());
    }

    // ========== ACCESS CONTROL HELPER ==========

    /**
     * Check if user can access a child
     * - ADMIN, LEERONDERSTEUNER, CLB can access all children
     * - Others can only access children in their school
     */
    private boolean canAccessChild(User user, Child child) {
        if (user.canAccessAllSchools()) {
            return true;
        }

        if (user.isSchoolRestricted()) {
            return child.getSchool().getId().equals(user.getSchool().getId());
        }

        return false;
    }

    // ========== STATISTICS ==========

    /**
     * Count children accessible to user
     */
    public long countAccessibleChildren(User currentUser) {
        return getAllAccessibleChildren(currentUser).size();
    }

    /**
     * Get children by school year (accessible to user)
     */
    public List<Child> getChildrenBySchoolYear(String schoolYear, User currentUser) {
        if (currentUser.isSchoolRestricted()) {
            return childRepository.findBySchoolYearAndSchoolAndActiveTrue(
                    schoolYear, currentUser.getSchool());
        } else {
            return childRepository.findBySchoolYearAndActiveTrue(schoolYear);
        }
    }

    /**
     * Get children by current grade (accessible to user)
     */
    public List<Child> getChildrenByGrade(String grade, User currentUser) {
        List<Child> allByGrade = childRepository.findByCurrentGradeAndActiveTrue(grade);

        if (currentUser.isSchoolRestricted()) {
            // Filter by school
            return allByGrade.stream()
                    .filter(child -> child.getSchool().getId().equals(currentUser.getSchool().getId()))
                    .toList();
        }

        return allByGrade;
    }
}