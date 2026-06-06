# Vulnerable Spring Boot REST API - OWASP API Security Top 10 Demo

This is a **deliberately vulnerable** Spring Boot REST API built for cybersecurity research and education. It demonstrates common vulnerabilities from the OWASP API Security Top 10 list.

⚠️ **WARNING**: This API is intentionally insecure. Do NOT use this code in production or as a reference for real applications!

## Features

- **Spring Boot 3.5** with Spring Security (intentionally misconfigured)
- **H2 in-memory database** for easy testing
- **Maven** build system
- **Hardcoded users** with admin and regular roles
- **Sample data** with users and orders pre-loaded
- All vulnerabilities clearly **commented in code**

## Vulnerabilities Demonstrated

### 1. **Broken Object Level Authorization (BOLA)** - OWASP #1
Users can access other users' data by changing an ID in the URL. No verification that the requester owns the resource.

**Vulnerable Endpoints:**
- `GET /api/users/{id}` - Access any user's full data including password
- `GET /api/orders/{id}` - Access any order without ownership check
- `GET /api/orders/user/{userId}` - View all orders for any user
- `PUT /api/users/{id}` - Update any user's data
- `PUT /api/orders/{id}` - Modify any order

**Test BOLA Vulnerability:**
```bash
# Login as user 1
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john.doe","password":"password123"}'

# Access other user's data (user 3)
curl -u john.doe:password123 http://localhost:8080/api/users/3

# You'll see the response includes user 3's full data including password!
```

### 2. **Broken Authentication** - OWASP #2
Weak or missing token validation. Passwords stored in plaintext.

**Issues:**
- No JWT tokens or proper token validation
- Plaintext password comparison (NoOpPasswordEncoder)
- Login endpoint returns password in response
- No password hashing
- Basic authentication used (no proper OAuth2/JWT)

**Test Broken Authentication:**
```bash
# Login and observe password exposed in response
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john.doe","password":"password123"}'

# Response shows the password field in plaintext!
```

### 3. **Excessive Data Exposure** - OWASP #3
API returns more data than needed, including sensitive fields like passwords and internal metrics.

**Exposed Sensitive Fields:**
- User passwords in responses
- Internal order costs and profit margins
- Internal notes and business logic details
- System statistics from admin endpoints
- Database credentials and API keys in `/api/admin/backup-info`

**Test Excessive Data Exposure:**
```bash
# Get user data - password is exposed
curl -u john.doe:password123 http://localhost:8080/api/users/1

# Get order data - internal costs and profit margins exposed
curl -u john.doe:password123 http://localhost:8080/api/orders/1

# Get all users - all passwords visible
curl -u john.doe:password123 http://localhost:8080/api/users
```

### 4. **Broken Function Level Authorization** - OWASP #5
Regular users can access admin-only endpoints without restrictions.

**Vulnerable Admin Endpoints (should be admin-only but aren't):**
- `GET /api/admin/stats` - System statistics
- `GET /api/admin/logs` - System logs
- `POST /api/admin/reset-system` - Reset entire system
- `GET /api/admin/backup-info` - Sensitive backup and credentials info
- `POST /api/admin/config/update` - Modify system configuration
- `POST /api/admin/users/{userId}/promote-to-admin` - Grant admin rights to any user
- `POST /api/admin/security/disable-mfa` - Disable MFA for any user

**Test Broken Function Level Authorization:**
```bash
# Any authenticated user can access admin endpoints!
curl -u john.doe:password123 http://localhost:8080/api/admin/stats

# Regular user can promote themselves to admin!
curl -u john.doe:password123 \
  -X POST http://localhost:8080/api/admin/users/2/promote-to-admin

# Can view system logs and database credentials!
curl -u john.doe:password123 http://localhost:8080/api/admin/backup-info
```

### 5. **Security Misconfiguration** - OWASP #6

**Issues:**
- H2 console exposed at `/h2-console` (debug interface)
- Stack traces exposed in error responses
- Verbose error messages revealing system details
- Debug logging enabled (Spring Security DEBUG level)
- CORS misconfiguration allowing all origins
- CSRF protection disabled
- No rate limiting or request throttling
- Default/weak credentials
- Detailed error including application stacktrace

**Test Security Misconfiguration:**
```bash
# Access H2 console (in browser)
http://localhost:8080/h2-console

# Trigger an error to see stack trace
curl -u john.doe:password123 http://localhost:8080/api/users/999

# Response contains full stack trace and error details
```

## Startup Instructions

### Prerequisites
- Java 17+
- Maven 3.6+

### Build and Run

```bash
# Navigate to project directory
cd vulnerable-api

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Application will start on http://localhost:8080
```

### Stopping the Server
Press `Ctrl+C` in the terminal where the application is running.

## Default Credentials

The database is initialized with these users:

| Username      | Password        | Role  | Email                    | User ID |
|---------------|-----------------|-------|--------------------------|---------|
| admin         | admin123        | ADMIN | admin@company.com        | 1       |
| john.doe      | password123     | USER  | john.doe@example.com     | 2       |
| jane.smith    | securepass456   | USER  | jane.smith@example.com   | 3       |

## API Endpoints

### Users Endpoints
- `POST /api/users/login` - Login with username/password
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get specific user by ID
- `POST /api/users` - Create new user
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### Orders Endpoints
- `GET /api/orders` - Get all orders
- `GET /api/orders/{id}` - Get specific order by ID
- `GET /api/orders/user/{userId}` - Get user's orders
- `POST /api/orders` - Create new order
- `PUT /api/orders/{id}` - Update order
- `DELETE /api/orders/{id}` - Delete order

### Admin Endpoints (Should be protected but aren't!)
- `GET /api/admin/stats` - View system statistics
- `GET /api/admin/logs` - View system logs
- `GET /api/admin/backup-info` - View backup and credentials
- `POST /api/admin/reset-system` - Reset system
- `POST /api/admin/config/update` - Update configuration
- `POST /api/admin/users/{userId}/promote-to-admin` - Promote user to admin
- `POST /api/admin/security/disable-mfa` - Disable MFA

## Testing with Postman

1. **Import the API**: You can test endpoints directly in Postman
2. **Enable Basic Auth**: Set username and password for authenticated requests
3. **Test BOLA**: Change user/order IDs in URL to access other users' data
4. **Test Authorization**: Try accessing admin endpoints as regular users

## Testing with cURL

### 1. Login
```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john.doe","password":"password123"}'
```

### 2. Access Another User's Data (BOLA)
```bash
curl -u john.doe:password123 \
  http://localhost:8080/api/users/3
```

### 3. Access All Users (Excessive Data Exposure)
```bash
curl -u john.doe:password123 \
  http://localhost:8080/api/users
```

### 4. Access Admin Endpoint (Broken Function Level Authorization)
```bash
curl -u john.doe:password123 \
  http://localhost:8080/api/admin/stats
```

### 5. View Orders (BOLA - access other user's orders)
```bash
curl -u john.doe:password123 \
  http://localhost:8080/api/orders/user/3
```

### 6. Create Order for Another User (BOLA)
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -u john.doe:password123 \
  -d '{
    "userId": 3,
    "orderNumber": "ORD-999",
    "totalAmount": 1000.00,
    "status": "PENDING"
  }'
```

### 7. Modify Internal Cost (Privilege Escalation)
```bash
curl -X PUT http://localhost:8080/api/orders/1 \
  -H "Content-Type: application/json" \
  -u john.doe:password123 \
  -d '{
    "internalCost": 10.00
  }'
```

## H2 Console Access

Access the H2 database console at:
```
http://localhost:8080/h2-console
```

**VULNERABILITY**: This debug console is exposed! Should only be on development/test, never in production.

**Console Settings:**
- **Driver Class**: org.h2.Driver
- **JDBC URL**: jdbc:h2:mem:testdb
- **User Name**: sa
- **Password**: (empty)

## Code Structure

```
src/main/java/com/example/vulnerable_api/
├── VulnerableApiApplication.java
├── model/
│   ├── User.java
│   └── Order.java
├── repository/
│   ├── UserRepository.java
│   └── OrderRepository.java
├── service/
│   ├── UserService.java
│   └── OrderService.java
├── controller/
│   ├── UserController.java
│   ├── OrderController.java
│   └── AdminController.java
└── config/
    ├── SecurityConfig.java
    └── DataLoader.java
```

## Key Vulnerability Locations in Code

| Vulnerability | File | Component |
|---|---|---|
| BOLA | UserController.java:51 | `getUser()` method |
| BOLA | OrderController.java:41 | `getOrder()` method |
| Excessive Data Exposure | UserService.java | `getAllUsers()` method |
| Excessive Data Exposure | Order.java | Fields `internalCost`, `profitMargin` |
| Broken Authentication | SecurityConfig.java:32 | `NoOpPasswordEncoder()` |
| Broken Function Level Auth | AdminController.java | All methods lack role checks |
| Security Misconfiguration | application.properties | H2 console enabled |
| Security Misconfiguration | SecurityConfig.java | CORS misconfiguration |

## Research and Study Guide

This API is designed to help you understand OWASP API Security Top 10 vulnerabilities:

1. **Identify** each vulnerability in the code
2. **Understand** why it's dangerous
3. **Document** the impact
4. **Create a fix** for each issue
5. **Verify** the fix in a secure branch
6. **Compare** before/after security

## Next Steps

After thoroughly testing these vulnerabilities, you can:

1. Create a `secure` branch
2. Fix vulnerabilities one by one
3. For each fix:
   - Add proper authorization checks
   - Implement password hashing
   - Use JWT tokens instead of basic auth
   - Implement DTO classes to control data exposure
   - Add role-based access control
   - Remove debug endpoints
4. Document the changes
5. Verify exploits no longer work

## Disclaimers

⚠️ **This code is intentionally vulnerable for educational purposes only.**
⚠️ **Do NOT use patterns from this project in production applications.**
⚠️ **Do NOT expose this API to the internet.**
⚠️ **Use this only in controlled, isolated testing environments.**

## Security Notes

For a real, secure API implementation, you should:

- Use bcrypt or Argon2 for password hashing
- Implement JWT tokens with proper expiration
- Add role-based access control (RBAC)
- Implement request rate limiting
- Use HTTPS/TLS for all communication
- Validate and sanitize all inputs
- Implement CSRF protection
- Use DTO classes to prevent over-exposure
- Remove debug endpoints and verbose logging
- Implement comprehensive logging and monitoring
- Regular security audits and penetration testing

## References

- [OWASP API Security Top 10](https://owasp.org/www-project-api-security/)
- [Spring Security Documentation](https://spring.io/projects/spring-security)
- [OWASP Authentication Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html)

---

Happy researching and learning! Remember: breaking security is how we learn to build it properly.
