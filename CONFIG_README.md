# INCLUDO - Configuration Guide

## Application Properties Overview

Includo uses Spring Boot profiles for different environments:

### 1. Default (application.properties)
- **Database**: H2 in-memory
- **Port**: 8080
- **H2 Console**: http://localhost:8080/h2-console
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Use for**: Initial development and testing

### 2. Development Profile (application-dev.properties)
- Activate: `spring.profiles.active=dev`
- Same as default but with more logging
- H2 console enabled

### 3. Production Profile (application-prod.properties)
- Activate: `spring.profiles.active=prod`
- **Database**: PostgreSQL
- Uses environment variables for sensitive data
- Flyway migrations enabled
- Reduced logging

### 4. Test Profile (application-test.properties)
- Used automatically by Spring Boot tests
- H2 in-memory database
- Security disabled for easier testing

## How to Run

### Development (IntelliJ IDEA)
1. Right-click on main application class
2. Run 'IncludoApplication'
3. Access H2 console: http://localhost:8080/h2-console
    - JDBC URL: `jdbc:h2:mem:includb`
    - Username: `sa`
    - Password: (leave empty)

### With specific profile
Run with VM options or program arguments:
```
-Dspring.profiles.active=dev
```

Or in IntelliJ:
1. Run > Edit Configurations
2. Add to "Active profiles": `dev`

### Maven command line
```bash
# Development
mvn spring-boot:run

# With specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Production
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## PostgreSQL Setup (Production)

### Create database
```sql
CREATE DATABASE includo;
CREATE USER includo_user WITH PASSWORD 'your_secure_password';
GRANT ALL PRIVILEGES ON DATABASE includo TO includo_user;
```

### Set environment variables
```bash
export DB_USERNAME=includo_user
export DB_PASSWORD=your_secure_password
export JWT_SECRET=your_random_secret_key_here
export FILE_UPLOAD_DIR=/var/includo/iac_documents
```

## Important Settings

### JWT Configuration
- Secret key is in `application.properties`
- **MUST** be changed for production
- Token expiration: 24 hours (86400000 ms)

### File Upload
- Max file size: 10MB
- Location: `./uploaded_iac_documents` (dev) or `/var/includo/iac_documents` (prod)
- Create directory manually if needed

### Database Migration (Flyway)
- Disabled by default
- Enable in production: `spring.flyway.enabled=true`
- Place migration files in: `src/main/resources/db/migration/`

## Next Steps
1. Import leerdoelen from Excel to database
2. Create admin user on first startup
3. Configure roles and permissions