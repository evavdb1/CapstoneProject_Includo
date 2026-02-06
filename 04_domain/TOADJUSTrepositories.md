# INCLUDO - Repository Layer Documentation

## Overview

All Spring Data JPA repositories for Includo's data access layer.

**Total Repositories: 7**

All repositories extend `JpaRepository` for standard CRUD operations plus custom query methods.

---

## 1. GoalRepository

**Entity:** Goal  
**Primary Key:** String (doelId)

### Purpose
Manages government goals (leerdoelen, ontwikkelingsdoelen) and custom goals (BD_XX_001).

### Key Methods

**Basic Queries:**
- `findByDoelId(String)` - Find goal by ID
- `findByActiefTrue()` - All active goals
- `findByDomeinAndActiefTrue(String)` - Goals by domain
- `findByDomeinAndSubdomeinAndActiefTrue(String, String)` - Goals by domain + subdomain

**Custom Goal Queries:**
- `findByIsCustomTrueAndActiefTrue()` - Custom goals only
- `findByIsCustomFalseAndActiefTrue()` - Government goals only
- `findByCreatedByAndIsCustomTrue(User)` - Custom goals by creator
- `countByDomeinAndIsCustom(String)` - Count for BD_XX_NNN generation

**Advanced Search (Option 3):**
- `findByAdvancedSearch(domein, subdomein, keyword, typeDoel, isCustom)`
  - Filters: domain, subdomain, keyword in description, type, custom/government
  - All parameters optional (NULL = no filter)
  - Returns active goals only

**Dropdown Support:**
- `findAllUniqueDomains()` - Distinct domains for dropdown
- `findUniqueSubdomainsByDomain(String)` - Distinct subdomains for cascading dropdown

**Use Cases:**
- Browse goals by domain/subdomain
- Search goals by keyword
- Create custom goals with auto-incrementing BD_XX_NNN
- Filter government vs custom goals

---

## 2. SchoolRepository

**Entity:** School  
**Primary Key:** Long (id)

### Purpose
Manages schools in the system.

### Key Methods

**Basic Queries:**
- `findByName(String)` - Find school by name
- `findByActiveTrue()` - All active schools
- `existsByName(String)` - Check if school exists
- `findByNameContainingIgnoreCase(String)` - Search schools

**Use Cases:**
- Admin manages schools
- Assign users to schools
- Assign children to schools
- School dropdown population

**Default Schools:**
- School Zee
- School Stad
- School Dorp

---

## 3. ChildRepository

**Entity:** Child  
**Primary Key:** Long (id)

### Purpose
Manages children with IAC, includes school-based filtering for access control.

### Key Methods

**Basic Queries:**
- `findByChildId(String)` - Find by C-YYYY-NNNN
- `findByActiveTrue()` - All active children
- `findBySchoolAndActiveTrue(School)` - Children in a school
- `countByEnrollmentYear(int)` - Count for C-YYYY-NNNN generation

**Search Methods:**
- `searchByName(String)` - Search by first/last/full name (all schools)
- `searchByNameAndSchool(String, School)` - Search by name in specific school
- `searchByChildId(String)` - Search by child ID
- `searchByChildIdAndSchool(String, School)` - Search by child ID in school
- `searchGeneral(String)` - Search name OR child ID (all schools)
- `searchGeneralAndSchool(String, School)` - Search name OR child ID in school

**School-Based Filtering:**
- `findBySchool(School)` - All children in a school
- All search methods have school-specific versions

**Use Cases:**
- School-restricted users see only their school's children
- ADMIN/LEERONDERSTEUNER/CLB see all children
- General search by name or child ID
- Generate child IDs

**Access Control Pattern:**
```java
if (user.isSchoolRestricted()) {
    children = childRepository.searchGeneralAndSchool(query, user.getSchool());
} else {
    children = childRepository.searchGeneral(query);
}
```

---

## 4. UserRepository

**Entity:** User  
**Primary Key:** Long (id)

### Purpose
Manages users, authentication, and school assignments.

### Key Methods

**Authentication:**
- `findByUsername(String)` - For login
- `findByUsernameAndActiveTrue(String)` - Active users only
- `existsByUsername(String)` - Check username availability
- `existsByEmail(String)` - Check email availability

**School-Based Queries:**
- `findBySchool(School)` - Users in a school
- `findBySchoolAndActiveTrue(School)` - Active users in school
- `findBySchoolAndRole(School, UserRole)` - Users by school and role
- `findBySchoolIsNull()` - Users without school (ADMIN, LEERONDERSTEUNER, CLB)

**Role Queries:**
- `findByRole(UserRole)` - All users with a role
- `findByRoleAndActiveTrue(UserRole)` - Active users with role

**Use Cases:**
- User login
- Admin manages users
- Assign users to schools
- Find zorgleerkracht/leerkracht in a school

---

## 5. ChildGoalRepository

**Entity:** ChildGoal  
**Primary Key:** Long (id)

### Purpose
Manages child-goal assignments and tracks progress.

### Key Methods

**Basic Queries:**
- `findByChild(Child)` - All goals for a child
- `findByGoal(Goal)` - All children assigned to a goal
- `findByChildAndGoal(Child, Goal)` - Check if already assigned
- `existsByChildAndGoal(Child, Goal)` - Duplicate check

**Status Tracking:**
- `findByChildAndStatus(Child, GoalStatus)` - Filter by status
- `countByChildAndStatus(Child, GoalStatus)` - Statistics
- `findByChildAndStatusOrderByAchievedDateDesc(Child, GoalStatus)` - Achieved goals

**Upcoming Events:**
- `findUpcomingGoalsByChild(Child, fromDate, toDate)` - Goals with target dates
  - For reminders on child's page
  - Shows upcoming evaluations and due dates

**Priority & Timeline:**
- `findByChildAndPriorityOrderByPriorityAsc(Child, Integer)` - By priority
- `findByChildOrderByAssignedDateDesc(Child)` - By assigned date
- `findByChildAndAssignedDateBetween(Child, fromDate, toDate)` - Date range

**Reporting:**
- `findByChildWithEvaluations(Child)` - Goals with evaluations (eager fetch)

**Use Cases:**
- Assign goals to children
- Track goal progress
- Show upcoming target dates
- Generate reports
- Prevent duplicate assignments

---

## 6. EvaluationRepository

**Entity:** Evaluation  
**Primary Key:** Long (id)

### Purpose
Tracks progress assessments and evaluations for child-goals.

### Key Methods

**Basic Queries:**
- `findByChildGoalOrderByEvaluationDateDesc(ChildGoal)` - All evaluations for a goal
- `findByEvaluatedBy(User)` - Evaluations by a user
- `findByEvaluationType(String)` - By type (formeel, informeel, etc.)
- `countByChildGoal(ChildGoal)` - Count evaluations

**Timeline Queries:**
- `findByChildGoalAndDateBetween(ChildGoal, fromDate, toDate)` - Date range
- `findTop5ByChildGoalOrderByEvaluationDateDesc(ChildGoal)` - Recent 5
- `findLatestByChildGoal(ChildGoal)` - Most recent evaluation

**Progress Tracking:**
- `findByChildGoalAndProgressLevel(ChildGoal, Integer)` - By progress level (1-5)

**User Activity:**
- `findByUserAndDateBetween(User, fromDate, toDate)` - User's evaluations in range

**Use Cases:**
- Add evaluations to child-goals
- View evaluation history
- Track progress over time
- Generate reports with evaluations

---

## 7. AuditLogRepository

**Entity:** AuditLog  
**Primary Key:** Long (id)

### Purpose
GDPR compliance - tracks all user actions and data access.

### Key Methods

**Basic Queries:**
- `findByUserOrderByActionDateDesc(User)` - User's actions
- `findByChildOrderByActionDateDesc(Child)` - Actions on a child
- `findByActionTypeOrderByActionDateDesc(String)` - By action type

**Date Range Queries:**
- `findByDateRange(fromDate, toDate)` - All actions in range
- `findByUserAndDateRange(User, fromDate, toDate)` - User's actions in range
- `findByChildAndDateRange(Child, fromDate, toDate)` - Child's audit trail

**GDPR Compliance:**
- `findUsersWhoAccessedChild(Child)` - Who accessed a child (right to know)
- `countByChild(Child)` - How many times child was accessed
- `countByUser(User)` - User activity count

**Monitoring:**
- `findTop100ByOrderByActionDateDesc()` - Recent activity
- `findByUserRoleOrderByActionDateDesc(String)` - Activity by role

**Entity Tracking:**
- `findByEntityTypeAndEntityIdOrderByActionDateDesc(String, Long)` - Track specific entity

**Use Cases:**
- GDPR compliance (who accessed what)
- Security monitoring
- User activity tracking
- Audit reports for admin

**Action Types:**
- VIEW, CREATE, UPDATE, DELETE
- ASSIGN_GOAL, EVALUATE, GENERATE_REPORT
- LOGIN, LOGOUT
- etc.

---

## Repository Design Patterns

### 1. School-Based Access Control

**Pattern:**
```java
// Service layer checks user's school
if (user.isSchoolRestricted()) {
    // Use school-specific query
    children = childRepository.findBySchoolAndActiveTrue(user.getSchool());
} else {
    // User can access all schools
    children = childRepository.findByActiveTrue();
}
```

**Applies to:**
- ChildRepository (search methods)
- UserRepository (find users in school)

### 2. Soft Delete Pattern

**Pattern:**
- Never delete records
- Set `active = false` instead
- Always filter by `active = true` in queries

**Applies to:**
- Goal (actief field)
- Child (active field)
- User (active field)
- School (active field)

### 3. Audit Everything

**Pattern:**
```java
// After any data modification
auditLogRepository.save(new AuditLog(
    currentUser,
    child,
    "CREATE",
    "Enrolled new child"
));
```

**Applies to:**
- All create/update/delete operations
- All view operations on sensitive data (children)

### 4. Advanced Search

**Pattern:**
```java
// Optional parameters in @Query
@Query("WHERE (:param IS NULL OR field = :param)")
```

**Applies to:**
- GoalRepository.findByAdvancedSearch()
- Allows flexible filtering without multiple methods

---

## Query Performance Considerations

### Indexes Required

**Goal entity:**
- `domein` (frequent filtering)
- `subdomein` (cascading dropdown)
- `actief` (always filtered)
- `is_custom` (filtered often)

**Child entity:**
- `child_id` (unique, frequent lookup)
- `school_id` (FK, school-based filtering)
- `active` (always filtered)

**User entity:**
- `username` (authentication - unique)
- `email` (unique)
- `school_id` (FK)

**ChildGoal entity:**
- `child_id` (FK, frequent join)
- `goal_id` (FK, frequent join)
- `status` (frequent filtering)
- `target_date` (for upcoming events query)

**Evaluation entity:**
- `child_goal_id` (FK, frequent join)
- `evaluation_date` (sorting, filtering)

**AuditLog entity:**
- `user_id` (FK, frequent queries)
- `child_id` (FK, GDPR queries)
- `action_date` (sorting, filtering)
- `action_type` (filtering)

**School entity:**
- `name` (unique, searches)

---

## Testing Checklist

### GoalRepository
- [ ] Advanced search with all filters
- [ ] Advanced search with NULL filters
- [ ] Count custom goals for domain
- [ ] Find unique domains/subdomains

### ChildRepository
- [ ] Search with school restriction
- [ ] Search without school restriction
- [ ] Count by enrollment year
- [ ] General search (name + ID)

### ChildGoalRepository
- [ ] Find upcoming goals for reminders
- [ ] Prevent duplicate assignments
- [ ] Count by status
- [ ] Find with evaluations (eager fetch)

### AuditLogRepository
- [ ] Find users who accessed child (GDPR)
- [ ] Date range queries
- [ ] Recent activity

### All Repositories
- [ ] Soft delete (active filter)
- [ ] Pagination for large results
- [ ] Proper null handling

---

## Next Steps

After repositories, we build:

1. **Service Layer** - Business logic
2. **DTO Layer** - Data transfer objects
3. **Controller Layer** - REST endpoints
4. **Security Layer** - JWT, role-based access

Repositories are complete and ready for service layer! ✅
