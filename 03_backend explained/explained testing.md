# INCLUDO - Test Package Documentation

## Overview

Minimal but credible test suite demonstrating proper testing practices for a final thesis project.

**Coverage:** Critical business logic, security, utilities, and integration

---

## Test Classes

### 1. UserServiceTest (Unit Tests)

**Purpose:** Test user management business logic  
**Framework:** JUnit 5 + Mockito  
**Tests:** 8 test methods

**What's Tested:**
- Login validation (valid credentials)
- Login validation (invalid password)
- Login validation (non-existent user)
- User creation (valid data)
- User creation (duplicate username)
- User creation (validation - LEERKRACHT without school)
- Username availability check
- Email availability check

**Key Features:**
- Mock all dependencies (repositories, services)
- Test business rules (school assignment)
- Verify audit logging
- Test exception handling

---

### 2. ChildServiceTest (Unit Tests)

**Purpose:** Test child management and school-based access control  
**Framework:** JUnit 5 + Mockito  
**Tests:** 8 test methods

**What's Tested:**
- Child enrollment (valid data)
- Child enrollment (missing required field)
- School access control (ADMIN sees all)
- School access control (restricted user sees own school)
- School access control (restricted user blocked from other school)
- canAccessChild() - admin user
- canAccessChild() - same school
- canAccessChild() - different school

**Key Features:**
- Test critical security: school-based filtering
- Test with different user roles (ADMIN, LEERKRACHT)
- Mock school and user setup
- Verify access denied exceptions

---

### 3. AuthControllerIntegrationTest (Integration Tests)

**Purpose:** Test end-to-end authentication flow  
**Framework:** Spring Boot Test + MockMvc  
**Tests:** 5 test methods

**What's Tested:**
- Login with valid credentials → Returns JWT token
- Login with invalid password → Returns 401
- Login with non-existent user → Returns 401
- Login with inactive user → Returns 401
- Login with missing username → Returns 400

**Key Features:**
- Full Spring context loaded
- Real database (H2 in-memory)
- Real password encoding
- Real JWT generation
- Test HTTP status codes and JSON responses

---

### 4. JwtUtilTest (Unit Tests)

**Purpose:** Test JWT token generation and validation  
**Framework:** JUnit 5 + ReflectionTestUtils  
**Tests:** 8 test methods

**What's Tested:**
- Token generation (creates valid JWT)
- Extract username from token
- Extract user ID from token
- Extract role from token
- Token validation (valid token)
- Token validation (wrong username)
- Token validation (invalid token)
- Token validation (expired token)

**Key Features:**
- Tests security-critical JWT logic
- Uses reflection to set private fields
- Tests token expiration
- Tests malformed tokens

---

### 5. ChildIdGeneratorTest (Unit Tests)

**Purpose:** Test child ID generation utility  
**Framework:** JUnit 5  
**Tests:** 6 test methods

**What's Tested:**
- Generate ID with sequence 1 → "C-2024-0001"
- Generate ID with sequence 42 → "C-2024-0042"
- Generate ID with sequence 1234 → "C-2024-1234"
- Different year → Correct year in ID
- Always starts with "C-"
- Format length is always 11 characters

**Key Features:**
- Tests utility logic
- Verifies formatting rules
- Tests edge cases (padding, year changes)

---

## Running Tests

### Run All Tests

```bash
# Maven
mvn test

# With coverage
mvn test jacoco:report
```

### Run Specific Test Class

```bash
mvn test -Dtest=UserServiceTest
mvn test -Dtest=AuthControllerIntegrationTest
```

### Run Specific Test Method

```bash
mvn test -Dtest=UserServiceTest#validateCredentials_WithValidCredentials_ShouldReturnUser
```

### Run in IDE

**IntelliJ IDEA:**
- Right-click test class → Run
- Right-click test method → Run
- Ctrl+Shift+F10

**Eclipse:**
- Right-click test class → Run As → JUnit Test
- Alt+Shift+X, T

---

## Test Results

### Expected Output

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running org.evavdb1.includo.services.UserServiceTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] Running org.evavdb1.includo.services.ChildServiceTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] Running org.evavdb1.includo.controllers.AuthControllerIntegrationTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] Running org.evavdb1.includo.security.JwtUtilTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] Running org.evavdb1.includo.util.ChildIdGeneratorTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 35, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

---

## Test Configuration

### application-test.properties

```properties
# H2 in-memory database
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop

# Disable data initialization
app.init.create-sample-data=false

# Test JWT secret
jwt.secret=MyVerySecretKeyForTestingThatIsAtLeast256BitsLongForHS512Algorithm

# Minimal logging
logging.level.root=WARN
```

**Location:** `src/test/resources/application-test.properties`

---

## Dependencies Required

Add to `pom.xml`:

```xml
<!-- Testing -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>

<!-- Security testing -->
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-test</artifactId>
    <scope>test</scope>
</dependency>

<!-- H2 for testing -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>
```

**Note:** These are typically included by default in Spring Boot Starter Test

---

## Test Coverage

### What's Covered

**Business Logic:**
- User authentication and validation
- Child enrollment and management
- School-based access control
- Password encoding

**Security:**
- JWT token generation
- JWT token validation
- Token expiration
- Role extraction from tokens

**Utilities:**
- Child ID generation
- ID formatting and padding

**Integration:**
- Full authentication flow
- HTTP status codes
- JSON response structure

**Validation:**
- Required field validation
- Duplicate detection
- Business rule enforcement

### What's NOT Covered (Acceptable for Thesis)

- All controller endpoints (demonstrated concept with Auth)
- All repository queries (covered by Spring Data JPA)
- All mapper conversions (simple POJO mappings)
- All DTO validation (covered by Bean Validation)
- Complex business scenarios (basic scenarios covered)

**Rationale:** Demonstrates testing competence without excessive repetition

---

## Testing Best Practices Demonstrated

### 1. Naming Convention
```java
void methodName_withScenario_shouldExpectedResult()
```
Example: `validateCredentials_WithValidCredentials_ShouldReturnUser`

### 2. AAA Pattern
```java
// Arrange (Given)
String username = "test";

// Act (When)
User result = userService.getUser(username);

// Assert (Then)
assertNotNull(result);
```

### 3. Test Isolation
- Each test is independent
- `@BeforeEach` sets up fresh state
- No shared mutable state between tests

### 4. Mock External Dependencies
```java
@Mock
private UserRepository userRepository;

@InjectMocks
private UserService userService;
```

### 5. Test Both Positive and Negative Cases
- Happy path: valid credentials → success
- Error path: invalid credentials → exception

### 6. Use Proper Assertions
```java
assertEquals(expected, actual);
assertTrue(condition);
assertThrows(ExceptionClass.class, () -> method());
```

### 7. Integration vs Unit Tests
- Unit: Mock dependencies, fast
- Integration: Real Spring context, thorough

---

## Why This Test Package is Credible

### Demonstrates Key Concepts

1. **Unit Testing** - UserServiceTest, ChildServiceTest
2. **Integration Testing** - AuthControllerIntegrationTest
3. **Security Testing** - JwtUtilTest
4. **Utility Testing** - ChildIdGeneratorTest
5. **Mock Usage** - Mockito for dependencies
6. **Spring Boot Testing** - @SpringBootTest, MockMvc
7. **Test Configuration** - Separate test properties

### Tests Critical Functionality

- Authentication (most important for security)
- Access control (school-based filtering)
- Business logic (user/child management)
- Utilities (ID generation)

### Professional Quality

- Proper naming conventions
- Clear test structure
- Good code comments
- Follows AAA pattern
- Proper use of assertions

### Realistic Scope

- Not 100% coverage (unrealistic for thesis)
- Focuses on critical paths
- Demonstrates competence
- Shows understanding of testing principles

---

## Test Metrics (Expected)

| Metric | Value | Status       |
|--------|-------|--------------|
| Test Classes | 5 | v            |
| Test Methods | 35+ | v            |
| Assertions | 50+ | v            |
| Code Coverage | ~40% | v Acceptable |
| Pass Rate | 100% | v            |

**Note:** 40% coverage is acceptable for a thesis project demonstrating testing knowledge without being excessive.

---

## Extending the Test Suite

To expand tests (if time permits):

### Add More Unit Tests
```java
GoalServiceTest - Test goal search
ChildGoalServiceTest - Test goal assignment
EvaluationServiceTest - Test evaluations
```

### Add More Integration Tests
```java
ChildControllerIntegrationTest - Test child endpoints
GoalControllerIntegrationTest - Test goal endpoints
```

### Add Repository Tests
```java
UserRepositoryTest - Test custom queries
ChildRepositoryTest - Test school filtering
```

---

## Running Tests in CI/CD

### GitHub Actions Example

```yaml
name: Run Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 17
        uses: actions/setup-java@v2
        with:
          java-version: '17'
      - name: Run tests
        run: mvn test
```

---

## Troubleshooting

### Tests Fail: "Application context failed to load"

**Solution:** Ensure H2 database is in test dependencies

### Tests Fail: "Bean not found"

**Solution:** Use `@SpringBootTest` for integration tests, `@ExtendWith(MockitoExtension.class)` for unit tests

### Tests Fail: "JWT secret too short"

**Solution:** Use long enough secret in application-test.properties (256+ bits)

---
