# INCLUDO - Mapper Layer Documentation

## Overview

Complete set of mappers to convert between Entities and DTOs.

**Total Mappers: 7 files**

All mappers are **static utility classes** except ChildGoalMapper (needs repository injection).

---

## Mappers Created

### 1. ChildMapper (Static)

**Purpose:** Child entity ↔ DTO conversions

**Methods:**
- `toResponse(Child)` → `ChildResponse`
    - Full child details for individual view
    - Includes nested SchoolSummaryDTO
    - Calculates age from date of birth

- `toSummary(Child)` → `ChildSummaryDTO`
    - Minimal info for lists/search results
    - Includes school name as String

**Computed Fields:**
- `age` - Calculated using `Period.between(dateOfBirth, today)`
- `fullName` - From entity's `getFullName()`

---

### 2. UserMapper (Static)

**Purpose:** User entity ↔ DTO conversions

**Methods:**
- `toResponse(User)` → `UserResponse`
    - Full user details (no password!)
    - Includes nested SchoolSummaryDTO
    - Includes role display name

- `toSummary(User)` → `UserSummaryDTO`
    - Minimal info for dropdowns/nested

**Security:**
- **Never** includes password field
- Password is completely excluded from all DTOs

---

### 3. SchoolMapper (Static)

**Purpose:** School entity ↔ DTO conversions

**Methods:**
- `toResponse(School)` → `SchoolResponse`
    - Full school details

- `toSummary(School)` → `SchoolSummaryDTO`
    - Just id and name for nested use

---

### 4. GoalMapper (Static)

**Purpose:** Goal entity ↔ DTO conversions

**Methods:**
- `toResponse(Goal)` → `GoalResponse`
    - Full goal details
    - Includes createdBy (UserSummaryDTO) for custom goals

- `toSummary(Goal)` → `GoalSummaryDTO`
    - Essential goal info for nested use in ChildGoal

**Custom Goals:**
- If `isCustom = true` and `createdBy != null`, includes creator info

---

### 5. ChildGoalMapper (@Component)

**Purpose:** ChildGoal entity ↔ DTO conversions

**Special:** Uses `@Component` because it needs `EvaluationRepository`

**Methods:**
- `toResponse(ChildGoal)` → `ChildGoalResponse`
    - Includes nested GoalSummaryDTO
    - Includes status display name (Dutch)
    - Includes assignedBy (UserSummaryDTO)
    - **Counts evaluations** for this child-goal

**Computed Fields:**
- `statusDisplayName` - Dutch name from `GoalStatus.getDutchName()`
- `evaluationCount` - Queries repository to count

**Why @Component:**
- Needs to inject `EvaluationRepository` to count evaluations
- Other mappers are static and don't need dependencies

---

### 6. EvaluationMapper (Static)

**Purpose:** Evaluation entity ↔ DTO conversions

**Methods:**
- `toResponse(Evaluation)` → `EvaluationResponse`
    - Full evaluation details
    - Includes evaluatedBy (UserSummaryDTO)

---

### 7. AuthMapper (Static)

**Purpose:** Build authentication responses

**Methods:**
- `toAuthResponse(String token, User)` → `AuthResponse`
    - Combines JWT token + user info
    - Includes school id/name if applicable
    - Used after successful login

**Usage:**
```java
String token = jwtUtil.generateToken(user);
AuthResponse response = AuthMapper.toAuthResponse(token, user);
return ResponseEntity.ok(response);
```

---

## Usage Patterns

### In Controllers

**Example 1: Get Child**
```java
@GetMapping("/{id}")
public ResponseEntity<ChildResponse> getChild(@PathVariable Long id) {
    Child child = childService.getChildById(id, currentUser);
    ChildResponse response = ChildMapper.toResponse(child);
    return ResponseEntity.ok(response);
}
```

**Example 2: Search Children**
```java
@GetMapping("/search")
public ResponseEntity<List<ChildSummaryDTO>> searchChildren(@RequestParam String q) {
    List<Child> children = childService.searchChildren(q, currentUser);
    List<ChildSummaryDTO> summaries = children.stream()
        .map(ChildMapper::toSummary)
        .toList();
    return ResponseEntity.ok(summaries);
}
```

**Example 3: Login**
```java
@PostMapping("/login")
public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
    User user = userService.validateCredentials(request.getUsername(), request.getPassword());
    String token = jwtUtil.generateToken(user);
    AuthResponse response = AuthMapper.toAuthResponse(token, user);
    return ResponseEntity.ok(response);
}
```

**Example 4: Get Child's Goals (with ChildGoalMapper as @Component)**
```java
@Autowired
private ChildGoalMapper childGoalMapper;

@GetMapping("/{childId}/goals")
public ResponseEntity<List<ChildGoalResponse>> getChildGoals(@PathVariable Long childId) {
    List<ChildGoal> childGoals = childGoalService.getGoalsForChild(childId, currentUser);
    List<ChildGoalResponse> responses = childGoals.stream()
        .map(childGoalMapper::toResponse)  // Instance method
        .toList();
    return ResponseEntity.ok(responses);
}
```

---

## Nested DTO Pattern

### How It Works

**Entity Graph:**
```
Child → School → Users
     → ChildGoals → Goal → User (createdBy)
                  → Evaluations → User (evaluatedBy)
```

**DTO Graph:**
```
ChildResponse → SchoolSummaryDTO (just id/name)
             → (ChildGoals loaded separately)

ChildGoalResponse → GoalSummaryDTO (essential fields)
                  → UserSummaryDTO (assignedBy)
                  → evaluationCount (computed)
```

**Why Summary DTOs:**
- Prevent circular references
- Reduce payload size
- Only include what's needed

---

## Static vs Component

### Static Mappers (6)
**Classes:**
- ChildMapper
- UserMapper
- SchoolMapper
- GoalMapper
- EvaluationMapper
- AuthMapper

**Usage:**
```java
ChildResponse response = ChildMapper.toResponse(child);
```

**Advantages:**
- No dependency injection needed
- Lightweight
- Easy to use

### Component Mapper (1)
**Class:**
- ChildGoalMapper

**Usage:**
```java
@Autowired
private ChildGoalMapper childGoalMapper;

ChildGoalResponse response = childGoalMapper.toResponse(childGoal);
```

**Why @Component:**
- Needs `EvaluationRepository` to count evaluations
- Can't be static with dependencies

---

## Null Safety

All mappers check for null:

```java
public static ChildResponse toResponse(Child child) {
    if (child == null) {
        return null;
    }
    // ... mapping
}
```

**Nested null checks:**
```java
if (child.getSchool() != null) {
    response.setSchool(new SchoolSummaryDTO(...));
}
```

---

## Computed Fields Reference

| Entity | Field | Computation |
|--------|-------|-------------|
| Child | age | `Period.between(dateOfBirth, today).getYears()` |
| Child | fullName | From entity method |
| User | fullName | From entity method |
| User | roleDisplayName | `role.getDisplayName()` |
| ChildGoal | statusDisplayName | `status.getDutchName()` |
| ChildGoal | evaluationCount | `evaluationRepository.countByChildGoal(childGoal)` |

---

## Stream API Usage

**Convert List:**
```java
List<Child> children = childService.search(query);
List<ChildSummaryDTO> dtos = children.stream()
    .map(ChildMapper::toSummary)
    .toList();
```

**Filter and Convert:**
```java
List<ChildResponse> activeChildren = children.stream()
    .filter(Child::getActive)
    .map(ChildMapper::toResponse)
    .toList();
```

---

## Example Complete Flow

### User Enrolls Child

**1. Request arrives:**
```json
POST /api/children
{
  "firstName": "Jan",
  "lastName": "Janssens",
  "schoolId": 1
}
```

**2. Controller receives CreateChildRequest:**
```java
@PostMapping
public ResponseEntity<ChildResponse> enrollChild(
    @Valid @RequestBody CreateChildRequest request) {
```

**3. Service creates Child entity:**
```java
Child child = childService.enrollChild(
    request.getFirstName(),
    request.getLastName(),
    ...
);
```

**4. Mapper converts to ChildResponse:**
```java
ChildResponse response = ChildMapper.toResponse(child);
```

**5. Response sent:**
```json
{
  "id": 42,
  "childId": "C-2024-0042",
  "fullName": "Jan Janssens",
  "age": 9,
  "school": {
    "id": 1,
    "name": "School Zee"
  }
}
```

---

## Benefits

 **Separation of Concerns** - Entities ≠ DTOs
 **Security** - Never expose passwords
 **Flexibility** - Change entities without breaking API
 **Clean Code** - Centralized conversion logic
 **Type Safety** - Compile-time checking
 **Null Safety** - Proper null handling
 **Performance** - Summary DTOs reduce payload

---

## Testing Mappers

**Example Unit Test:**
```java
@Test
void shouldMapChildToResponse() {
    // Given
    School school = new School("School Zee");
    school.setId(1L);
    
    Child child = new Child();
    child.setId(42L);
    child.setChildId("C-2024-0042");
    child.setFirstName("Jan");
    child.setLastName("Janssens");
    child.setDateOfBirth(LocalDate.of(2015, 5, 10));
    child.setSchool(school);
    
    // When
    ChildResponse response = ChildMapper.toResponse(child);
    
    // Then
    assertEquals(42L, response.getId());
    assertEquals("C-2024-0042", response.getChildId());
    assertEquals("Jan Janssens", response.getFullName());
    assertEquals(9, response.getAge());  // Computed
    assertEquals("School Zee", response.getSchool().getName());
}
```

---
