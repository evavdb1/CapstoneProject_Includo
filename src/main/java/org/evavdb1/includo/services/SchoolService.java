package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.School;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.repositories.SchoolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service for School management
 * ADMIN only can manage schools
 */
@Service
@Transactional
public class SchoolService {

    private final SchoolRepository schoolRepository;
    private final AuditService auditService;

    @Autowired
    public SchoolService(SchoolRepository schoolRepository, AuditService auditService) {
        this.schoolRepository = schoolRepository;
        this.auditService = auditService;
    }

    // ========== CRUD OPERATIONS ==========

    /**
     * Get school by ID
     */
    public Optional<School> getSchoolById(Long id) {
        return schoolRepository.findById(id);
    }

    /**
     * Get school by name
     */
    public Optional<School> getSchoolByName(String name) {
        return schoolRepository.findByName(name);
    }

    /**
     * Get all active schools
     * Frontend: populate school dropdown
     */
    public List<School> getAllActiveSchools() {
        return schoolRepository.findByActiveTrue();
    }

    /**
     * Get all schools (including inactive)
     */
    public List<School> getAllSchools() {
        return schoolRepository.findAll();
    }

    /**
     * Create a new school (ADMIN only)
     * Frontend: form with name, address, phone, email
     */
    public School createSchool(String name, String address, String phone,
                               String email, User currentUser) {
        // Check permission
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Only ADMIN can create schools");
        }

        // Validate name
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("School name is required");
        }

        // Check if name already exists
        if (schoolRepository.existsByName(name)) {
            throw new RuntimeException("School with this name already exists");
        }

        School school = new School(name);
        school.setAddress(address);
        school.setPhone(phone);
        school.setEmail(email);

        School savedSchool = schoolRepository.save(school);

        auditService.logAction(currentUser, "CREATE_SCHOOL",
                "Created school: " + name, "School", savedSchool.getId());

        return savedSchool;
    }

    /**
     * Update school (ADMIN only)
     */
    public School updateSchool(Long id, String name, String address, String phone,
                               String email, User currentUser) {
        // Check permission
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Only ADMIN can update schools");
        }

        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("School not found"));

        // Check if new name conflicts with existing school
        if (name != null && !name.equals(school.getName()) && schoolRepository.existsByName(name)) {
            throw new RuntimeException("School with this name already exists");
        }

        if (name != null && !name.trim().isEmpty()) {
            school.setName(name);
        }
        school.setAddress(address);
        school.setPhone(phone);
        school.setEmail(email);

        School updatedSchool = schoolRepository.save(school);

        auditService.logAction(currentUser, "UPDATE_SCHOOL",
                "Updated school: " + school.getName(), "School", school.getId());

        return updatedSchool;
    }

    /**
     * Deactivate school (soft delete - ADMIN only)
     */
    public void deactivateSchool(Long id, User currentUser) {
        // Check permission
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Only ADMIN can deactivate schools");
        }

        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("School not found"));

        school.setActive(false);
        schoolRepository.save(school);

        auditService.logAction(currentUser, "DEACTIVATE_SCHOOL",
                "Deactivated school: " + school.getName(), "School", school.getId());
    }

    /**
     * Reactivate school (ADMIN only)
     */
    public void reactivateSchool(Long id, User currentUser) {
        // Check permission
        if (!currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Only ADMIN can reactivate schools");
        }

        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("School not found"));

        school.setActive(true);
        schoolRepository.save(school);

        auditService.logAction(currentUser, "REACTIVATE_SCHOOL",
                "Reactivated school: " + school.getName(), "School", school.getId());
    }

    // ========== SEARCH ==========

    /**
     * Search schools by name
     * Frontend: search box for school selection
     */
    public List<School> searchSchools(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllActiveSchools();
        }
        return schoolRepository.findByNameContainingIgnoreCase(query);
    }

    /**
     * Check if school exists by name
     */
    public boolean schoolExists(String name) {
        return schoolRepository.existsByName(name);
    }

    // ========== INITIALIZATION ==========

    /**
     * Create default schools (called on first startup)
     * Creates: School Zee, School Stad, School Dorp
     */
    public void createDefaultSchools(User adminUser) {
        String[] defaultSchools = {"School Zee", "School Stad", "School Dorp"};

        for (String name : defaultSchools) {
            if (!schoolRepository.existsByName(name)) {
                School school = new School(name);
                schoolRepository.save(school);

                auditService.logAction(adminUser, "CREATE_DEFAULT_SCHOOL",
                        "Created default school: " + name, "School", school.getId());
            }
        }
    }
}