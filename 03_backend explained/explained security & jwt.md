# INCLUDO - Security & JWT Documentation

## Overview

Complete JWT-based authentication and authorization system with role-based access control.

**Total Security Files: 6**

---

## Security Components

### 1. JwtUtil

**Purpose:** Generate and validate JWT tokens

**Key Methods:**
```java
generateToken(User user) → String
  // Creates JWT with userId, username, role, schoolId

validateToken(String token, String username) → Boolean
  // Validates token and checks username match

validateToken(String token) → Boolean
  // Basic validation (not expired)

extractUsername(String token) → String
extractUserId(String token) → Long
extractRole(String token) → String
extractSchoolId(String token) → Long
```

**Token Structure:**
```json
{
  "userId": 42,
  "username": "jan.janssens",
  "role": "LEERKRACHT",
  "schoolId": 1,
  "sub": "jan.janssens",
  "iat": 1707312000,
  "exp": 1707398400
}
```

**Configuration:**
- Algorithm: HS512
- Secret: 256-bit key (from application.properties)
- Expiration: 24 hours (configurable)

---

### 2. CustomUserDetails

**Purpose:** Wrap User entity for Spring Security

**Implements:** `UserDetails` interface

**Key Methods:**
```java
getAuthorities() → Collection<GrantedAuthority>
  // Returns ROLE_ADMIN, ROLE_LEERKRACHT, etc.

getPassword() → String
  // Returns hashed password

getUsername() → String
isEnabled() → boolean  // Based on user.active

getUser() → User  // Get actual User entity
```

**Spring Security Roles:**
- Maps UserRole enum to Spring Security authorities
- Adds "ROLE_" prefix automatically
- Example: `LEERKRACHT` → `ROLE_LEERKRACHT`

---

### 3. CustomUserDetailsService

**Purpose:** Load users from database for authentication

**Implements:** `UserDetailsService` interface

**Key Methods:**
```java
loadUserByUsername(String username) → UserDetails
  // Called by Spring Security during login
  // Finds active user by username

loadUserById(Long userId) → UserDetails
  // Used for JWT authentication
  // Finds active user by ID
```

**Used By:**
- Spring Security authentication
- Password validation
- User lookup

---

### 4. JwtAuthenticationFilter

**Purpose:** Intercept requests and validate JWT tokens

**Extends:** `OncePerRequestFilter`

**Flow:**
1. Extract JWT from `Authorization` header
2. Validate token format and expiration
3. Extract username from token
4. Load user details from database
5. Create authentication object
6. Set authentication in SecurityContext

**Request Flow:**
```
HTTP Request
    ↓
Authorization: Bearer eyJhbGci...
    ↓
JwtAuthenticationFilter
    ↓
Extract JWT → Validate → Load User
    ↓
Set SecurityContext
    ↓
Controller (user authenticated)
```

**Helper Method:**
```java
getCurrentUser() → User
  // Static method to get current user from SecurityContext
  // Use in controllers: User user = JwtAuthenticationFilter.getCurrentUser();
```

---

### 5. JwtAuthenticationEntryPoint

**Purpose:** Handle authentication errors (401)

**Implements:** `AuthenticationEntryPoint`

**Response Format:**
```json
{
  "timestamp": "2024-02-07T10:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Authentication required. Please provide valid JWT token.",
  "path": "/api/children"
}
```

**When Triggered:**
- Missing JWT token
- Invalid JWT token
- Expired JWT token
- Accessing protected endpoint without authentication

---

### 6. SecurityConfig

**Purpose:** Configure Spring Security

**Features:**
1. **JWT Authentication** - Stateless, token-based
2. **CORS Configuration** - Allow frontend origins
3. **Endpoint Security** - Role-based access control
4. **Password Encoding** - BCrypt
5. **Session Management** - Stateless (no sessions)

**Key Beans:**
```java
passwordEncoder() → BCryptPasswordEncoder
authenticationProvider() → DaoAuthenticationProvider
authenticationManager() → AuthenticationManager
corsConfigurationSource() → CorsConfigurationSource
filterChain() → SecurityFilterChain
```

---

## CORS Configuration

**Allowed Origins:**
```
http://localhost:3000  (React)
http://localhost:4200  (Angular)
http://localhost:8080  (Vue)
http://localhost:5173  (Vite)
```

**Allowed Methods:**
```
GET, POST, PUT, DELETE, OPTIONS, PATCH
```

**Allowed Headers:**
```
Authorization, Content-Type, Accept, X-Requested-With
```

**Production Note:**
Replace localhost URLs with actual frontend domain!

---

## Endpoint Security Matrix

### Public Endpoints (No Auth)
```
POST   /api/auth/login
POST   /api/auth/logout
GET    /error
GET    /h2-console/**  (dev only)
GET    /swagger-ui/**  (optional)
```

### ADMIN Only
```
POST   /api/users
PUT    /api/users/**
DELETE /api/users/**
POST   /api/schools
PUT    /api/schools/**
DELETE /api/schools/**
POST   /api/goals/import
```

### Modify Data (ADMIN, LEERONDERSTEUNER, ZORGLEERKRACHT, LEERKRACHT)
```
POST   /api/children
PUT    /api/children/**
DELETE /api/children/**
POST   /api/children/*/goals
PUT    /api/child-goals/**
DELETE /api/child-goals/**
POST   /api/evaluations
PUT    /api/evaluations/**
DELETE /api/evaluations/**
POST   /api/goals/custom
PUT    /api/goals/**
```

### View Only (All Authenticated)
```
GET    /api/children/**
GET    /api/goals/**
GET    /api/schools/**
GET    /api/users/**
```

**Note:** School-based access control happens in service layer, not here!

---

## Authentication Flow

### 1. Login Request

**Frontend:**
```javascript
POST /api/auth/login
{
  "username": "jan.janssens",
  "password": "password123"
}
```

**Backend:**
1. AuthController receives request
2. UserService validates credentials
3. JwtUtil generates token
4. AuthMapper builds response

**Response:**
```json
{
  "token": "eyJhbGci...OiJIUzUxMiJ9...",
  "type": "Bearer",
  "userId": 42,
  "username": "jan.janssens",
  "email": "jan@school.be",
  "firstName": "Jan",
  "lastName": "Janssens",
  "role": "LEERKRACHT",
  "schoolId": 1,
  "schoolName": "School Zee"
}
```

### 2. Authenticated Request

**Frontend:**
```javascript
GET /api/children
Authorization: Bearer eyJhbGci...OiJIUzUxMiJ9...
```

**Backend:**
1. JwtAuthenticationFilter intercepts
2. Extracts and validates token
3. Loads user details
4. Sets authentication in SecurityContext
5. Controller executes with authenticated user

**In Controller:**
```java
@GetMapping("/children")
public ResponseEntity<List<ChildSummaryDTO>> getChildren() {
    User currentUser = JwtAuthenticationFilter.getCurrentUser();
    // Service checks school access based on currentUser
}
```

---

## JWT Configuration (application.properties)

```properties
# JWT Secret (256-bit for HS512)
jwt.secret=MyVerySecretKeyForIncludoApplicationThatIsAtLeast256BitsLongForHS512Algorithm

# JWT Expiration (24 hours in milliseconds)
jwt.expiration=86400000

# For production, use environment variable
# jwt.secret=${JWT_SECRET}
```

**Security Recommendations:**
- **Development:** Use default secret in properties file
- **Production:**
    - Use environment variable: `JWT_SECRET`
    - Generate strong random key: `openssl rand -base64 64`
    - Never commit secret to Git!

---

## Testing Authentication

### Using Postman

**1. Login:**
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**2. Copy token from response**

**3. Use token in subsequent requests:**
```
GET http://localhost:8080/api/children
Authorization: Bearer <paste-token-here>
```

### Using cURL

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Authenticated request:**
```bash
curl -X GET http://localhost:8080/api/children \
  -H "Authorization: Bearer <token>"
```

---

## Role-Based Access Control

### Role Hierarchy

```
ADMIN
  ├── Full access to everything
  ├── Manage users
  ├── Manage schools
  └── Import goals

LEERONDERSTEUNER
  ├── All schools access
  ├── Enroll children
  ├── Assign goals
  ├── Create custom goals
  └── Add evaluations

ZORGLEERKRACHT
  ├── Own school only
  ├── Enroll children
  ├── Assign goals
  ├── Create custom goals
  └── Add evaluations

LEERKRACHT
  ├── Own school only
  ├── Enroll children
  ├── Assign goals
  ├── Create custom goals
  └── Add evaluations

DIRECTEUR
  ├── Own school only
  └── View-only access

CLB
  ├── All schools access
  └── View-only access

SCHOOL
  ├── Own school only
  └── View-only access
```

### Checking Permissions in Controllers

**Method 1: Using @PreAuthorize**
```java
@PreAuthorize("hasRole('ADMIN')")
@PostMapping("/users")
public ResponseEntity<UserResponse> createUser(...) {
    // Only ADMIN can access
}
```

**Method 2: Manual Check**
```java
@PostMapping("/children")
public ResponseEntity<ChildResponse> enrollChild(...) {
    User currentUser = JwtAuthenticationFilter.getCurrentUser();
    
    if (!currentUser.canEnrollChildren()) {
        throw new BusinessRuleException("No permission to enroll children");
    }
    
    // Continue...
}
```

**Method 3: Service Layer Check**
```java
// In ChildService
public Child enrollChild(..., User currentUser) {
    if (!currentUser.canEnrollChildren()) {
        throw new BusinessRuleException("No permission");
    }
    // Continue...
}
```

---

## Security Best Practices

### ✅ DO

1. **Always validate JWT** - Filter validates on every request
2. **Use HTTPS in production** - Encrypt token transmission
3. **Short token expiration** - 24 hours max
4. **Environment variables** - Store secret in env, not code
5. **Strong passwords** - BCrypt with default strength (10)
6. **Log security events** - Login, failed attempts, access denied
7. **Rate limiting** - Prevent brute force (future enhancement)

### ❌ DON'T

1. **Don't store passwords in plain text** - Always hash
2. **Don't share JWT secret** - Keep it secret!
3. **Don't trust client data** - Always validate on server
4. **Don't skip CORS** - Configure properly
5. **Don't expose sensitive data** - Never send passwords in responses
6. **Don't use weak secrets** - Use long random keys

---

## Token Refresh (Future Enhancement)

Currently tokens expire after 24 hours. To implement refresh tokens:

**1. Add RefreshToken entity:**
```java
@Entity
public class RefreshToken {
    private Long id;
    private User user;
    private String token;
    private LocalDateTime expiryDate;
}
```

**2. Add refresh endpoint:**
```java
POST /api/auth/refresh
{
  "refreshToken": "..."
}
```

**3. Return new access token**

---

## Common Issues & Solutions

### Issue 1: 401 Unauthorized

**Symptoms:**
- All requests return 401
- Token seems valid

**Solutions:**
- Check token format: `Bearer <token>`
- Verify token not expired
- Check user is active
- Verify secret key matches

### Issue 2: CORS Error

**Symptoms:**
- Browser blocks request
- "CORS policy" error in console

**Solutions:**
- Add frontend origin to `allowedOrigins`
- Check `allowCredentials` is true
- Ensure `OPTIONS` method allowed

### Issue 3: 403 Forbidden

**Symptoms:**
- Authenticated but access denied
- Wrong role error

**Solutions:**
- Check user has required role
- Verify endpoint security configuration
- Check `hasRole()` vs `hasAnyRole()`

### Issue 4: Token Expired

**Symptoms:**
- Was working, now 401
- After 24 hours

**Solutions:**
- Re-login to get new token
- Implement token refresh
- Increase expiration time (not recommended)

---

## Testing Security

### Unit Tests

**Test password encoding:**
```java
@Test
void shouldEncodePassword() {
    String raw = "password123";
    String encoded = passwordEncoder.encode(raw);
    
    assertTrue(passwordEncoder.matches(raw, encoded));
    assertNotEquals(raw, encoded);
}
```

**Test JWT generation:**
```java
@Test
void shouldGenerateValidToken() {
    User user = new User(...);
    String token = jwtUtil.generateToken(user);
    
    assertNotNull(token);
    assertEquals(user.getUsername(), jwtUtil.extractUsername(token));
    assertTrue(jwtUtil.validateToken(token, user.getUsername()));
}
```

### Integration Tests

**Test login:**
```java
@Test
void shouldLoginSuccessfully() {
    LoginRequest request = new LoginRequest("admin", "admin123");
    
    ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
        "/api/auth/login", request, AuthResponse.class
    );
    
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody().getToken());
}
```

**Test protected endpoint:**
```java
@Test
void shouldAccessProtectedEndpoint() {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);
    
    ResponseEntity<List> response = restTemplate.exchange(
        "/api/children", HttpMethod.GET, 
        new HttpEntity<>(headers), List.class
    );
    
    assertEquals(HttpStatus.OK, response.getStatusCode());
}
```

---

## Production Checklist

Before deploying to production:

- [ ] Change JWT secret (environment variable)
- [ ] Update CORS allowed origins (production frontend URL)
- [ ] Disable H2 console
- [ ] Enable HTTPS
- [ ] Set secure logging levels
- [ ] Add rate limiting
- [ ] Monitor failed login attempts
- [ ] Implement token refresh
- [ ] Add IP whitelisting (if needed)
- [ ] Set up security headers (HSTS, etc.)
- [ ] Regular security audits
- [ ] Update dependencies regularly

---