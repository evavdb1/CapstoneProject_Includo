package org.evavdb1.includo.services;

import org.evavdb1.includo.entities.Child;
import org.evavdb1.includo.entities.School;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.entities.UserRole;
import org.evavdb1.includo.exceptions.AccessDeniedException;
import org.evavdb1.includo.exceptions.ValidationException;
import org.evavdb1.includo.repositories.ChildRepository;
import org.evavdb1.includo.repositories.SchoolRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ChildService
 * Tests school-based access control and child management
 */

@ExtendWith(MockitoExtension.class)
class ChildServiceTest {

    @Mock(lenient = true)
    private ChildRepository childRepository;

    @Mock(lenient = true)
    private SchoolRepository schoolRepository;

    @Mock(lenient = true)
    private AuditService auditService;

    @InjectMocks
    private ChildService childService;

    private User adminUser;
    private User schoolRestrictedUser;
    private School school1;
    private School school2;
    private Child child;

    @BeforeEach
    void setUp() {
        school1 = new School("School Zee");
        school1.setId(1L);

        school2 = new School("School Stad");
        school2.setId(2L);

        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setUsername("admin");
        adminUser.setRole(UserRole.ADMIN);
        adminUser.setSchool(null);

        schoolRestrictedUser = new User();
        schoolRestrictedUser.setId(2L);
        schoolRestrictedUser.setUsername("teacher");
        schoolRestrictedUser.setRole(UserRole.LEERKRACHT);
        schoolRestrictedUser.setSchool(school1);

        child = new Child();
        child.setId(1L);
        child.setChildId("C-2024-0001");
        child.setFirstName("Jan");
        child.setLastName("Janssens");
        child.setSchool(school1);
        child.setActive(true);
    }

    @Test
    void enrollChild_WithValidData_ShouldCreateChild() {
        when(schoolRepository.findById(1L)).thenReturn(Optional.of(school1));
        when(childRepository.save(any(Child.class))).thenAnswer(i -> i.getArgument(0));


        Child result = childService.enrollChild(
                "Jan", "Janssens", LocalDate.of(2015, 5, 10),
                1L, "2de leerjaar", "2024-2025",
                null, null, null, null, schoolRestrictedUser
        );

        assertNotNull(result);
        assertEquals("Jan", result.getFirstName());
        assertEquals("Janssens", result.getLastName());
        assertEquals(school1, result.getSchool());
        verify(childRepository).save(any(Child.class));
        verify(auditService).logChildAction(any(), any(), eq("ENROLL_CHILD"), anyString());
    }

    @Test
    void enrollChild_WithoutFirstName_ShouldThrowValidationException() {
        assertThrows(ValidationException.class, () ->
                childService.enrollChild(
                        null, "Janssens", LocalDate.of(2015, 5, 10),
                        1L, "2de leerjaar", "2024-2025",
                        null, null, null, null, schoolRestrictedUser
                )
        );
    }

    @Test
    void getChildById_AdminUser_CanAccessAnySchool() {
        when(childRepository.findById(1L)).thenReturn(Optional.of(child));

        Optional<Child> result = childService.getChildById(1L, adminUser);

        assertTrue(result.isPresent());
        assertEquals(child, result.get());
    }

    @Test
    void getChildById_SchoolRestrictedUser_CanAccessOwnSchool() {
        when(childRepository.findById(1L)).thenReturn(Optional.of(child));

        Optional<Child> result = childService.getChildById(1L, schoolRestrictedUser);

        assertTrue(result.isPresent());
        assertEquals(child, result.get());
    }

    @Test
    void getChildById_SchoolRestrictedUser_CannotAccessOtherSchool() {
        child.setSchool(school2);
        when(childRepository.findById(1L)).thenReturn(Optional.of(child));

        assertThrows(AccessDeniedException.class, () ->
                childService.getChildById(1L, schoolRestrictedUser)
        );
    }

    @Test
    void canAccessChild_AdminUser_AlwaysReturnsTrue() {
        boolean result = childService.canAccessChild(adminUser, child);

        assertTrue(result);
    }

    @Test
    void canAccessChild_SameSchool_ReturnsTrue() {
        boolean result = childService.canAccessChild(schoolRestrictedUser, child);


        assertTrue(result);
    }

    @Test
    void canAccessChild_DifferentSchool_ReturnsFalse() {
        child.setSchool(school2);

        boolean result = childService.canAccessChild(schoolRestrictedUser, child);

        assertFalse(result);
    }
}