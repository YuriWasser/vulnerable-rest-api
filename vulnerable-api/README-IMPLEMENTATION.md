# Vulnerable API Project - Implementation Summary

## ✅ What Has Been Built

I've created a complete **deliberately vulnerable** Spring Boot REST API demonstrating all key OWASP API Security Top 10 vulnerabilities. The project is fully functional and ready for security research.

## 📁 Project Structure

```
vulnerable-api/
├── VULNERABILITIES.md               # Detailed vulnerability documentation
├── TEST_VULNERABILITIES.sh          # Test script with curl commands
├── pom.xml                          # Maven configuration with dependencies
├── src/main/
│   ├── java/com/example/vulnerable_api/
│   │   ├── VulnerableApiApplication.java
│   │   ├── model/
│   │   │   ├── User.java            # User entity (password exposed)
│   │   │   └── Order.java           # Order entity (internal data exposed)
│   │   ├── repository/
│   │   │   ├── UserRepository.java
│   │   │   └── OrderRepository.java
│   │   ├── service/
│   │   │   ├── UserService.java     # Business logic (no authorization checks)
│   │   │   └── OrderService.java    # Business logic (BOLA vulnerabilities)
│   │   ├── controller/
│   │   │   ├── UserController.java  # REST endpoints (vulnerable)
│   │   │   ├── OrderController.java # REST endpoints (vulnerable)
│   │   │   └── AdminController.java # Admin endpoints (no access control)
│   │   └── config/
│   │       ├── SecurityConfig.java  # Weak security (NoOpPasswordEncoder, etc.)
│   │       └── DataLoader.java      # Initial data with sample users/orders
│   └── resources/
│       └── application.properties   # H2 config, verbose errors, debug logging
└── src/test/                        # Test structure
```

## 🔓 Vulnerabilities Implemented

### 1️⃣ **Broken Object Level Authorization (BOLA)** 
- **Where**: `UserController.getUser()`, `OrderController.getOrder()`
- **How**: No verification that requester owns the resource
- **Impact**: Access any user/order by changing ID in URL
- **Example**: User 2 can access User 3's data: `GET /api/users/3`

### 2️⃣ **Broken Authentication**
- **Where**: `SecurityConfig.java` (NoOpPasswordEncoder), `UserService.login()`
- **How**: Plaintext password comparison, basic auth, no JWT tokens
- **Impact**: Passwords stored and compared in plaintext
- **Example**: Login returns password in response

### 3️⃣ **Excessive Data Exposure**
- **Where**: All controllers return full entity objects
- **How**: No DTO classes, password/internal data in responses
- **Impact**: Sensitive data leaks (passwords, internal costs, API keys)
- **Example**: `GET /api/admin/backup-info` returns database credentials

### 4️⃣ **Broken Function Level Authorization**
- **Where**: `AdminController.java` - all methods lack role checks
- **How**: No `@PreAuthorize` or role verification
- **Impact**: Regular users can access admin endpoints and escalate privileges
- **Example**: User can promote themselves: `POST /api/admin/users/2/promote-to-admin`

### 5️⃣ **Security Misconfiguration**
- **Where**: `application.properties`, `SecurityConfig.java`
- **How**: H2 console exposed, verbose errors, debug logging, CORS open, CSRF disabled
- **Impact**: System details exposed, debug interface accessible
- **Example**: H2 console at `/h2-console`, stack traces in errors

## 🚀 Quick Start

### 1. Build the Project
```bash
cd /Users/yuriwasser/Documents/Fontys/Semester\ 4/rest-api-vulnerable/vulnerable-api
mvn clean install
```

### 2. Run the Application
```bash
mvn spring-boot:run
```

Application will start on: **http://localhost:8080**

### 3. Test Vulnerabilities

#### Login
```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john.doe","password":"password123"}'
```

#### BOLA - Access Another User's Data
```bash
curl -u john.doe:password123 http://localhost:8080/api/users/3
```

#### Excessive Data Exposure - See All Passwords
```bash
curl -u john.doe:password123 http://localhost:8080/api/users
```

#### Broken Function Level Authorization - Access Admin Stats
```bash
curl -u john.doe:password123 http://localhost:8080/api/admin/stats
```

#### View Database Credentials
```bash
curl -u john.doe:password123 http://localhost:8080/api/admin/backup-info
```

## 👤 Default Users

| Username    | Password      | Role  | ID |
|-------------|---------------|-------|-----|
| admin       | admin123      | ADMIN | 1   |
| john.doe    | password123   | USER  | 2   |
| jane.smith  | securepass456 | USER  | 3   |

## 🌐 Available Endpoints

### User Management
- `POST /api/users/login` - Login (VULNERABLE: password in response)
- `GET /api/users` - Get all users (VULNERABLE: all passwords exposed)
- `GET /api/users/{id}` - Get user (VULNERABLE: BOLA)
- `POST /api/users` - Create user (VULNERABLE: no authorization)
- `PUT /api/users/{id}` - Update user (VULNERABLE: BOLA, can change role)
- `DELETE /api/users/{id}` - Delete user (VULNERABLE: BOLA)

### Order Management
- `GET /api/orders` - Get all orders (VULNERABLE: internal data)
- `GET /api/orders/{id}` - Get order (VULNERABLE: BOLA)
- `GET /api/orders/user/{userId}` - Get user's orders (VULNERABLE: BOLA)
- `POST /api/orders` - Create order (VULNERABLE: can create for any user)
- `PUT /api/orders/{id}` - Update order (VULNERABLE: BOLA, can modify costs)
- `DELETE /api/orders/{id}` - Delete order (VULNERABLE: BOLA)

### Admin Endpoints (Should be protected but aren't!)
- `GET /api/admin/stats` - System statistics
- `GET /api/admin/logs` - System logs
- `GET /api/admin/backup-info` - **Credentials exposed!**
- `POST /api/admin/reset-system` - Reset entire system
- `POST /api/admin/config/update` - Update system configuration
- `POST /api/admin/users/{userId}/promote-to-admin` - Grant admin access
- `POST /api/admin/security/disable-mfa` - Disable MFA

### Debug Endpoints
- `GET /h2-console` - H2 database console (VULNERABILITY: exposed debug interface)

## 📊 Database

- **Type**: H2 in-memory database
- **Console**: http://localhost:8080/h2-console
- **Driver**: org.h2.Driver
- **URL**: jdbc:h2:mem:testdb
- **User**: sa
- **Password**: (empty)

## 📚 Documentation Files

- **VULNERABILITIES.md** - Comprehensive vulnerability guide with testing examples
- **TEST_VULNERABILITIES.sh** - Shell script with all test curl commands

## 🛠️ Technology Stack

- **Java**: 17+
- **Spring Boot**: 3.5.13
- **Spring Security**: 6.2.17
- **Spring Data JPA**: For database operations
- **H2 Database**: In-memory for testing
- **Maven**: Build and dependency management
- **Tomcat**: Embedded web server

## 🔐 Security Issues by Component

### Model Layer
- ❌ User.java: Plaintext passwords exposed
- ❌ Order.java: Internal metrics exposed

### Service Layer
- ❌ UserService: No authorization checks in any method
- ❌ OrderService: BOLA in all retrieval/modification methods

### Controller Layer
- ❌ All controllers: Return sensitive data
- ❌ No role-based authorization
- ❌ Admin endpoints: Completely open

### Configuration
- ❌ SecurityConfig: NoOpPasswordEncoder (plaintext!)
- ❌ CORS: Allows all origins
- ❌ CSRF: Disabled
- ❌ Error handling: Verbose error messages

### Properties
- ❌ H2 console: Enabled
- ❌ Error details: Full stack traces
- ❌ Logging: DEBUG level

## 💡 How to Use for Research

1. **Study the vulnerabilities** - Read the code comments explaining each issue
2. **Review VULNERABILITIES.md** - Understand the security risks
3. **Test all endpoints** - Use the provided curl commands
4. **Create a secure branch** - Fix vulnerabilities one by one
5. **Document the fixes** - Compare before/after implementations
6. **Present findings** - Use this as basis for security research

## 📝 Code Comments

Every vulnerability is clearly marked with comments like:
```java
// VULNERABILITY: Broken Object Level Authorization
// Description of the issue
```

This makes it easy to identify and understand each security flaw.

## ⚠️ Important Notes

- ✅ This API is intentionally vulnerable - perfect for learning
- ✅ All vulnerabilities are clearly documented
- ✅ Can be run standalone with no external dependencies
- ✅ H2 database automatically initialized with test data
- ✅ Ready for curl, Postman, or automated testing

##❌ What NOT to Do

- ❌ Do NOT use this code in production
- ❌ Do NOT expose this API to the internet
- ❌ Do NOT use plaintext passwords in real apps
- ❌ Do NOT disable security features like CSRF protection
- ❌ Do NOT expose NoOpPasswordEncoder like in the code

## 🚨 Security Fixes Coming

This vulnerable API serves as the baseline. Your next steps should be:

1. **Authentication**: Implement bcrypt password hashing + JWT tokens
2. **Authorization**: Add proper object-level access control
3. **Data Exposure**: Create DTOs to limit returned fields
4. **Function Auth**: Use @PreAuthorize annotations on admin endpoints
5. **Misconfiguration**: Remove debug endpoints, limit verbose errors

## 📖 Related Documentation

Inside the project:
- [VULNERABILITIES.md](VULNERABILITIES.md) - Full vulnerability documentation
- [TEST_VULNERABILITIES.sh](TEST_VULNERABILITIES.sh) - Testing guide

## ✨ Key Features

✅ Fully functional Spring Boot 3 application
✅ All OWASP API Top 10 vulnerabilities included
✅ Clear code comments explaining each issue
✅ Pre-loaded test data and users
✅ H2 in-memory database (no setup needed)
✅ Complete REST API with 3 entity types
✅ Sample endpoints demonstrating each vulnerability
✅ Ready for Postman or curl testing
✅ Maven build system

---

**Happy hacking and learning! 🔐**

Remember: Understanding vulnerabilities is the first step to building secure systems.
