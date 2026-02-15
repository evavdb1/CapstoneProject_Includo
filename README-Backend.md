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
- Government goals (1000+ from Excel)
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

## Project Structure

```
src/main/java/org/evavdb1/includo/
├── IncludoApplication.java           # Main application class
├── config/
│   ├── SecurityConfig.java           # Security & JWT config
│   └── DataInitializer.java          # Default data on startup
├── controller/
│   ├── AuthController.java           # Login & authentication
│   ├── ChildController.java          # Child management (14 endpoints)
│   ├── ChildGoalController.java      # Goal assignment (12 endpoints)
│   ├── EvaluationController.java     # Evaluations (14 endpoints)
│   ├── GoalController.java           # Goal browsing (19 endpoints)
│   ├── SchoolController.java         # School management (10 endpoints)
│   └── UserController.java           # User management (13 endpoints)
├── dto/
│   ├── request/                      # Request DTOs (13 files)
│   └── response/                     # Response DTOs (11 files)
├── entities/
│   ├── AuditLog.java                 # Audit trail
│   ├── Child.java                    # Child entity
│   ├── ChildGoal.java                # Goal assignment
│   ├── Evaluation.java               # Assessment
│   ├── Goal.java                     # Learning goal
│   ├── GoalStatus.java               # Enum: NOT_STARTED, IN_PROGRESS, etc.
│   ├── School.java                   # School entity
│   ├── User.java                     # User entity
│   └── UserRole.java                 # Enum: ADMIN, LEERKRACHT, etc.
├── exception/
│   ├── AccessDeniedException.java    # 403 errors
│   ├── BusinessRuleException.java    # 422 errors
│   ├── DataImportException.java      # Import errors
│   ├── DuplicateResourceException.java # 409 errors
│   ├── FileUploadException.java      # Upload errors
│   ├── GlobalExceptionHandler.java   # Centralized error handling
│   ├── ResourceNotFoundException.java # 404 errors
│   ├── UnauthorizedException.java    # 401 errors
│   └── ValidationException.java      # 400 errors
├── mapper/
│   ├── AuthMapper.java               # Auth responses
│   ├── ChildGoalMapper.java          # ChildGoal mapping
│   ├── ChildMapper.java              # Child mapping
│   ├── EvaluationMapper.java         # Evaluation mapping
│   ├── GoalMapper.java               # Goal mapping
│   ├── SchoolMapper.java             # School mapping
│   └── UserMapper.java               # User mapping
├── repository/
│   ├── AuditLogRepository.java       # Audit queries
│   ├── ChildGoalRepository.java      # ChildGoal queries
│   ├── ChildRepository.java          # Child queries
│   ├── EvaluationRepository.java     # Evaluation queries
│   ├── GoalRepository.java           # Goal queries
│   ├── SchoolRepository.java         # School queries
│   └── UserRepository.java           # User queries
├── security/
│   ├── CustomUserDetails.java        # User wrapper for Spring Security
│   ├── CustomUserDetailsService.java # Load users for auth
│   ├── JwtAuthenticationEntryPoint.java # Handle 401 errors
│   ├── JwtAuthenticationFilter.java  # Validate JWT on requests
│   └── JwtUtil.java                  # Generate/validate tokens
├── service/
│   ├── AuditService.java             # Audit logging
│   ├── ChildGoalService.java         # Goal assignment logic
│   ├── ChildService.java             # Child management
│   ├── EvaluationService.java        # Evaluation logic
│   ├── GoalService.java              # Goal management
│   ├── SchoolService.java            # School management
│   └── UserService.java              # User management
└── util/
    ├── ChildIdGenerator.java         # Generate C-YYYY-NNNN
    └── DomainAbbreviationMapper.java # Generate BD_XX_001

src/main/resources/
├── application.properties            # Main config
├── application-dev.properties        # Development config
└── application-prod.properties       # Production config
```

**Total Files:** 80 Java files + 3 config files

---

## Getting Started

### Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **MySQL 8.0+** (for production) OR **H2** (for development)
- **Git**

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/yourusername/includo.git
cd includo
```

2. **Configure the database**

For development (H2 - no setup needed):
```properties
# Already configured in application.properties
spring.datasource.url=jdbc:h2:mem:includo
```

For production (MySQL):
```bash
# Create database
mysql -u root -p
CREATE DATABASE includo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **Build the project**
```bash
mvn clean install
```

4. **Run the application**

Development mode:
```bash
mvn spring-boot:run
```

With dev profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Production mode:
```bash
export ADMIN_PASSWORD=SecurePassword123
export JWT_SECRET=YourVeryLongSecretKeyHere
java -jar target/includo-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

5. **Verify startup**

Look for this in console:
```
✓ INCLUDO Application Started Successfully!
  • API: http://localhost:8080/api
  • H2 Console: http://localhost:8080/h2-console
```

6. **Test login**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

---

## Configuration

### application.properties (Main)

```properties
# Server
server.port=8080

# Database (H2 for development)
spring.datasource.url=jdbc:h2:mem:includo
spring.jpa.hibernate.ddl-auto=update

# JWT
jwt.secret=YourSecretKey
jwt.expiration=86400000

# Data Initialization
app.init.create-sample-data=false
app.init.admin.username=admin
app.init.admin.password=admin123
```

### Environment Variables (Production)

```bash
# Required
export JWT_SECRET=YourVeryLongSecretKeyAtLeast256BitsForHS512
export ADMIN_PASSWORD=YourSecureAdminPassword

# Optional
export ADMIN_USERNAME=admin
export ADMIN_EMAIL=admin@yourschool.be
export DB_USERNAME=includo_user
export DB_PASSWORD=db_password
```

### Profiles

**Development:**
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
- Uses H2 in-memory database
- Creates sample data (7 test users)
- Verbose logging
- H2 console enabled

**Production:**
```bash
java -jar includo.jar --spring.profiles.active=prod
```
- Uses MySQL database
- No sample data
- Minimal logging
- H2 console disabled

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

**Total: 86 endpoints**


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
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Access H2 Console
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:includo_dev
Username: sa
Password: (blank)
```

### Sample Users (Dev Mode)

When `app.init.create-sample-data=true`:

```
admin / admin123 (ADMIN)
lisa.ondersteuner / password123 (LEERONDERSTEUNER)
zorg.zee / password123 (ZORGLEERKRACHT - School Zee)
jan.leerkracht / password123 (LEERKRACHT - School Zee)
dirk.directeur / password123 (DIRECTEUR - School Zee)
clb.medewerker / password123 (CLB)
school.stad / password123 (SCHOOL - School Stad)
petra.leerkracht / password123 (LEERKRACHT - School Stad)
```

### Hot Reload

Add to `application-dev.properties`:
```properties
spring.devtools.restart.enabled=true
```

---

## Production Deployment

### Pre-Deployment Checklist

- [ ] Change default admin password
- [ ] Use environment variables for secrets
- [ ] Generate strong JWT secret (64+ characters)
- [ ] Set `app.init.create-sample-data=false`
- [ ] Use MySQL (not H2)
- [ ] Set `spring.jpa.hibernate.ddl-auto=validate`
- [ ] Disable H2 console
- [ ] Configure HTTPS
- [ ] Set up reverse proxy (nginx/Apache)
- [ ] Configure CORS for production frontend URL
- [ ] Set up logging to file
- [ ] Configure backup strategy
- [ ] Test all endpoints
- [ ] Load test with expected user count

### Build for Production

```bash
mvn clean package -DskipTests
```

### Deploy

```bash
# Set environment variables
export ADMIN_PASSWORD=SecurePassword123!
export JWT_SECRET=$(openssl rand -base64 64)
export DB_USERNAME=includo_user
export DB_PASSWORD=db_secure_password

# Run
java -jar target/includo-0.0.1-SNAPSHOT.jar \
  --spring.profiles.active=prod
```

### Systemd Service (Linux)

Create `/etc/systemd/system/includo.service`:
```ini
[Unit]
Description=INCLUDO IAC Tracking System
After=network.target

[Service]
Type=simple
User=includo
WorkingDirectory=/opt/includo
Environment="ADMIN_PASSWORD=SecurePassword"
Environment="JWT_SECRET=YourSecretKey"
ExecStart=/usr/bin/java -jar /opt/includo/includo.jar --spring.profiles.active=prod
Restart=always

[Install]
WantedBy=multi-user.target
```

Enable and start:
```bash
sudo systemctl enable includo
sudo systemctl start includo
sudo systemctl status includo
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
