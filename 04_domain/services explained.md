# INCLUDO - Service Layer Documentation

## Overview

Complete business logic layer for Includo with school-based access control.

**Total Services: 7**

All services handle:
- Business logic validation
- Access control (school-based)
- Audit logging
- Transaction management (@Transactional)

---

## 1. GoalService

**Purpose:** Goal management (government + custom goals) and advanced search

### Key Methods

**Advanced Search (Option 3):**
```java
advancedSearch(domein, subdomein, keyword, typeDoel, isCustom)
```
- All parameters optional (null = no filter)
- Returns matching active goals
- Frontend: dropdowns + keyword input + checkboxes

**Dropdown Support:**
```java
getAllDomains()                    // Domain dropdown
getSubdomainsForDomain(domein)     // Cascading subdomain dropdown
```

**Create Custom Goal:**
```java
createCustomGoal(doel, domein, subdomein, currentUser)
```
- Auto-generates BD_XX_001 ID
- Only LEERKRACHT, ZORGLEERKRACHT, LEERONDERSTEUNER, ADMIN
- Validates permissions
- Prevents duplicate IDs

**Filtering:**
- `getGoalsByDomain()` - Filter by domain
- `getGoalsByDomainAndSubdomain()` - Filter by both
- `getCustomGoals()` - Custom goals only
- `getGovernmentGoals()` - Government goals only

**Import:**
- `importGoals()` - Bulk import from Excel (ADMIN only)

---

## 2. AuditService

**Purpose:** GDPR compliance and action tracking

### Key Methods

**Logging:**
```java
logAction(user, actionType, description, entityType, entityId)
logChildAction(user, child, actionType, description)
```
- Automatically called by other services
- Tracks who did what and when
- No IP address tracking (privacy)

**GDPR Queries:**
```java
getUsersWhoAccessedChild(child)    // Who viewed this child
getLogsByChild(child)              // All actions on child
getLogsByDateRange(from, to)       // Actions in date range
```

**Frontend Use:**
- View audit logs (ADMIN only)
- "Who accessed this child" report
- Activity timeline

---

## 3. SchoolService

**Purpose:** School management (ADMIN only)

### Key Methods

**CRUD:**
```java
createSchool(name, address, phone, email, currentUser)
updateSchool(id, name, address, phone, email, currentUser)
getAllActiveSchools()              // Dropdown population
searchSchools(query)               // Search box
```

**Initialization:**
```java
createDefaultSchools(adminUser)
```
- Creates: School Zee, School Stad, School Dorp
- Called on first startup

**Frontend Use:**
- School management page (ADMIN)
- School dropdown when enrolling children
- School dropdown when creating users

---

## 4. ChildService ⭐ (Complex)

**Purpose:** Child enrollment and management with school-based access control

### Key Methods

**Enroll Child:**
```java
enrollChild(firstName, lastName, dateOfBirth, schoolId,
           currentGrade, schoolYear, iacReceivedDate,
           parentGuardianName, parentGuardianEmail, notes, currentUser)
```
- Auto-generates Child ID: C-2024-0001
- School auto-filled for school-restricted users
- LEERONDERSTEUNER/ADMIN can select school
- Validates permissions
- Audit logging

**Search with Access Control:**
```java
searchChildren(query, currentUser)
```
- Single search box (name OR child ID)
- School-restricted users: search their school only
- ADMIN/LEERONDERSTEUNER/CLB: search all schools
- Returns accessible children only

**Access Control Pattern:**
```java
if (currentUser.isSchoolRestricted()) {
    // Search user's school only
    return childRepository.searchGeneralAndSchool(query, user.getSchool());
} else {
    // Search all schools
    return childRepository.searchGeneral(query);
}
```

**Update Child:**
```java
updateChild(id, ..., currentUser)
updateIacDocument(id, path, currentUser)
```
- Checks school access
- Checks modify permission
- Audit logging

**Batch Operations:**
```java
batchUpdateSchoolYear(childIds, newSchoolYear, currentUser)
batchUpdateGrade(childIds, newGrade, currentUser)
```
- ADMIN and ZORGLEERKRACHT only
- Updates multiple children at once

**Soft Delete:**
```java
deactivateChild(id, currentUser)
reactivateChild(id, currentUser)
```

**Frontend Use:**
- Enrollment form
- Search bar
- Child list (filtered by school)
- Edit child form
- Batch update form
- Statistics dashboard

---

## 5. UserService

**Purpose:** User management, authentication, school assignment

### Key Methods

**Authentication:**
```java
findActiveUserByUsername(username)
validatePassword(rawPassword, encodedPassword)
updateLastLogin(userId)
```

**Create User (ADMIN only):**
```java
createUser(username, email, password, firstName, lastName,
          role, schoolId, currentUser)
```
- Validates school assignment based on role:
  - LEERKRACHT, ZORGLEERKRACHT, DIRECTEUR, SCHOOL: MUST have school
  - ADMIN, LEERONDERSTEUNER, CLB: MUST NOT have school
- Hashes password
- Checks uniqueness

**Password Management:**
```java
changePassword(userId, currentPassword, newPassword, currentUser)
resetPassword(userId, currentUser)  // ADMIN only, returns temp password
```

**Queries:**
```java
getUsersBySchool(schoolId, currentUser)
getUsersByRole(role)
getUsersWithoutSchool()  // ADMIN, LEERONDERSTEUNER, CLB
```

**Initialization:**
```java
createInitialAdmin(username, password)
```
- First user created on startup

**Frontend Use:**
- Login page
- User management page (ADMIN)
- Create user form
- Edit user form
- Password change form
- School assignment dropdown

---

## 6. ChildGoalService

**Purpose:** Assign goals to children and track progress

### Key Methods

**Assign Goal:**
```java
assignGoal(childId, goalId, targetDate, priority, notes, currentUser)
assignMultipleGoals(childId, goalIds, currentUser)
```
- Checks school access
- Prevents duplicates
- Sets assignedBy and assignedDate
- Default status: NOT_STARTED

**Update Status:**
```java
updateStatus(childGoalId, newStatus, currentUser)
```
- Auto-sets achievedDate when status = ACHIEVED
- Audit logs old → new status

**Update Details:**
```java
updateChildGoal(childGoalId, targetDate, priority, notes, currentUser)
```

**Get Goals:**
```java
getGoalsForChild(childId, currentUser)
getGoalsByStatus(childId, status, currentUser)
getUpcomingGoals(childId, currentUser)  // For reminders
getGoalsWithEvaluations(childId, currentUser)  // For reports
```

**Remove Goal:**
```java
removeGoal(childGoalId, currentUser)  // Sets status to DISCONTINUED
deleteChildGoal(childGoalId, currentUser)  // Permanent delete (ADMIN only)
```

**Statistics:**
```java
countGoalsByStatus(childId, status, currentUser)
```

**Frontend Use:**
- Goal assignment page
- Goal browser (search & select)
- Child's goals list
- Status dropdown
- Upcoming events section
- Progress statistics

---

## 7. EvaluationService

**Purpose:** Add and manage evaluations/assessments

### Key Methods

**Add Evaluation:**
```java
addEvaluation(childGoalId, comment, evaluationDate,
             progressLevel, evaluationType, currentUser)
```
- Comment required
- Progress level 1-5 (optional)
- Evaluation type (optional)
- Tracks evaluatedBy
- Audit logging

**Update/Delete:**
```java
updateEvaluation(evaluationId, ..., currentUser)
deleteEvaluation(evaluationId, currentUser)
```
- Only creator or ADMIN can edit/delete

**Get Evaluations:**
```java
getEvaluationsForChildGoal(childGoalId, currentUser)
getRecentEvaluations(childGoalId, currentUser)  // Last 5
getEvaluationsByDateRange(childGoalId, from, to, currentUser)
getLatestEvaluation(childGoalId, currentUser)
```

**By User:**
```java
getEvaluationsByUser(user)
getEvaluationsByUserAndDateRange(user, from, to)
```

**Filtering:**
```java
getEvaluationsByType(evaluationType)
getEvaluationsByProgressLevel(childGoalId, progressLevel, currentUser)
```

**Statistics:**
```java
countEvaluations(childGoalId, currentUser)
```

**Frontend Use:**
- Add evaluation form
- Evaluation history list
- Edit evaluation form
- Filter evaluations (by date, type, level)
- Latest evaluation display
- "My Evaluations" page

---

## Access Control Pattern (Used Throughout)

### School-Based Access
```java
private boolean canAccessChild(User user, Child child) {
    if (user.canAccessAllSchools()) {
        return true;  // ADMIN, LEERONDERSTEUNER, CLB
    }

    if (user.isSchoolRestricted()) {
        return child.getSchool().getId().equals(user.getSchool().getId());
    }

    return false;
}
```

### Used In:
- ChildService
- ChildGoalService
- EvaluationService

### Pattern:
1. Get entity (child, childGoal, evaluation)
2. Check `canAccessChild(currentUser, entity.getChild())`
3. If false → throw "Access denied"
4. If true → proceed

---

## Permission Checks (Used Throughout)

### Modify Data:
```java
if (!currentUser.canModifyData()) {
    throw new RuntimeException("No permission to modify");
}
```
- True for: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT

### Create Custom Goals:
```java
if (!currentUser.canCreateCustomGoals()) {
    throw new RuntimeException("No permission to create custom goals");
}
```
- True for: ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT

### ADMIN Only:
```java
if (!currentUser.getRole().name().equals("ADMIN")) {
    throw new RuntimeException("Only ADMIN can...");
}
```

---

## Audit Logging (Automatic)

### All Services Log:
- CREATE actions
- UPDATE actions
- DELETE actions
- VIEW actions (for children)
- STATUS changes

### Example:
```java
auditService.logChildAction(currentUser, child, "ENROLL_CHILD",
    "Enrolled child: " + child.getFullName() + " (ID: " + childId + ")");
```

### Action Types:
- ENROLL_CHILD, VIEW_CHILD, UPDATE_CHILD, DEACTIVATE_CHILD
- ASSIGN_GOAL, UPDATE_GOAL_STATUS, DISCONTINUE_GOAL
- ADD_EVALUATION, UPDATE_EVALUATION, DELETE_EVALUATION
- CREATE_SCHOOL, UPDATE_SCHOOL
- CREATE_USER, UPDATE_USER, CHANGE_PASSWORD
- CREATE_CUSTOM_GOAL, IMPORT_GOALS

---

## Frontend Integration Points

### 1. Enrollment Flow
```
Frontend Form → ChildService.enrollChild() → Returns Child with C-2024-0001
```

### 2. Goal Assignment Flow
```
Search Goals → GoalService.advancedSearch()
Select Goal → ChildGoalService.assignGoal()
Returns ChildGoal
```

### 3. Evaluation Flow
```
View Child → ChildGoalService.getGoalsForChild()
Select Goal → Click "Add Evaluation"
Submit Form → EvaluationService.addEvaluation()
```

### 4. Search Flow
```
Search Box → ChildService.searchChildren(query, currentUser)
Returns List<Child> (filtered by school if needed)
```

---

## Validation Examples

### Username Availability:
```java
boolean available = userService.isUsernameAvailable("newuser");
if (!available) {
    // Show error: "Username already taken"
}
```

### Duplicate Goal Assignment:
```java
// Automatically checked in assignGoal():
if (childGoalRepository.existsByChildAndGoal(child, goal)) {
    throw new RuntimeException("Goal already assigned");
}
```

### Password Strength:
```java
if (password.length() < 8) {
    throw new RuntimeException("Password must be at least 8 characters");
}
```

---

## Transaction Management

All services are annotated with `@Transactional`:
- Database changes are atomic
- Rollback on exception
- Consistent state

Example:
```java
@Service
@Transactional
public class ChildService {
    // All methods run in a transaction
}
```

---
