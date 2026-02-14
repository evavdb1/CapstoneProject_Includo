# INCLUDO - DataInitializer Documentation

## Overview

**DataInitializer** runs automatically on application startup to create essential default data.

---

## What It Creates

### 1. Default Schools (Always)

Three schools are created automatically:

| Name | Address                          | Phone        | Email              |
|------|----------------------------------|--------------|--------------------|
| School Zee | Zeedijk 1, 8030 Blankenberge     | 050 12 34 56 | info@schoolzee.be  |
| School Stad | Markt 1, 8000 Brugge             | 050 78 91 01 | info@schoolstad.be |
| School Dorp | Dorpsstraat 1, 8020 Ruddervoorde | 050 11 21 31 | info@schooldorp.be |

**Note:** If schools already exist, they are not recreated.

---

### 2. Admin User (Always)

One admin user is created automatically:

| Field | Default Value  | Configurable |
|-------|----------------|--------------|
| Username | admin          | Yes |
| Password | admin123       | Yes |
| Email | eva@includo.be | Yes |
| Role | ADMIN          | No |
| School | None           | No |

**⚠️ IMPORTANT:** Change the default password in production!

---

### 3. Sample Users (Optional)

If enabled via `app.init.create-sample-data=true`, creates test users:

| Username   | Password | Role | School | Access |
|------------|----------|------|--------|--------|
| jonivdb    | password123 | LEERONDERSTEUNER | None | All schools |
| zlk01      | password123 | ZORGLEERKRACHT | School Zee | School Zee only |
| lk01       | password123 | LEERKRACHT | School Zee | School Zee only |
| dir01      | password123 | DIRECTEUR | School Zee | School Zee only (view) |
| clb01      | password123 | CLB | None | All schools (view) |
| schoolStad | password123 | SCHOOL | School Stad | School Stad only (view) |
| lk02       | password123 | LEERKRACHT | School Stad | School Stad only |

**All sample users have password:** `password123`

---

## Configuration

### application.properties

```properties
# DATA INITIALIZATION
# Create sample users for testing
app.init.create-sample-data=false

# Admin user credentials
app.init.admin.username=admin
app.init.admin.password=admin123
app.init.admin.email=admin@includo.be
```

---

## Environment-Specific Configuration

### Development (application-dev.properties)

```properties
# Create sample data for testing
app.init.create-sample-data=true

# Use default admin credentials
app.init.admin.username=admin
app.init.admin.password=admin123
```

**Result:** Creates all schools, admin, AND sample users

---

### Production (application-prod.properties)

```properties
# Do NOT create sample data
app.init.create-sample-data=false

# Use environment variables for security
app.init.admin.username=${ADMIN_USERNAME:admin}
app.init.admin.password=${ADMIN_PASSWORD}
app.init.admin.email=${ADMIN_EMAIL:admin@includo.be}
```

**Environment Variables:**
```bash
export ADMIN_USERNAME=admin
export ADMIN_PASSWORD=SecurePassword123!
export ADMIN_EMAIL=admin@yourschool.be
```

**Result:** Creates only schools and admin (with secure password)

---

## How It Works

### Execution Flow

```
Application Starts
    ↓
DataInitializer.run() executes
    ↓
Step 1: createDefaultSchools()
    ├─ Check if "School Zee" exists
    ├─ If not, create it
    └─ Repeat for "School Stad" and "School Dorp"
    ↓
Step 2: createAdminUser()
    ├─ Check if admin username exists
    ├─ If not, create admin with hashed password
    └─ Log credentials
    ↓
Step 3: createSampleUsers() (if enabled)
    ├─ Get School Zee and School Stad
    ├─ Create LEERONDERSTEUNER (no school)
    ├─ Create ZORGLEERKRACHT (School Zee)
    ├─ Create LEERKRACHT (School Zee)
    ├─ Create DIRECTEUR (School Zee)
    ├─ Create CLB (no school)
    ├─ Create SCHOOL (School Stad)
    └─ Create LEERKRACHT (School Stad)
    ↓
Application Ready
```

---

## Console Output

### Example Log Output

```
*** Starting Data Initialization... ***
Creating default schools...
Created school: School Zee
Created school: School Stad
Created school: School Dorp
Schools: 3 created, 0 already existed

Creating admin user...
  Created admin user
  Username: admin
  Password: admin123 (CHANGE THIS IN PRODUCTION!)
  Email: eva@includo.be

Creating sample users for testing...
Created LEERONDERSTEUNER: jonivdb
Created ZORGLEERKRACHT: zlk01 (School Zee)
Created LEERKRACHT: lk01 (School Zee)
Created DIRECTEUR: dir01 (School Zee)
Created CLB: clb01
Created SCHOOL: schoolStad (School Stad)
Created LEERKRACHT: lk02 (School Stad)
Sample users: 7 created
Default password for all sample users: password123

*** Data Initialization complete ***
```

---

## First-Time Setup

### 1. Start Application

```bash
mvn spring-boot:run
```

OR

```bash
java -jar includo-0.0.1-SNAPSHOT.jar
```

### 2. Check Logs

Look for "Data Initialization complete" in console

### 3. Login

```bash
POST http://localhost:8080/api/auth/login
{
  "username": "admin",
  "password": "admin123"
}
```

### 4. Test Sample Users (if enabled)

```bash
# LEERONDERSTEUNER (sees all schools)
POST http://localhost:8080/api/auth/login
{
  "username": "jonivdb",
  "password": "password123"
}

# LEERKRACHT (sees only School Zee)
POST http://localhost:8080/api/auth/login
{
  "username": "lk01",
  "password": "password123"
}
```

---

## Idempotency

**DataInitializer is idempotent** - it's safe to run multiple times:

- Schools: Only created if they don't exist (checked by name)
- Admin: Only created if username doesn't exist
- Sample users: Only created if username doesn't exist

**Result:** Restarting the application won't create duplicates!

---

## Customization

### Add More Default Schools

Edit `createDefaultSchools()`:

```java
String[] schoolNames = {
    "School Zee", 
    "School Stad", 
    "School Dorp",
};
```

### Change Admin Credentials

Option 1: Edit application.properties
```properties
app.init.admin.username=myadmin
app.init.admin.password=MySecurePass123
```

### Add More Sample Users

Edit `createSampleUsers()`:

```java
if (!userRepository.existsByUsername("new.user")) {
    User newUser = createUser(
        "new.user",
        "new@school.be",
        "New",
        "User",
        UserRole.LEERKRACHT,
        schoolZee
    );
    userRepository.save(newUser);
    logger.info("Created NEW USER: new.user");
    created++;
}
```

---

## Disabling Data Initialization

### Option 1: Disable Component

Comment out `@Component` annotation:

```java
// @Component  // Disabled
public class DataInitializer implements CommandLineRunner {
```

### Option 2: Conditional Execution

Add property check:

```java
@Value("${app.init.enabled:true}")
private boolean initEnabled;

@Override
public void run(String... args) throws Exception {
    if (!initEnabled) {
        logger.info("Data initialization disabled");
        return;
    }
    // ... rest of code
}
```

Then in application.properties:
```properties
app.init.enabled=false
```

---

## Production Checklist

Before deploying to production:

- [ ] Set `app.init.create-sample-data=false`
- [ ] Change admin password (use environment variable)
- [ ] Use strong password (min 12 characters, mixed case, numbers, symbols)
- [ ] Set admin email to real email address
- [ ] Verify schools match your actual schools
- [ ] Test admin login after deployment
- [ ] Delete or disable sample users if they exist
- [ ] Review logs for successful initialization
- [ ] Document admin credentials securely

---

## Troubleshooting

### Issue: "School already exists" but I don't see it

**Cause:** Database has old data from previous run

**Solution:**
```bash
# For H2 (development)
# Just restart - H2 is in-memory

# For MySQL (production)
DROP DATABASE includo;
CREATE DATABASE includo;
# Then restart application
```

### Issue: Admin user not created

**Check:**
1. Logs show "Admin user already exists"
2. Database has user with that username
3. Try different username in properties

### Issue: Sample users not created

**Check:**
1. `app.init.create-sample-data=true` is set
2. Schools exist (created in Step 1)
3. Logs show "Creating sample users for testing..."

### Issue: Wrong password for admin

**Cause:** Password was changed after initial creation

**Solution:**
1. Delete admin user from database
2. Restart application
3. OR use password reset endpoint (if implemented)

---

## Security Best Practices

### Development
 Use default credentials  
 Enable sample data  
 Log passwords to console

### Production
 Use environment variables  
 Disable sample data  
 Use strong passwords (12+ chars)  
 Don't log passwords  
 Change default admin password immediately  
 Consider MFA for admin accounts

---

## Testing Data Initialization

### Unit Test Example

```java
@Test
void shouldCreateDefaultSchools() {
    dataInitializer.run();
    
    assertTrue(schoolRepository.existsByName("School Zee"));
    assertTrue(schoolRepository.existsByName("School Stad"));
    assertTrue(schoolRepository.existsByName("School Dorp"));
}

@Test
void shouldCreateAdminUser() {
    dataInitializer.run();
    
    Optional<User> admin = userRepository.findByUsername("admin");
    assertTrue(admin.isPresent());
    assertEquals(UserRole.ADMIN, admin.get().getRole());
    assertNull(admin.get().getSchool());
}
```

---
