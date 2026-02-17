# INCLUDO - IAC Tracking System

**Individueel Aangepast Curriculum (IAC) tracking system voor leerlingen van Vlaamse lagere scholen**

Complete Spring Boot REST API for managing children, goals, evaluations, and progress tracking with multi-school support and role-based access control.

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [API Documentation](#api-documentation)
- [User Roles](#user-roles)
- [Database Schema](#database-schema)
- [Security](#security)
- [Development](#development)
- [Production Deployment](#production-deployment)
- [Testing](#testing)
- [License](#license)

---

## Overview

INCLUDO is a comprehensive backend system for managing Individueel Aangepast Curriculum (IAC) 
in Flemish primary schools. It provides complete functionality for:

- **Child Enrollment** - Register children with automatic ID generation (C-YYYY-NNNN)
- **Goal Management** - Browse government goals and create custom goals
- **Goal Assignment** - Assign goals to children and track progress
- **Evaluations** - Add assessments with progress levels and comments
- **Multi-School Support** - Manage multiple schools with school-based access control
- **User Management** - 7 different roles with granular permissions
- **Audit Logging** - GDPR-compliant action tracking

**Built by:** Eva Vandenbroucke  
**Version:** 1.0.0  
**Year:** 2026

---

## Features

### Core Functionality

**Child Management**
- Enroll children with auto-generated IDs
- School-based access control
- Search by name or ID
- Batch operations (school year, grade updates)
- Soft delete (deactivate/reactivate)

**Goal System**
- Government goals (1000+ from own Calc-file)
- Custom goal creation (BD_XX_001)
- Advanced search (domain, subdomain, keyword, type)
- Domain/subdomain cascading dropdowns
- Goal deactivation/reactivation

**Goal Assignment**
- Assign goals to children
- Track status (Not Started, In Progress, Achieved, Discontinued)
- Set priority levels (1-3)
- Target dates and notes
- Batch goal assignment

**Evaluations**
- Add assessments to goals
- Progress levels 1-5
- Evaluation types (Formeel, Informeel, etc.)
- View history and recent evaluations
- Filter by date range

**Multi-School Support**
- Manage multiple schools
- School-restricted users
- All-schools access for certain roles
- School dropdowns and summaries

**User Management**
- 7 different user roles
- Create, update, deactivate users
- School assignment validation
- Password management
- Username/email availability check

**Security**
- JWT authentication
- Role-based access control
- BCrypt password hashing
- CORS configuration
- School-based data filtering

**Audit Logging**
- GDPR-compliant tracking
- Who accessed which child's data
- Action history (view, create, update, delete)
- Date range queries

---

## Technology Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.2**
- **Spring Security** - Authentication & Authorization
- **Spring Data JPA** - Database access
- **JWT (JJWT 0.12.3)** - Token-based authentication
- **BCrypt** - Password hashing
- **Hibernate** - ORM

### Database
- **H2** - Development (in-memory)
- **MySQL** - Production
- **JPA/Hibernate** - Database management

### Build Tools
- **Maven** - Dependency management
- **Java 17** - Language version

### Libraries
- **Jackson** - JSON processing
- **SLF4J/Logback** - Logging
- **Jakarta Validation** - Input validation

---

## API Documentation

### Base URL
```
http://localhost:8080/api
```

### Authentication

All endpoints (except `/api/auth/**`) require JWT authentication.

**Login:**
```bash
POST /api/auth/login
{
  "username": "admin",
  "password": "admin123"
}

Response:
{
  "token": "eyJhbGci...",
  "userId": 1,
  "username": "admin",
  "role": "ADMIN"
}
```

**Use token in requests:**
```bash
GET /api/children
Authorization: Bearer eyJhbGci...
```

### Main Endpoints

| Controller | Base Path | Endpoints | Description |
|------------|-----------|-----------|-------------|
| AuthController | `/api/auth` | 4 | Login, logout, validate |
| ChildController | `/api/children` | 14 | Child management |
| GoalController | `/api/goals` | 19 | Goal browsing & search |
| ChildGoalController | `/api/children/{id}/goals` | 12 | Goal assignment |
| EvaluationController | `/api/evaluations` | 14 | Assessments |
| UserController | `/api/users` | 13 | User management |
| SchoolController | `/api/schools` | 10 | School management |


---

## User Roles

### 7 Roles with Different Permissions

| Role | Dutch Name | School Access | Permissions | Count |
|------|------------|---------------|-------------|-------|
| **ADMIN** | Beheerder | All schools | Full access to everything | 1+ |
| **LEERONDERSTEUNER** | Leerondersteuner | All schools | Modify data, create custom goals | 0+ |
| **ZORGLEERKRACHT** | Zorgleerkracht | Own school only | Modify data, create custom goals | 0+ |
| **LEERKRACHT** | Leerkracht | Own school only | Modify data, create custom goals | 0+ |
| **DIRECTEUR** | Directeur | Own school only | **View only** | 0+ |
| **CLB** | CLB Medewerker | All schools | **View only** | 0+ |
| **SCHOOL** | School Account | Own school only | **View only** | 0+ |

### Permission Matrix

| Actie | ADMIN | LEERONDER-<br>STEUNER | ZORG-<br>LEERKRACHT | LEER-<br>KRACHT | DIRECTEUR | CLB | SCHOOL |
|-------|-------|------------------------|----------------------|-----------------|-----------|-----|--------|
| **Toegang** | Alle scholen | Alle scholen | Eigen school | Eigen school | Eigen school | Alle scholen | Eigen school |
| Scholen beheren | v | x | x | x | x | x | x |
| Gebruikers beheren | v | x | x | x | x | x | x |
| Overheidsdoelen importeren | v | x | x | x | x | x | x |
| Kinderen inschrijven | v | v | v | v | x | x | x |
| Kinderen zoeken | v | v | v | v | v | v | v |
| Kindgegevens bekijken | v | v | v | v | v | v | v |
| Kindgegevens wijzigen | v | v | v | v | x | x | x |
| Doelen toewijzen | v | v | v | v | x | x | x |
| Custom doelen aanmaken | v | v | v | v | x | x | x |
| Evaluaties toevoegen | v | v | v | v | x | x | x |
| Doelstatus bijwerken | v | v | v | v | x | x | x |
| Rapporten genereren | v | v | v | v | v | v | v |
| Audit logs bekijken | v | x | x | x | x | x | x |

---

## Database Schema

### Main Tables (9)

1. **USER** - System users
2. **SCHOOL** - Schools
3. **CHILD** - Enrolled children
4. **GOAL** - Learning goals (government + custom)
5. **CHILD_GOAL** - Goal assignments
6. **EVALUATION** - Assessments
7. **AUDIT_LOG** - Action history
8. **USER_ROLE** - (Enum in code)
9. **GOAL_STATUS** - (Enum in code)

### Key Relationships

```
USER ←→ SCHOOL (Many-to-One)
CHILD → SCHOOL (Many-to-One)
CHILD_GOAL → CHILD (Many-to-One)
CHILD_GOAL → GOAL (Many-to-One)
CHILD_GOAL → USER (assigned_by)
EVALUATION → CHILD_GOAL (Many-to-One)
EVALUATION → USER (evaluated_by)
GOAL → USER (created_by, for custom goals)
```

---

## Security

### Authentication
- **JWT (JSON Web Tokens)**
- HS512 algorithm
- 24-hour expiration
- Stateless (no sessions)

### Authorization
- Role-based access control
- Endpoint-level security
- Service-level school filtering

### Password Security
- BCrypt hashing (strength 10)
- Minimum 6 characters
- Never exposed in DTOs

### CORS
- Configurable allowed origins
- Credentials enabled
- Preflight caching

### Protection Against
- SQL Injection (JPA prepared statements)
- XSS (input validation)
- CSRF (disabled for stateless JWT)
- Unauthorized access (JWT + role checks)

---

## Development

### IDE Setup

**IntelliJ IDEA:**
1. Import as Maven project
2. Set JDK 17
3. Enable annotation processing

**Eclipse:**
1. Import as existing Maven project
2. Update project (Alt+F5)
3. Set Java 17 compliance

### Running Locally

```bash
# Development mode with sample data
mvn spring-boot:run 

# Access H2 Console
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:includo_dev
Username: sa
Password: (blank)
```

### Sample Users 

When `app.init.create-sample-data=true`:

```
admin / admin123 (ADMIN)
jonivdb / password123 (LEERONDERSTEUNER)
zlk01 / password123 (ZORGLEERKRACHT - School Zee)
lk01 / password123 (LEERKRACHT - School Zee)
dir01 / password123 (DIRECTEUR - School Zee)
clb01 / password123 (CLB)
schoolStad / password123 (SCHOOL - School Stad)
lk02 / password123 (LEERKRACHT - School Stad)
```
---

## Testing

### Manual Testing

**Using cURL:**
```bash
# Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' \
  | jq -r '.token')

# Get children
curl http://localhost:8080/api/children \
  -H "Authorization: Bearer $TOKEN"

# Enroll child
curl -X POST http://localhost:8080/api/children \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jan",
    "lastName": "Janssens",
    "dateOfBirth": "2015-05-10",
    "schoolId": 1,
    "currentGrade": "2de leerjaar",
    "schoolYear": "2024-2025"
  }'
```

**Using Postman:**
1. Import collection
2. Set environment variable `baseUrl` = `http://localhost:8080`
3. Login to get token
4. Use token in Authorization header for other requests

### Unit Tests

```bash
mvn test
```

### Integration Tests

```bash
mvn verify
```

---

## License

This project is proprietary software developed for educational purposes. 
It is a final project for an extensive Java programming Course. 

**Copyright © 2026 Eva Vandenbroucke**

All rights reserved. Unauthorized copying, distribution, or modification of this software is strictly prohibited.

---

## Support

For issues or questions:
1. Check documentation
2. Review error logs
3. Consult troubleshooting guides

---
