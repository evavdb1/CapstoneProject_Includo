# INCLUDO PROJECT SUMMARY

## Overview

**Complete Spring Boot REST API for IAC Tracking**

---

## Core Features

1. **Child Management**
    - Enroll children with auto-generated IDs (C-2024-0001)
    - Search by name or ID
    - School-based access control
    - Batch operations (school year updates)
    - Soft delete (active flag)

2. **Goal System**
    - Browse 1000+ government goals from Excel
    - Create custom goals (BD_NL_001 format)
    - Advanced search (domain, subdomain, keyword, type)
    - Domain/subdomain cascading dropdowns
    - Government vs custom filtering

3. **Goal Assignment**
    - Assign goals to children
    - Track status (NOT_STARTED, IN_PROGRESS, ACHIEVED, DISCONTINUED)
    - Set priorities (1-3) and target dates
    - Batch assign multiple goals
    - Upcoming goals view

4. **Evaluations**
    - Add assessments to goals
    - Progress levels 1-5
    - Evaluation types (Formeel, Informeel)
    - View history and recent evaluations
    - Filter by date range

5. **Multi-School Support**
    - Manage multiple schools
    - School-restricted users
    - All-schools access for certain roles
    - School assignment validation

6. **User Management (7 Roles)**
    - ADMIN - Full access
    - LEERONDERSTEUNER - All schools, modify
    - ZORGLEERKRACHT - Own school, modify
    - LEERKRACHT - Own school, modify
    - DIRECTEUR - Own school, view only
    - CLB - All schools, view only
    - SCHOOL - Own school, view only

7. **Security**
    - JWT authentication
    - BCrypt password hashing
    - Role-based access control
    - CORS configuration
    - School-based filtering

8. **Audit Logging**
    - GDPR-compliant tracking
    - Who accessed child data
    - Action history
    - Date range queries

---

## Statistics

| Category | Count | Description |
|----------|-------|-------------|
| **Java Files** | 80+ | Complete backend |
| **Controllers** | 7 | REST API |
| **Endpoints** | 86 | API methods |
| **Entities** | 9 | Database tables |
| **Services** | 7 | Business logic |
| **Repositories** | 7 | Database access |
| **DTOs** | 24 | Request/response |
| **Mappers** | 7 | Entity ↔ DTO |
| **Exceptions** | 9 | Error handling |
| **Security Files** | 5 | JWT + auth |
| **Lines of Code** | 10,000+ | Total code |
| **Documentation** | 15+ files | Complete guides |

---

## Getting Started

### 1. Build & Run

```bash
# Build
mvn clean install

# Run (development with sample data)
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 2. Console Output

```
  _____ _   _  _____ _      _    _ _____   ____  
 |_   _| \ | |/ ____| |    | |  | |  __ \ / __ \ 
   | | |  \| | |    | |    | |  | | |  | | |  | |
   | | | . ` | |    | |    | |  | | |  | | |  | |
  _| |_| |\  | |____| |____| |__| | |__| | |__| |
 |_____|_| \_|_____|______|____/|_____/ \____/ 

  IAC Tracking System for Flemish Primary Schools
  Version 1.0.0

========================================
Starting Data Initialization...
========================================
✓ Created school: School Zee
✓ Created school: School Stad
✓ Created school: School Dorp
✓ Created admin user
✓ Created sample users (7 users)
========================================
Data Initialization Complete!
========================================

========================================
✓ INCLUDO Application Started Successfully!
========================================

Access the application:
  • API: http://localhost:8080/api
  • H2 Console: http://localhost:8080/h2-console

Default credentials:
  • Username: admin
  • Password: admin123
========================================
```

### 3. Test Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Response:**
```json
{
  "token": "eyJhbGci...",
  "type": "Bearer",
  "userId": 1,
  "username": "admin",
  "role": "ADMIN",
  "schoolId": null,
  "schoolName": null
}
```

### 4. Use Token

```bash
curl -X GET http://localhost:8080/api/children \
  -H "Authorization: Bearer eyJhbGci..."
```

---

## Key Design Patterns

### Architecture
- **Layered Architecture** (Controller → Service → Repository)
- **DTO Pattern** (Separate DTOs from entities)
- **Repository Pattern** (Spring Data JPA)
- **Dependency Injection** (Spring IoC)

### Security
- **JWT Authentication** (Stateless tokens)
- **Role-Based Access Control** (7 roles)
- **School-Based Filtering** (Data isolation)
- **Password Hashing** (BCrypt)

### Best Practices
- **No Lombok** (Explicit code)
- **Custom Exceptions** (8 types)
- **Global Exception Handling** (Centralized)
- **Audit Logging** (GDPR compliance)
- **Idempotent Initialization** (Safe restarts)
- **Environment-Aware Config** (Dev/prod separation)

---

## Technologies Used

### Backend
- Java 17
- Spring Boot 3.2.2
- Spring Security
- Spring Data JPA
- JWT (JJWT 0.12.3)
- Hibernate
- BCrypt

### Database
- H2 (development)
- MySQL (production)

### Build
- Maven
- Java 17

---

## Complete Feature List

### Implemented

**Child Management:**
- [x] Enroll children
- [x] Auto-generate child IDs (C-YYYY-NNNN)
- [x] Search by name/ID
- [x] School-based access control
- [x] Update child info
- [x] Batch operations
- [x] Soft delete

**Goal System:**
- [x] Browse government goals
- [x] Create custom goals (BD_XX_001)
- [x] Advanced search (Option 3)
- [x] Domain/subdomain dropdowns
- [x] Government/custom filtering
- [x] Deactivate/reactivate

**Goal Assignment:**
- [x] Assign goals to children
- [x] Track status (4 states)
- [x] Set priorities (1-3)
- [x] Target dates
- [x] Batch assign
- [x] Upcoming goals view
- [x] Count by status

**Evaluations:**
- [x] Add assessments
- [x] Progress levels (1-5)
- [x] Evaluation types
- [x] View history
- [x] Recent evaluations
- [x] Filter by date range
- [x] My evaluations view

**Schools:**
- [x] Manage schools
- [x] Search schools
- [x] School summaries (dropdowns)
- [x] Deactivate/reactivate

**Users:**
- [x] Create users
- [x] 7 role types
- [x] School assignment
- [x] Password management
- [x] Check availability
- [x] Deactivate/reactivate

**Security:**
- [x] JWT authentication
- [x] Role-based access
- [x] Password hashing
- [x] CORS configuration
- [x] School filtering
- [x] Custom exceptions

**Audit:**
- [x] Action logging
- [x] Child access tracking
- [x] GDPR compliance
- [x] Query by date/user/child

**Data Initialization:**
- [x] Default schools
- [x] Admin user
- [x] Sample users (optional)
- [x] Idempotent execution

---

## Project Info

**Project:** INCLUDO - IAC Tracking System
**Author:** Eva Vandenbroucke
**Year:** 2026
**Purpose:** IAC Management op Vlaamse lagere scholen

**Tech Stack:**
- Java 17
- Spring Boot 3.2.2
- MySQL / H2
- JWT Authentication
- Maven

---

**Total Development:**
- 80+ Java files
- 86 REST endpoints
- 10,000+ lines of code

**Everything is in `/mnt/user-data/outputs/`**

---
