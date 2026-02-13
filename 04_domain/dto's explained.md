# INCLUDO - DTO Layer Complete 

## Overview

Complete set of Data Transfer Objects for clean API communication.

**Total DTOs: 24 files**
- **Request DTOs:** 13 files (what frontend sends)
- **Response DTOs:** 11 files (what frontend receives)

---

## Request DTOs (13 files)

### Authentication
1. **LoginRequest** - User login
    - username, password
    - Validations: @NotBlank

### Child Management
2. **CreateChildRequest** - Enroll new child
    - firstName, lastName, dateOfBirth, schoolId, currentGrade, schoolYear
    - iacReceivedDate, parentGuardianName, parentGuardianEmail, notes
    - Validations: @NotBlank, @Email

3. **UpdateChildRequest** - Update child info
    - All fields optional
    - Validations: @Email

### User Management
4. **CreateUserRequest** - Create user (ADMIN)
    - username, email, password, firstName, lastName, role, schoolId
    - Validations: @NotBlank, @Email, @Size, @NotNull

5. **UpdateUserRequest** - Update user (ADMIN)
    - All fields optional
    - Validations: @Email

6. **ChangePasswordRequest** - Change password
    - currentPassword, newPassword
    - Validations: @NotBlank, @Size

### School Management
7. **CreateSchoolRequest** - Create school (ADMIN)
    - name, address, phone, email
    - Validations: @NotBlank, @Email

8. **UpdateSchoolRequest** - Update school (ADMIN)
    - All fields optional
    - Validations: @Email

### Goal Management
9. **CreateCustomGoalRequest** - Create custom goal (BD_XX_001)
    - doel, domein, subdomein
    - Validations: @NotBlank

10. **AssignGoalRequest** - Assign goal to child
    - goalId, targetDate, priority, notes
    - Validations: @NotBlank, @Min, @Max

11. **UpdateChildGoalRequest** - Update child-goal
    - status, targetDate, priority, notes
    - Validations: @Min, @Max

### Evaluation Management
12. **AddEvaluationRequest** - Add evaluation
    - comment, evaluationDate, progressLevel, evaluationType
    - Validations: @NotBlank, @Min, @Max

13. **UpdateEvaluationRequest** - Update evaluation
    - All fields optional
    - Validations: @Min, @Max

---

## Response DTOs (11 files)

### Authentication
1. **AuthResponse** - Login response
    - token, type, userId, username, email, firstName, lastName
    - role, schoolId, schoolName
    - Contains JWT token + user info

### Child
2. **ChildResponse** - Full child details
    - id, childId, firstName, lastName, fullName, dateOfBirth, age
    - school (SchoolSummaryDTO), enrollmentDate, currentGrade, schoolYear
    - iacReceivedDate, iacDocumentPath, parentGuardianName, parentGuardianEmail
    - notes, active

3. **ChildSummaryDTO** - Child in lists/search
    - id, childId, fullName, dateOfBirth, age
    - schoolName, currentGrade, schoolYear

### User
4. **UserResponse** - Full user details (without password)
    - id, username, email, firstName, lastName, fullName
    - role, roleDisplayName, school (SchoolSummaryDTO)
    - active, lastLogin

5. **UserSummaryDTO** - User in dropdowns
    - id, username, fullName, role

### School
6. **SchoolResponse** - Full school details
    - id, name, address, phone, email, active

7. **SchoolSummaryDTO** - School in nested responses
    - id, name

### Goal
8. **GoalResponse** - Full goal details
    - doelId, titel, doel, domein, subdomein, typeDoel
    - onderwijsniveau, type, bron, actief, isCustom
    - createdBy (UserSummaryDTO for custom goals)

9. **GoalSummaryDTO** - Goal in nested responses
    - doelId, titel, doel, domein, subdomein, isCustom

### ChildGoal
10. **ChildGoalResponse** - Child-goal assignment
    - id, goal (GoalSummaryDTO), status, statusDisplayName
    - assignedDate, targetDate, achievedDate
    - notes, priority, assignedBy (UserSummaryDTO)
    - evaluationCount

### Evaluation
11. **EvaluationResponse** - Evaluation details
    - id, comment, evaluationDate, progressLevel
    - evaluationType, evaluatedBy (UserSummaryDTO)

---

## DTO Structure Pattern

### Request DTOs
```
dto/request/
├── LoginRequest.java
├── CreateChildRequest.java
├── UpdateChildRequest.java
├── CreateUserRequest.java
├── UpdateUserRequest.java
├── ChangePasswordRequest.java
├── CreateSchoolRequest.java
├── UpdateSchoolRequest.java
├── CreateCustomGoalRequest.java
├── AssignGoalRequest.java
├── UpdateChildGoalRequest.java
├── AddEvaluationRequest.java
└── UpdateEvaluationRequest.java
```

### Response DTOs
```
dto/response/
├── AuthResponse.java
├── ChildResponse.java
├── ChildSummaryDTO.java
├── UserResponse.java
├── UserSummaryDTO.java
├── SchoolResponse.java
├── SchoolSummaryDTO.java
├── GoalResponse.java
├── GoalSummaryDTO.java
├── ChildGoalResponse.java
└── EvaluationResponse.java
```

---

## Validation Annotations Used

| Annotation | Purpose | Example |
|------------|---------|---------|
| @NotBlank | Field cannot be null or empty | username, firstName |
| @NotNull | Field cannot be null | role |
| @Email | Must be valid email format | email |
| @Size | String length constraints | password (min=6) |
| @Min | Minimum numeric value | priority (min=1) |
| @Max | Maximum numeric value | priority (max=3) |

These trigger automatic validation when used with `@Valid` in controllers!

---

## Usage in Controllers

### Example: Create Child Endpoint

**Request:**
```json
POST /api/children
{
  "firstName": "Jan",
  "lastName": "Janssens",
  "dateOfBirth": "2015-05-10",
  "schoolId": 1,
  "currentGrade": "2de leerjaar",
  "schoolYear": "2024-2025"
}
```

**Controller:**
```java
@PostMapping
public ResponseEntity<ChildResponse> createChild(
    @Valid @RequestBody CreateChildRequest request,
    @AuthenticationPrincipal User currentUser) {
    
    Child child = childService.enrollChild(...);
    ChildResponse response = childMapper.toResponse(child);
    return ResponseEntity.ok(response);
}
```

**Response:**
```json
{
  "id": 42,
  "childId": "C-2024-0042",
  "firstName": "Jan",
  "lastName": "Janssens",
  "fullName": "Jan Janssens",
  "dateOfBirth": "2015-05-10",
  "age": 9,
  "school": {
    "id": 1,
    "name": "School Zee"
  },
  "enrollmentDate": "2024-02-07",
  "currentGrade": "2de leerjaar",
  "schoolYear": "2024-2025",
  "active": true
}
```

---

## DTO Design Principles

### 1. Separation of Concerns
- **Request DTOs** = Input validation
- **Response DTOs** = Output formatting
- Never expose entities directly to frontend

### 2. Hide Sensitive Data
- `UserResponse` never includes password
- `ChildResponse` doesn't expose internal IDs unnecessarily

### 3. Nested DTOs
- Use summary DTOs for nested objects
- Example: `ChildResponse` contains `SchoolSummaryDTO` (not full School)
- Prevents circular references and reduces payload size

### 4. Computed Fields
- `fullName` = firstName + lastName
- `age` = calculated from dateOfBirth
- `statusDisplayName` = Dutch translation of enum

### 5. Optional vs Required
- Create requests: Use @NotBlank for required fields
- Update requests: All fields optional (only update what's sent)

---

## Summary vs Full DTOs

### When to use Summary:
- Lists (search results)
- Dropdowns (select user, select school)
- Nested in other responses

### When to use Full:
- Individual resource view
- After create/update operations
- Detailed information needed

**Example:**
```
GET /api/children          → List<ChildSummaryDTO>
GET /api/children/42       → ChildResponse
POST /api/children         → ChildResponse
```

---

## Validation Error Response

When validation fails (e.g., missing required field):

**Request:**
```json
POST /api/children
{
  "lastName": "Janssens"
  // firstName missing!
}
```

**Response (400 Bad Request):**
```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid input data",
  "path": "/api/children",
  "validationErrors": {
    "firstName": "First name is required"
  }
}
```

This is handled automatically by GlobalExceptionHandler!

---

## Benefits of This DTO Layer

**Clean API** - Consistent request/response structure
**Validation** - Automatic with @Valid annotations
**Security** - Never expose passwords or sensitive data
**Flexibility** - Can change entities without breaking API
**Documentation** - Self-documenting with field names
**Type Safety** - Frontend knows exact structure
**Performance** - Summary DTOs reduce payload size

