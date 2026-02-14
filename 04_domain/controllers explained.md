# INCLUDO - Controllers Documentation

## Overview

Complete REST API with 7 controllers covering all functionality in 86 endpoints.

All controllers use:
- `@RestController` - REST API
- `@CrossOrigin` - CORS enabled
- `@PreAuthorize` - Role-based security
- `@Valid` - Request validation
- `JwtAuthenticationFilter.getCurrentUser()` - Get authenticated user

---

## API Base URL

**Development:** `http://localhost:8080/api`
**All endpoints prefixed with:** `/api`

---

## 1. AuthController

**Base Path:** `/api/auth`

**Purpose:** Authentication and login

### Endpoints

| Method | Path | Description | Auth | Permissions |
|--------|------|-------------|------|-------------|
| POST | `/login` | User login | No | Public |
| POST | `/logout` | User logout | No | Public |
| POST | `/validate` | Validate token | No | Public |
| GET | `/health` | Health check | No | Public |

**Example Login:**
```bash
POST /api/auth/login
{
  "username": "jan.janssens",
  "password": "password123"
}

Response (200):
{
  "token": "eyJhbGci...",
  "type": "Bearer",
  "userId": 42,
  "username": "jan.janssens",
  "role": "LEERKRACHT",
  "schoolId": 1,
  "schoolName": "School Zee"
}
```

---

## 2. ChildController

**Base Path:** `/api/children`

**Purpose:** Child enrollment and management

### Endpoints (18 total)

| Method | Path | Description | Permissions |
|--------|------|-------------|-------------|
| POST | `/children` | Enroll child | Modify roles |
| GET | `/children` | Get all accessible children | All |
| GET | `/children/{id}` | Get child by ID | All |
| GET | `/children/by-child-id/{childId}` | Get by C-YYYY-NNNN | All |
| GET | `/children/search?q=...` | Search children | All |
| GET | `/children/school/{schoolId}` | Get by school | All |
| GET | `/children/school-year/{year}` | Get by school year | All |
| GET | `/children/grade/{grade}` | Get by grade | All |
| GET | `/children/count` | Count accessible children | All |
| PUT | `/children/{id}` | Update child | Modify roles |
| DELETE | `/children/{id}` | Deactivate child | Modify roles |
| PATCH | `/children/{id}/reactivate` | Reactivate child | Modify roles |
| PATCH | `/children/batch/school-year` | Batch update school year | ADMIN, ZORGLEERKRACHT |
| PATCH | `/children/batch/grade` | Batch update grade | ADMIN, ZORGLEERKRACHT |

**Modify roles:** ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT

**Example Enroll:**
```bash
POST /api/children
Authorization: Bearer <token>
{
  "firstName": "Jan",
  "lastName": "Janssens",
  "dateOfBirth": "2015-05-10",
  "schoolId": 1,
  "currentGrade": "2de leerjaar",
  "schoolYear": "2024-2025"
}

Response (201):
{
  "id": 42,
  "childId": "C-2024-0042",
  "fullName": "Jan Janssens",
  "age": 9,
  "school": {
    "id": 1,
    "name": "School Zee"
  },
  "active": true
}
```

**Example Search:**
```bash
GET /api/children/search?q=jan
Authorization: Bearer <token>

Response (200):
[
  {
    "id": 42,
    "childId": "C-2024-0042",
    "fullName": "Jan Janssens",
    "schoolName": "School Zee",
    "currentGrade": "2de leerjaar"
  }
]
```

---

## 3. GoalController

**Base Path:** `/api/goals`

**Purpose:** Goal browsing, search, and custom goal creation

### Endpoints (21 total)

| Method | Path | Description | Permissions |
|--------|------|-------------|-------------|
| GET | `/goals` | Get all active goals | All |
| GET | `/goals/{doelId}` | Get goal by ID | All |
| GET | `/goals/search?...` | Advanced search (Option 3) | All |
| GET | `/goals/search/keyword?q=...` | Keyword search | All |
| GET | `/goals/domains` | Get all domains (dropdown) | All |
| GET | `/goals/domains/{domein}/subdomains` | Get subdomains (cascading) | All |
| GET | `/goals/by-domain/{domein}` | Get by domain | All |
| GET | `/goals/by-domain/{domein}/subdomains/{sub}` | By domain + subdomain | All |
| GET | `/goals/by-type/{typeDoel}` | By type | All |
| GET | `/goals/government` | Government goals only | All |
| GET | `/goals/custom` | Custom goals only | All |
| GET | `/goals/custom/my-goals` | My custom goals | All |
| GET | `/goals/count` | Count total | All |
| GET | `/goals/custom/count` | Count custom | All |
| GET | `/goals/government/count` | Count government | All |
| POST | `/goals/custom` | Create custom goal | Modify roles |
| PUT | `/goals/{doelId}` | Update custom goal | Creator or ADMIN |
| DELETE | `/goals/{doelId}` | Deactivate goal | ADMIN |
| PATCH | `/goals/{doelId}/reactivate` | Reactivate goal | ADMIN |

**Advanced Search Parameters:**
- `domein` - Filter by domain
- `subdomein` - Filter by subdomain
- `keyword` - Search in description
- `typeDoel` - "Leerdoel" or "Ontwikkelingsdoel"
- `isCustom` - true/false

**Example Search:**
```bash
GET /api/goals/search?domein=Nederlands&keyword=lezen&isCustom=false
Authorization: Bearer <token>

Response (200):
[
  {
    "doelId": "T2_NL_001",
    "doel": "De leerling kan vlot lezen",
    "domein": "Nederlands",
    "subdomein": "Lezen",
    "isCustom": false
  }
]
```

**Example Create Custom Goal:**
```bash
POST /api/goals/custom
Authorization: Bearer <token>
{
  "doel": "Extra oefening met klinkers",
  "domein": "Nederlands",
  "subdomein": "Lezen"
}

Response (201):
{
  "doelId": "BD_NL_001",
  "doel": "Extra oefening met klinkers",
  "isCustom": true,
  "createdBy": {
    "id": 5,
    "username": "jan.leerkracht"
  }
}
```

---

## 4. ChildGoalController

**Base Path:** `/api/children/{childId}/goals` and `/api/child-goals`

**Purpose:** Assign goals to children and track progress

### Endpoints (12 total)

| Method | Path | Description | Permissions |
|--------|------|-------------|-------------|
| POST | `/children/{childId}/goals` | Assign goal | Modify roles |
| POST | `/children/{childId}/goals/batch` | Assign multiple | Modify roles |
| GET | `/children/{childId}/goals` | Get child's goals | All |
| GET | `/children/{childId}/goals/with-evaluations` | With evaluations | All |
| GET | `/children/{childId}/goals/by-status/{status}` | By status | All |
| GET | `/children/{childId}/goals/upcoming` | Upcoming goals | All |
| GET | `/children/{childId}/goals/count-by-status/{status}` | Count by status | All |
| GET | `/child-goals/{id}` | Get child-goal | All |
| PUT | `/child-goals/{id}` | Update details | Modify roles |
| PATCH | `/child-goals/{id}/status` | Update status | Modify roles |
| DELETE | `/child-goals/{id}` | Discontinue goal | Modify roles |
| DELETE | `/child-goals/{id}/permanent` | Permanent delete | ADMIN |

**Example Assign Goal:**
```bash
POST /api/children/42/goals
Authorization: Bearer <token>
{
  "goalId": "T2_NL_001",
  "targetDate": "2025-06-30",
  "priority": 1,
  "notes": "Focus op vlot lezen"
}

Response (201):
{
  "id": 123,
  "goal": {
    "doelId": "T2_NL_001",
    "doel": "De leerling kan vlot lezen"
  },
  "status": "NOT_STARTED",
  "statusDisplayName": "Nog niet gestart",
  "assignedDate": "2024-02-07",
  "targetDate": "2025-06-30",
  "priority": 1,
  "evaluationCount": 0
}
```

**Example Update Status:**
```bash
PATCH /api/child-goals/123/status
Authorization: Bearer <token>
{
  "status": "IN_PROGRESS"
}

Response (200):
{
  "status": "IN_PROGRESS",
  "statusDisplayName": "Bezig"
}
```

---

## 5. EvaluationController

**Base Path:** `/api/child-goals/{childGoalId}/evaluations` and `/api/evaluations`

**Purpose:** Add and manage evaluations/assessments

### Endpoints (14 total)

| Method | Path | Description | Permissions |
|--------|------|-------------|-------------|
| POST | `/child-goals/{childGoalId}/evaluations` | Add evaluation | Modify roles |
| GET | `/child-goals/{childGoalId}/evaluations` | Get all | All |
| GET | `/child-goals/{childGoalId}/evaluations/recent` | Last 5 | All |
| GET | `/child-goals/{childGoalId}/evaluations/latest` | Most recent | All |
| GET | `/child-goals/{childGoalId}/evaluations/by-date?from=...&to=...` | By date range | All |
| GET | `/child-goals/{childGoalId}/evaluations/by-level/{level}` | By progress level | All |
| GET | `/child-goals/{childGoalId}/evaluations/count` | Count | All |
| GET | `/evaluations/{id}` | Get by ID | All |
| GET | `/evaluations/my-evaluations` | Current user's | All |
| GET | `/evaluations/my-evaluations/by-date?...` | My evals by date | All |
| GET | `/evaluations/by-type?type=...` | By type | All |
| PUT | `/evaluations/{id}` | Update | Creator or ADMIN |
| DELETE | `/evaluations/{id}` | Delete | Creator or ADMIN |

**Example Add Evaluation:**
```bash
POST /api/child-goals/123/evaluations
Authorization: Bearer <token>
{
  "comment": "Jan leest veel vlotter dan vorige maand",
  "evaluationDate": "2024-02-07",
  "progressLevel": 4,
  "evaluationType": "Formele evaluatie"
}

Response (201):
{
  "id": 456,
  "comment": "Jan leest veel vlotter dan vorige maand",
  "evaluationDate": "2024-02-07",
  "progressLevel": 4,
  "evaluationType": "Formele evaluatie",
  "evaluatedBy": {
    "id": 5,
    "username": "jan.leerkracht",
    "fullName": "Jan Leerkracht"
  }
}
```

---

## 6. UserController

**Base Path:** `/api/users`

**Purpose:** User management (ADMIN only)

### Endpoints (13 total)

| Method | Path | Description | Permissions |
|--------|------|-------------|-------------|
| POST | `/users` | Create user | ADMIN |
| GET | `/users` | Get all users | ADMIN |
| GET | `/users/{id}` | Get user | All |
| GET | `/users/me` | Get current user | All |
| GET | `/users/role/{role}` | By role | ADMIN |
| GET | `/users/school/{schoolId}` | By school | All |
| GET | `/users/no-school` | Without school | ADMIN |
| GET | `/users/check-username?username=...` | Check availability | All |
| GET | `/users/check-email?email=...` | Check availability | All |
| PUT | `/users/{id}` | Update user | ADMIN |
| PUT | `/users/{id}/password` | Change password | Self or ADMIN |
| DELETE | `/users/{id}` | Deactivate | ADMIN |
| PATCH | `/users/{id}/reactivate` | Reactivate | ADMIN |

**Example Create User:**
```bash
POST /api/users
Authorization: Bearer <token> (ADMIN)
{
  "username": "marie.zorgleerkracht",
  "email": "marie@school.be",
  "password": "password123",
  "firstName": "Marie",
  "lastName": "Peeters",
  "role": "ZORGLEERKRACHT",
  "schoolId": 1
}

Response (201):
{
  "id": 10,
  "username": "marie.zorgleerkracht",
  "email": "marie@school.be",
  "fullName": "Marie Peeters",
  "role": "ZORGLEERKRACHT",
  "school": {
    "id": 1,
    "name": "School Zee"
  },
  "active": true
}
```

---

## 7. SchoolController

**Base Path:** `/api/schools`

**Purpose:** School management (ADMIN only for mutations)

### Endpoints (10 total)

| Method | Path | Description | Permissions |
|--------|------|-------------|-------------|
| GET | `/schools` | Get all schools | All |
| GET | `/schools/summary` | Get as summaries | All |
| GET | `/schools/{id}` | Get by ID | All |
| GET | `/schools/by-name/{name}` | Get by name | All |
| GET | `/schools/search?q=...` | Search schools | All |
| GET | `/schools/check-name?name=...` | Check if exists | All |
| POST | `/schools` | Create school | ADMIN |
| PUT | `/schools/{id}` | Update school | ADMIN |
| DELETE | `/schools/{id}` | Deactivate | ADMIN |
| PATCH | `/schools/{id}/reactivate` | Reactivate | ADMIN |

**Example Get Schools (Dropdown):**
```bash
GET /api/schools/summary
Authorization: Bearer <token>

Response (200):
[
  {"id": 1, "name": "School Zee"},
  {"id": 2, "name": "School Stad"},
  {"id": 3, "name": "School Dorp"}
]
```

---

## Common Response Patterns

### Success Responses

| Code | Status | Use Case |
|------|--------|----------|
| 200 | OK | GET, PUT, PATCH successful |
| 201 | Created | POST successful |
| 204 | No Content | DELETE successful |

### Error Responses

| Code | Status | Use Case |
|------|--------|----------|
| 400 | Bad Request | Validation failed |
| 401 | Unauthorized | Not logged in |
| 403 | Forbidden | No permission |
| 404 | Not Found | Resource not found |
| 409 | Conflict | Duplicate resource |
| 422 | Unprocessable | Business rule violated |
| 500 | Server Error | Unexpected error |

**Example Error Response:**
```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 403,
  "error": "Access Denied",
  "message": "Child not in your school",
  "path": "/api/children/42"
}
```

---

## Role-Based Access Summary

### Public (No Auth)
- POST `/api/auth/login`
- POST `/api/auth/logout`
- GET `/api/auth/health`

### All Authenticated
- GET on most endpoints (view data)
- School filtering applied automatically

### Modify Data (ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT)
- POST/PUT/DELETE children
- POST/PUT/DELETE child-goals
- POST/PUT/DELETE evaluations
- POST/PUT custom goals

### ADMIN Only
- POST/PUT/DELETE users
- POST/PUT/DELETE schools
- DELETE permanent child-goals
- Import goals

### View Only (DIRECTEUR, CLB, SCHOOL)
- GET endpoints only
- No POST/PUT/DELETE permissions

---

## Testing with Postman/cURL

### 1. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 2. Save Token
Copy token from response

### 3. Use Token
```bash
curl -X GET http://localhost:8080/api/children \
  -H "Authorization: Bearer eyJhbGci..."
```

---

## Frontend Integration

### Axios Example

```javascript
// Login
const loginResponse = await axios.post('/api/auth/login', {
  username: 'jan.janssens',
  password: 'password123'
});

const token = loginResponse.data.token;
localStorage.setItem('token', token);

// Use token for requests
axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;

// Get children
const children = await axios.get('/api/children');

// Enroll child
const child = await axios.post('/api/children', {
  firstName: 'Jan',
  lastName: 'Janssens',
  schoolId: 1
});
```

---

## Complete Endpoint Count

| Controller | Endpoints | Description |
|------------|-----------|-------------|
| AuthController | 4 | Authentication |
| ChildController | 14 | Child management |
| GoalController | 19 | Goal browsing & custom goals |
| ChildGoalController | 12 | Goal assignment |
| EvaluationController | 14 | Evaluations |
| UserController | 13 | User management |
| SchoolController | 10 | School management |
| **TOTAL** | **86** | **Complete REST API** |

---
