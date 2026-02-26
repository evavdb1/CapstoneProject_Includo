package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.Child;
import org.evavdb1.includo.entities.School;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.exceptions.AccessDeniedException;
import org.evavdb1.includo.exceptions.BusinessRuleException;
import org.evavdb1.includo.exceptions.ResourceNotFoundException;
import org.evavdb1.includo.exceptions.ValidationException;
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


    /**
     * Enroll a new child in the system
     * Frontend: enrollment form with all child details
     *
     * @param firstName - Required
     * @param lastName - Required
     * @param dateOfBirth - Optional
     * @param schoolId - School ID (auto-filled for school-restricted users)
     * @param leerjaar - e.g. "1ste leerjaar"
     * @param schoolYear - e.g. "2024-2025"
     * @param iacReceivedDate - When IAC was received from CLB
     * @param parentGuardianName - Parent/guardian name for reports
     * @param parentGuardianEmail - Email for sending reports
     * @param notes - General notes
     * @param currentUser - Who is enrolling the child
     */
    public Child enrollChild(String firstName, String lastName, LocalDate dateOfBirth,
                             Long schoolId, int leerjaar, String schoolYear,
                             LocalDate iacReceivedDate, String parentGuardianName,
                             String parentGuardianEmail, String notes, User currentUser) {

        if (!currentUser.canEnrollChildren()) {
            throw new BusinessRuleException("User does not have permission to enroll children");
        }

        if (firstName == null || firstName.trim().isEmpty()) {
            throw new ValidationException("firstName","First name is required");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new ValidationException("lastName","Last name is required");
        }

        School school;
        if (currentUser.isSchoolRestricted()) {
            school = currentUser.getSchool();
            if (school == null) {
                throw new BusinessRuleException("User is not assigned to a school");
            }
        } else {
            if (schoolId == null) {
                throw new ValidationException("schoolId","School is required");
            }
            school = schoolRepository.findById(schoolId)
                    .orElseThrow(() -> new ResourceNotFoundException("School", "id", schoolId));
        }

        LocalDate enrollmentDate = LocalDate.now();
        int year = enrollmentDate.getYear();
        long count = childRepository.countByEnrollmentYear(year);
        String childId = ChildIdGenerator.generateChildId(year, (int) (count + 1));

        while (childRepository.existsByChildId(childId)) {
            count++;
            childId = ChildIdGenerator.generateChildId(year, (int) (count + 1));
        }


        Child child = new Child(childId, firstName, lastName, dateOfBirth, school, enrollmentDate);
        child.setLeerjaar(leerjaar);

        if (schoolYear == null || schoolYear.trim().isEmpty()) {
            int currentYear = LocalDate.now().getYear();
            int nextYear = currentYear + 1;
            schoolYear = currentYear + "-" + nextYear;
        }
        child.setSchoolYear(schoolYear);

        child.setIacReceivedDate(iacReceivedDate);
        child.setParentGuardianName(parentGuardianName);
        child.setParentGuardianEmail(parentGuardianEmail);
        child.setNotes(notes);

        Child savedChild = childRepository.save(child);

        auditService.logChildAction(currentUser, savedChild, "ENROLL_CHILD",
                "Enrolled child: " + savedChild.getFullName() + " (ID: " + childId + ")");

        return savedChild;
    }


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

        if (!canAccessChild(currentUser, child)) {
            throw new AccessDeniedException("Access denied: Child not in your school");
        }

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

        if (!canAccessChild(currentUser, child)) {
            throw new AccessDeniedException("Access denied: Child not in your school");
        }

        auditService.logChildAction(currentUser, child, "VIEW_CHILD",
                "Viewed child: " + child.getFullName());

        return Optional.of(child);
    }


    /**
     * General search (name OR child ID) with school-based access control
     * Frontend: single search box
     */
    public List<Child> searchChildren(String query, User currentUser) {
        if (query == null || query.trim().isEmpty()) {
            return getAllAccessibleChildren(currentUser);
        }

        if (currentUser.isSchoolRestricted()) {
            return childRepository.searchGeneralAndSchool(query, currentUser.getSchool());
        } else {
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
            return childRepository.findBySchoolAndActiveTrue(currentUser.getSchool());
        } else {
            return childRepository.findByActiveTrue();
        }
    }


    /**
     * Get children by school (for ADMIN/LEERONDERSTEUNER/CLB)
     */
    public List<Child> getChildrenBySchool(Long schoolId, User currentUser) {
        if (currentUser.isSchoolRestricted()) {
            if (!currentUser.getSchool().getId().equals(schoolId)) {
                throw new AccessDeniedException("Access denied: Cannot view other schools");
            }
        }

        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("School", "id",  schoolId));

        return childRepository.findBySchoolAndActiveTrue(school);
    }


    /**
     * Update child information
     * Frontend: edit form with all fields
     */
    public Child updateChild(Long id, String firstName, String lastName, LocalDate dateOfBirth,
                             int leerjaar, String schoolYear, LocalDate iacReceivedDate,
                             String parentGuardianName, String parentGuardianEmail,
                             String notes, User currentUser) {

        Child child = childRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Child", "id", id));

        if (!canAccessChild(currentUser, child)) {
            throw new AccessDeniedException("Access denied: Child not in your school");
        }

        if (!currentUser.canModifyData()) {
            throw new BusinessRuleException("User does not have permission to modify child data");
        }

        if (firstName != null && !firstName.trim().isEmpty()) {
            child.setFirstName(firstName);
        }
        if (lastName != null && !lastName.trim().isEmpty()) {
            child.setLastName(lastName);
        }
        if (dateOfBirth != null) {
            child.setDateOfBirth(dateOfBirth);
        }
        child.setLeerjaar(leerjaar);
        child.setSchoolYear(schoolYear);
        child.setIacReceivedDate(iacReceivedDate);
        child.setParentGuardianName(parentGuardianName);
        child.setParentGuardianEmail(parentGuardianEmail);
        child.setNotes(notes);

        Child updatedChild = childRepository.save(child);

        auditService.logChildAction(currentUser, updatedChild, "UPDATE_CHILD",
                "Updated child: " + updatedChild.getFullName());

        return updatedChild;
    }

    /**
     * Update only IAC document fields
     * Used by file upload to avoid full entity update
     */
    @Transactional
    public Child updateIacDocument(Long childId, String iacDocumentPath, LocalDate iacReceivedDate, User currentUser) {
        Child child = getChildById(childId, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Child", "id", childId));

        child.setIacDocumentPath(iacDocumentPath);
        child.setIacReceivedDate(iacReceivedDate);

        Child updated = childRepository.save(child);

        auditService.logAction(
                currentUser,
                "UPDATE_IAC_DOCUMENT",
                "Updated IAC document for child " + child.getChildId(),
                "Child",
                childId
        );

        return updated;
    }

    /**
     * Remove IAC document
    */
    @Transactional
    public Child removeIacDocument(Long childId, User currentUser) {
        Child child = getChildById(childId, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Child", "id", childId));

        child.setIacDocumentPath(null);

        Child updated = childRepository.save(child);

        auditService.logAction(
                currentUser,
                "REMOVE_IAC_DOCUMENT",
                "Removed IAC document for child " + child.getChildId(),
                "Child",
                childId
        );

        return updated;
    }


    /**
     * Batch update school year for multiple children
     * Frontend: multi-select + new school year input
     */
    public void batchUpdateSchoolYear(List<Long> childIds, String newSchoolYear, User currentUser) {
        if (!currentUser.getRole().name().equals("ADMIN") &&
                !currentUser.getRole().name().equals("LEERONDERSTEUNER") &&
                !currentUser.getRole().name().equals("DIRECTEUR")) {
            throw new BusinessRuleException("No permission to batch update");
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
     * Batch update current leerjaar
     */
    public void batchUpdateLeerjaar(List<Long> childIds, int newLeerjaar, User currentUser) {
        if (!currentUser.getRole().name().equals("ADMIN") &&
                !currentUser.getRole().name().equals("LEERONDERSTEUNER") &&
                !currentUser.getRole().name().equals("DIRECTEUR")) {
            throw new BusinessRuleException("No permission to batch update");
        }

        for (Long childId : childIds) {
            Child child = childRepository.findById(childId).orElse(null);
            if (child != null && canAccessChild(currentUser, child)) {
                child.setLeerjaar(newLeerjaar);
                childRepository.save(child);
            }
        }

        auditService.logAction(currentUser, "BATCH_UPDATE_LEERJAAR",
                "Updated leerjaar for " + childIds.size() + " children to: " + newLeerjaar,
                "Child", null);
    }


    /**
     * Deactivate child (when leaving school)
     */
    public void deactivateChild(Long id, User currentUser) {
        Child child = childRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Child", "id", id));

        if (!canAccessChild(currentUser, child)) {
            throw new AccessDeniedException("Access denied");
        }

        if (!currentUser.canModifyData()) {
            throw new BusinessRuleException("No permission to modify");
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
                .orElseThrow(() -> new ResourceNotFoundException("Child", "id", id));

        if (!canAccessChild(currentUser, child)) {
            throw new AccessDeniedException("Access denied");
        }

        if (!currentUser.canModifyData()) {
            throw new BusinessRuleException("No permission to modify");
        }

        child.setActive(true);
        childRepository.save(child);

        auditService.logChildAction(currentUser, child, "REACTIVATE_CHILD",
                "Reactivated child: " + child.getFullName());
    }


    /**
     * Check if user can access a child
     * - ADMIN, LEERONDERSTEUNER, CLB can access all children
     * - Others can only access children in their school
     */
    public boolean canAccessChild(User user, Child child) {
        if (user.canAccessAllSchools()) {
            return true;
        }

        if (user.isSchoolRestricted()) {
            return child.getSchool().getId().equals(user.getSchool().getId());
        }

        return false;
    }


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
     * Get children by current leerjaar (accessible to user)
     */
    public List<Child> getChildrenByLeerjaar(int leerjaar, User currentUser) {
        List<Child> allByLJ = childRepository.findByLeerjaarAndActiveTrue(leerjaar);

        if (currentUser.isSchoolRestricted()) {
            return allByLJ.stream()
                    .filter(child -> child.getSchool().getId().equals(currentUser.getSchool().getId()))
                    .toList();
        }

        return allByLJ;
    }
}