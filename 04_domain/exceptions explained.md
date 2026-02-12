# INCLUDO - Exception Handling Documentation

## Overview

Complete exception handling system with 8 custom exceptions and global handler.

**All exceptions return consistent JSON error responses.**

---

## Custom Exceptions (8)

### 1. UnauthorizedException (401)
**When:** User not authenticated
**Examples:**
- Invalid username/password
- Missing JWT token
- Expired JWT token

**Usage:**
```java
throw new UnauthorizedException("Invalid credentials");
```

**Response:**
```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid credentials",
  "path": "/api/auth/login"
}
```

---

### 2. AccessDeniedException (403)
**When:** User authenticated but lacks permission
**Examples:**
- School-restricted user accessing child from another school
- DIRECTEUR trying to modify data
- Non-ADMIN trying to create users

**Usage:**
```java
throw new AccessDeniedException("Child not in your school");
throw new AccessDeniedException("Child", "Not in your school");
```

**Response:**
```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 403,
  "error": "Access Denied",
  "message": "Access denied to Child: Not in your school",
  "path": "/api/children/123"
}
```

---

### 3. ValidationException (400)
**When:** Request validation fails
**Examples:**
- Missing required fields
- Invalid email format
- Password too short
- Invalid progress level (must be 1-5)

**Usage:**
```java
// Single field
throw new ValidationException("email", "Email is required");

// Multiple fields
Map<String, String> errors = new HashMap<>();
errors.put("firstName", "First name is required");
errors.put("email", "Invalid email format");
throw new ValidationException(errors);
```

**Response:**
```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid input data",
  "path": "/api/users",
  "validationErrors": {
    "firstName": "First name is required",
    "email": "Invalid email format"
  }
}
```

---

### 4. ResourceNotFoundException (404)
**When:** Requested resource doesn't exist
**Examples:**
- Child not found
- Goal not found
- User not found
- School not found

**Usage:**
```java
throw new ResourceNotFoundException("Child", "id", childId);
throw new ResourceNotFoundException("Goal not found: " + goalId);
```

**Response:**
```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 404,
  "error": "Resource Not Found",
  "message": "Child not found with id: '123'",
  "path": "/api/children/123"
}
```

---

### 5. DuplicateResourceException (409)
**When:** Trying to create duplicate resource
**Examples:**
- Username already exists
- Email already exists
- Goal already assigned to child
- Child ID already exists

**Usage:**
```java
throw new DuplicateResourceException("User", "username", username);
throw new DuplicateResourceException("Goal already assigned to this child");
```

**Response:**
```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 409,
  "error": "Resource Already Exists",
  "message": "User already exists with username: 'johndoe'",
  "path": "/api/users"
}
```

---

### 6. FileUploadException (413/415)
**When:** File upload fails
**Examples:**
- File too large (>10MB)
- Wrong file type (not PDF)
- File corrupted

**Usage:**
```java
// File too large
throw new FileUploadException(fileName, fileSize, maxSize);

// Wrong type
throw new FileUploadException(fileName, "Only PDF files allowed");
```

**Response (413):**
```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 413,
  "error": "File Too Large",
  "message": "File 'iac.pdf' too large: 15728640 bytes (max: 10485760 bytes)",
  "path": "/api/children/123/iac-document"
}
```

**Response (415):**
```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 415,
  "error": "File Upload Failed",
  "message": "File upload failed for 'doc.txt': Only PDF files allowed",
  "path": "/api/children/123/iac-document"
}
```

---

### 7. BusinessRuleException (422)
**When:** Business rule violated
**Examples:**
- Cannot assign inactive goal
- Cannot deactivate yourself
- School required for LEERKRACHT role
- Cannot update government goals

**Usage:**
```java
throw new BusinessRuleException("Cannot assign inactive goal");
throw new BusinessRuleException("School assignment", "Required for LEERKRACHT");
```

**Response:**
```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 422,
  "error": "Business Rule Violation",
  "message": "Business rule violated: School assignment (Required for LEERKRACHT)",
  "path": "/api/users"
}
```

---

### 8. DataImportException (500)
**When:** Excel/data import fails
**Examples:**
- Invalid Excel format
- Missing required columns
- Database constraint violation during import
- Parsing error

**Usage:**
```java
throw new DataImportException("leerdoelen.ods", "Invalid file format");
throw new DataImportException("leerdoelen.ods", 42, "Missing domain value");
```

**Response:**
```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 500,
  "error": "Data Import Failed",
  "message": "Import failed for 'leerdoelen.ods' at row 42: Missing domain value",
  "path": "/api/goals/import"
}
```

---

## GlobalExceptionHandler

**Location:** `org.evavdb1.includo.exception.GlobalExceptionHandler`

**Annotation:** `@RestControllerAdvice`

**What it does:**
- Catches ALL exceptions thrown by controllers/services
- Converts exceptions to consistent JSON responses
- Logs errors
- Returns appropriate HTTP status codes

### HTTP Status Codes Handled

| Code | Status | Exception | Use Case |
|------|--------|-----------|----------|
| 400 | Bad Request | ValidationException | Invalid input data |
| 401 | Unauthorized | UnauthorizedException | Not logged in |
| 403 | Forbidden | AccessDeniedException | No permission |
| 404 | Not Found | ResourceNotFoundException | Resource doesn't exist |
| 409 | Conflict | DuplicateResourceException | Already exists |
| 413 | Payload Too Large | FileUploadException | File >10MB |
| 415 | Unsupported Media Type | FileUploadException | Wrong file type |
| 422 | Unprocessable Entity | BusinessRuleException | Business rule violated |
| 500 | Internal Server Error | DataImportException, RuntimeException | Server error |

---

## Error Response Structure

**All errors return this consistent format:**

```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 400,
  "error": "Error Type",
  "message": "Detailed error message",
  "path": "/api/endpoint",
  "validationErrors": {  // Only for validation errors
    "field1": "error message",
    "field2": "error message"
  }
}
```

---

## Usage in Services

### Replace RuntimeException with Custom Exceptions

**Before (generic):**
```java
throw new RuntimeException("Child not found");
throw new RuntimeException("Access denied");
```

**After (specific):**
```java
throw new ResourceNotFoundException("Child", "id", childId);
throw new AccessDeniedException("Child not in your school");
```

### Example in ChildService

```java
public Child getChildById(Long id, User currentUser) {
    Child child = childRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Child", "id", id));

    if (!canAccessChild(currentUser, child)) {
        throw new AccessDeniedException("Child", "Not in your school");
    }

    return child;
}
```

### Example in UserService

```java
public User createUser(...) {
    if (userRepository.existsByUsername(username)) {
        throw new DuplicateResourceException("User", "username", username);
    }

    if (firstName == null || firstName.trim().isEmpty()) {
        throw new ValidationException("firstName", "First name is required");
    }

    // ... create user
}
```

---

## Frontend Integration

### Axios Error Handling

```javascript
try {
  const response = await axios.post('/api/children', childData);
} catch (error) {
  if (error.response) {
    const { status, data } = error.response;
    
    switch(status) {
      case 400:
        // Show validation errors
        showValidationErrors(data.validationErrors);
        break;
      case 401:
        // Redirect to login
        redirectToLogin();
        break;
      case 403:
        // Show access denied message
        showError(data.message);
        break;
      case 404:
        // Show not found message
        showError(data.message);
        break;
      case 409:
        // Show duplicate message
        showError(data.message);
        break;
      default:
        // Show generic error
        showError("An error occurred");
    }
  }
}
```

---

## Benefits

1. **Consistent API** - All errors have same structure
2. **Clear Messages** - Frontend knows exactly what went wrong
3. **Proper HTTP Codes** - RESTful best practices
4. **Easy Debugging** - Timestamp and path included
5. **Validation Details** - Field-level error messages
6. **Professional** - Industry-standard error handling

---

## Testing Examples

### Test 404
```
GET /api/children/999
→ 404 Resource Not Found
```

### Test 403
```
POST /api/children/123/goals (as DIRECTEUR)
→ 403 Access Denied: "User does not have permission to modify data"
```

### Test 409
```
POST /api/users {"username": "admin"}
→ 409 Conflict: "User already exists with username: 'admin'"
```

### Test 400
```
POST /api/children {"firstName": ""}
→ 400 Bad Request with validationErrors
```

---

## Next Steps

**Update Services:**
Replace all `RuntimeException` with specific custom exceptions:
- ChildService
- UserService
- GoalService
- ChildGoalService
- EvaluationService
- SchoolService

**Add @Valid Annotations:**
In DTOs for automatic validation (when we create DTOs next)

**Complete! ✅**