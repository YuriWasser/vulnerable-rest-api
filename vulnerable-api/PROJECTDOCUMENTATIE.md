# Vulnerable REST API - Projectdocumentatie

## 1. Projectoverzicht

Dit project is een **intentioneel kwetsbare Spring Boot REST API** die is ontworpen voor educatieve doeleinden in het domein van cybersecurity. Het demonhtreet diverse beveiligingsproblemen uit de OWASP API Security Top 10 lijst.

**Doel:** Het project demonstreert hoe veel voorkomende beveiligingsfouten ontstaan in REST APIs en hoe deze kunnen worden misbruikt.

**Waarschuwing:** Dit project mag NOOIT gebruikt worden in productieomgevingen. Alle beveiligingsproblemen zijn opzettelijk ingevoerd.

---

## 2. Technologie Stack

| Component | Versie |
|-----------|--------|
| **Framework** | Spring Boot 3.5.13 |
| **Security** | Spring Security |
| **Database** | H2 (in-memory) |
| **Build Tool** | Maven |
| **Java** | 17+ |
| **ORM** | Spring Data JPA / Hibernate |

---

## 3. Projectstructuur

```
vulnerable-api/
├── src/main/java/com/example/vulnerable_api/
│   ├── VulnerableApiApplication.java          (Main entry point)
│   ├── model/
│   │   ├── User.java                          (User entity)
│   │   └── Order.java                         (Order entity)
│   ├── repository/
│   │   ├── UserRepository.java                (User database access)
│   │   └── OrderRepository.java               (Order database access)
│   ├── service/
│   │   ├── UserService.java                   (Business logic users)
│   │   └── OrderService.java                  (Business logic orders)
│   ├── controller/
│   │   ├── UserController.java                (User REST endpoints)
│   │   ├── OrderController.java               (Order REST endpoints)
│   │   ├── AdminController.java               (Admin endpoints - onbeschermd)
│   │   └── DebugController.java               (Debug endpoints)
│   └── config/
│       ├── SecurityConfig.java                (Spring Security setup)
│       ├── JwtUtil.java                       (JWT token handling)
│       ├── JwtFilter.java                     (JWT authentication filter)
│       ├── CustomUserDetailsService.java      (User authentication)
│       └── DataLoader.java                    (Initiële test data)
├── src/main/resources/
│   └── application.properties                 (Application configuration)
└── pom.xml                                    (Maven dependencies)
```

---

## 4. Kerncomponenten

### 4.1 Model Layer

#### **User.java**
- Entiteit die gebruikers vertegenwoordigt
- **Kwetsbaarheid:** Wachtwoord veld is zichtbaar in API responses (Excessive Data Exposure)
- Bevat velden: id, username, password, email, fullName, role, phone, address

#### **Order.java**
- Entiteit die bestellingen vertegenwoordigt
- **Kwetsbaarheid:** Interne kostenprijzen en winstmarges worden blootgesteld
- Bevat velden: id, userId, product, quantity, totalCost, internalCost, internalNotes

### 4.2 Repository Layer

#### **UserRepository & OrderRepository**
- Interfaces die JpaRepository extenden
- Bieden database access methoden
- Geen beveiligingschecks in deze laag

### 4.3 Service Layer

#### **UserService.java**
Verantwoordelijk voor gebruikersgerelateerde businesslogica:
- `login(username, password)` - Plaintext password verificatie
- `getUserById(id)` - Geen eigenaarschapscontrole (BOLA vulnerability)
- `getAllUsers()` - Retourneert alle gebruikers inclusief wachtwoorden
- `createUser(user)` - Geen validatie of autorisatie checks
- `updateUser(id, user)` - Elke gebruiker kan elke andere gebruiker updaten
- `deleteUser(id)` - Geen eigenaarschapscontrole

#### **OrderService.java**
Verantwoordelijk voor bestellingsgerelateerde businesslogica:
- `getOrderById(id)` - Geen eigenaarschapscontrole
- `getOrdersByUserId(userId)` - Elke gebruiker kan orders van anderen zien
- `createOrder(order)` - Kan bestellingen voor andere gebruikers maken
- `updateOrder(id, order)` - Kan bestellingen van anderen wijzigen
- `deleteOrder(id)` - Geen eigenaarschapscontrole

### 4.4 Controller Layer

#### **UserController.java**
Endpoints voor gebruikerbeheer:
- `POST /api/users/login` - Inloggen (KWETSBAAR: wachtwoord in response)
- `GET /api/users` - Alle gebruikers opvragen
- `GET /api/users/{id}` - Specifieke gebruiker (BOLA vulnerability)
- `POST /api/users` - Nieuwe gebruiker aanmaken
- `PUT /api/users/{id}` - Gebruiker updaten (BOLA)
- `DELETE /api/users/{id}` - Gebruiker verwijderen (BOLA)

#### **OrderController.java**
Endpoints voor bestellingbeheer:
- `GET /api/orders` - Alle bestellingen
- `GET /api/orders/{id}` - Specifieke bestelling (BOLA)
- `GET /api/orders/user/{userId}` - Bestellingen per gebruiker (BOLA)
- `POST /api/orders` - Bestelling aanmaken
- `PUT /api/orders/{id}` - Bestelling wijzigen (BOLA)
- `DELETE /api/orders/{id}` - Bestelling verwijderen (BOLA)

#### **AdminController.java**
Admin-endpoints (GEEN beveiligingschecks!):
- `GET /api/admin/stats` - Systeemstatistieken
- `GET /api/admin/logs` - Systeeemlogs
- `GET /api/admin/backup-info` - Databasegegevens en credentials
- `POST /api/admin/reset-system` - Systeem resetten
- `POST /api/admin/config/update` - Configuratie wijzigen
- `POST /api/admin/users/{userId}/promote-to-admin` - Gebruiker promoveren naar admin
- `POST /api/admin/security/disable-mfa` - MFA uitschakelen

### 4.5 Config Layer

#### **SecurityConfig.java**
- `NoOpPasswordEncoder` gebruikt (wachtwoorden ongecodeerd)
- CSRF bescherming uitgeschakeld
- CORS voor alle origins opengesteld
- HTTP Basic Authentication ingesteld
- H2 console geactiveerd (/h2-console)
- Debug logging ingeschakeld

#### **DataLoader.java**
Laadt test data bij applicatie start:
- Admin user: admin / admin123
- Normale users: john.doe / password123, jane.smith / securepass456
- Sample orders gekoppeld aan gebruikers

#### **JwtUtil.java & JwtFilter.java**
JWT token handling (aanwezig maar niet optimaal beschermd)

#### **CustomUserDetailsService.java**
Implementeert UserDetailsService voor Spring Security

---

## 5. Kwetsbaarheidsoverzicht

### 5.1 OWASP #1: Broken Object Level Authorization (BOLA)

**Wat:** Gebruikers kunnen resources van anderen benaderen zonder eigenaarschapscontrole

**Waar:**
- UserController: `getUser()`, `updateUser()`, `deleteUser()`
- OrderController: `getOrder()`, `updateOrder()`, `deleteOrder()`, `getOrdersByUserId()`

**Voorbeeld:**
```
Gebruiker 2 kan dit doen:
GET /api/users/3                    → Ziet gegevens van gebruiker 3
PUT /api/users/3                    → Wijzigt gegevens van gebruiker 3
DELETE /api/users/3                 → Verwijdert gebruiker 3
```

**Impact:** Compleet datavirus, privacy schending, ongeautoriseerde wijzigingen

---

### 5.2 OWASP #2: Broken Authentication

**Wat:** Zwakke of ontbrekende authenticatie mechanismes

**Waar:**
- `SecurityConfig.java`: NoOpPasswordEncoder
- `UserService.login()`: Plaintext wachtwoord vergelijking
- `UserController.login()`: Retourneert wachtwoord in response

**Details:**
- Geen wachtwoordhashing
- Geen JWT of sessiebeheer
- Inloggegevens via Basic Auth (Base64 gecodeerd, niet echt beveiligd)
- Geen rate limiting op login endpoint

**Voorbeeld:**
```
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john.doe","password":"password123"}'

Response bevat het wachtwoord: "password":"password123"
```

---

### 5.3 OWASP #3: Excessive Data Exposure

**Wat:** API geeft meer data terug dan nodig

**Blootgestelde gevoelige velden:**
- User entity: `password`, `email`, `phone`, `address`
- Order entity: `internalCost`, `internalNotes`, `internalProfit`
- Admin endpoints: Databasegegevens, API keys, credentials

**Voorbeeld:**
```
GET /api/users          → Alle users met wachtwoorden
GET /api/users/1        → Compleet user object incl. password
GET /api/orders/1       → Order met interne kostprijzen
GET /api/admin/backup-info  → Databasecredentials
```

**Impact:** Sensibele data compomise, interne bedrijfslogica zichtbaar

---

### 5.4 OWASP #5: Broken Function Level Authorization

**Wat:** Reguliere gebruikers kunnen admin-endpoints benaderen

**Onbeschermd:**
- Alle endpoints in `AdminController.java`
- Geen `@PreAuthorize` of role checks
- Geen autorisatie in service laag

**Voorbeeld:**
```
Gebruiker 2 (normal user) kan dit doen:
GET /api/admin/stats                → Systeemstatistieken zien
GET /api/admin/backup-info          → Credentials zien
POST /api/admin/users/2/promote-to-admin  → Zichzelf admin maken!
POST /api/admin/reset-system        → Hele systeem resetten
```

---

### 5.5 OWASP #6: Security Misconfiguration

**Wat:** Verkeerde beveiligingsinstellingen

**Details:**
- H2 console blootgesteld op `/h2-console`
- Stack traces in error responses
- Verbose error messages
- Debug logging ingeschakeld
- CSRF bescherming uitgeschakeld
- CORS voor alle origins open
- Standaard credentials in code
- Geen HTTPS enforcement

**Voorbeelden:**
```
http://localhost:8080/h2-console  → Database console toegankelijk
GET /api/users/999 → Stack trace in error response
```

---

## 6. Default Gebruikers

| Username   | Password     | Role  | ID | Email |
|-----------|--------------|-------|----|-------|
| admin     | admin123     | ADMIN | 1  | admin@example.com |
| john.doe  | password123  | USER  | 2  | john@example.com |
| jane.smith| securepass456| USER  | 3  | jane@example.com |

---

## 7. Hoe te Starten

### Vereisten:
- Java 17 of hoger
- Maven 3.6 of hoger
- Terminal/Command Prompt

### Stappen:

#### 1. Project bouwen:
```bash
cd /path/to/vulnerable-api
mvn clean install
```

#### 2. Applicatie starten:
```bash
mvn spring-boot:run
```

De applicatie start op: **http://localhost:8080**

---

## 8. API Endpoints Overzicht

### User Management

| Methode | Endpoint | Beschrijving | Kwetsbaarheid |
|---------|----------|--------------|---------------|
| POST | /api/users/login | Inloggen | Broken Authentication, Excessive Data Exposure |
| GET | /api/users | Alle users | Excessive Data Exposure |
| GET | /api/users/{id} | User details | BOLA, Excessive Data Exposure |
| POST | /api/users | Nieuwe user | Broken Authorization |
| PUT | /api/users/{id} | User updaten | BOLA |
| DELETE | /api/users/{id} | User verwijderen | BOLA |

### Order Management

| Methode | Endpoint | Beschrijving | Kwetsbaarheid |
|---------|----------|--------------|---------------|
| GET | /api/orders | Alle orders | Excessive Data Exposure |
| GET | /api/orders/{id} | Order details | BOLA |
| GET | /api/orders/user/{userId} | User orders | BOLA |
| POST | /api/orders | Order maken | Broken Authorization |
| PUT | /api/orders/{id} | Order updaten | BOLA |
| DELETE | /api/orders/{id} | Order verwijderen | BOLA |

### Admin Endpoints (Onbeschermd!)

| Methode | Endpoint | Beschrijving |
|---------|----------|--------------|
| GET | /api/admin/stats | System stats |
| GET | /api/admin/logs | System logs |
| GET | /api/admin/backup-info | Database credentials |
| POST | /api/admin/reset-system | Systeem resetten |
| POST | /api/admin/config/update | Config wijzigen |
| POST | /api/admin/users/{userId}/promote-to-admin | User promoveren |
| POST | /api/admin/security/disable-mfa | MFA uitschakelen |

### Debug Endpoints

| Endpoint | Beschrijving |
|----------|--------------|
| /h2-console | H2 database console (blootgesteld!) |

---

## 9. Test Voorbeelden

### 9.1 BOLA Vulnerability Testen

```bash
# Stap 1: Inloggen als john.doe
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john.doe","password":"password123"}'

# Stap 2: Gegevens van andere gebruiker opvragen (user 3)
curl -u john.doe:password123 http://localhost:8080/api/users/3

# Stap 3: Gegevens van ander wijzigen
curl -u john.doe:password123 -X PUT http://localhost:8080/api/users/3 \
  -H "Content-Type: application/json" \
  -d '{"username":"jane.smith","role":"ADMIN"}'
```

### 9.2 Broken Function Level Authorization

```bash
# Reguliere user kan admin endpoints benaderen:
curl -u john.doe:password123 http://localhost:8080/api/admin/stats

# Zichzelf promoveren naar admin:
curl -u john.doe:password123 -X POST \
  http://localhost:8080/api/admin/users/2/promote-to-admin

# Database credentials zien:
curl -u john.doe:password123 http://localhost:8080/api/admin/backup-info
```

### 9.3 Excessive Data Exposure

```bash
# Alle wachtwoorden zichtbaar:
curl -u john.doe:password123 http://localhost:8080/api/users

# Interne kostprijzen zichtbaar:
curl -u john.doe:password123 http://localhost:8080/api/orders

# Credentials in admin response:
curl -u john.doe:password123 http://localhost:8080/api/admin/backup-info
```

---

## 10. Codestructuur Details

### User.java Structuur:
```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String username;
    private String password;        // VULNERABILITY: Exposed
    private String email;
    private String fullName;
    private String role;            // "USER" or "ADMIN"
    private String phone;
    private String address;
    
    // Getters and Setters
}
```

### Order.java Structuur:
```java
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId;
    private String product;
    private int quantity;
    private double totalCost;
    private double internalCost;    // VULNERABILITY: Exposed
    private String internalNotes;   // VULNERABILITY: Exposed
    
    // Getters and Setters
}
```

---

## 11. SecurityConfig Analyse

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    // VULNERABILITY: NoOpPasswordEncoder - geen hashing!
    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }
    
    // VULNERABILITY: HTTP Basic Auth - onveilig
    http.httpBasic()
    
    // VULNERABILITY: CSRF disabled
    http.csrf().disable()
    
    // VULNERABILITY: CORS voor alle origins
    .cors().and()
    
    // VULNERABILITY: H2 console blootgesteld
    .headers().frameOptions().disable()
    
    // VULNERABILITY: Geen authorization checks op endpoints
    .authorizeHttpRequests()
        .requestMatchers("/h2-console/**").permitAll()
        .anyRequest().authenticated()
}
```

---

## 12. Mogelijke Mitigaties (Niet in Project)

Dit zijn beveiligingsmaatregelen die MOETEN worden geïmplementeerd in productie:

### 1. Implementeer proper Authorization
- Voeg rol checks toe: `@PreAuthorize("hasRole('ADMIN')")`
- Controleer eigenaarschap van resources
- Implementeer Object-level security

### 2. Beveilig Authenticatie
- Gebruik `BCryptPasswordEncoder` in plaats van `NoOpPasswordEncoder`
- Implementeer JWT tokens met expiratie
- Voeg rate limiting toe

### 3. Beperk Data Exposure
- Gebruik Data Transfer Objects (DTOs)
- Verwijder gevoelige velden uit responses
- Implementeer field filtering

### 4. Beveilig Configuratie
- Zet debug mode uit
- Zet H2 console uit in productie
- Verberg stack traces in error responses
- Implementeer HTTPS
- Voeg CORS restrictions toe

### 5. Andere Maatregelen
- Voeg logging en monitoring toe
- Implementeer input validation
- Zet CSRF protection aan
- Voeg rate limiting toe
- Implementeer API versioning

---

## 13. Leerdoelen

Dit project helpt studenten te begrijpen:
- Hoe OWASP vulnerabilities ontstaan
- Impact van beveiligingsfouten
- Hoe vulnerabilities kunnen worden misbruikt
- Best practices voor veilige API design
- Belang van proper authentication en authorization
- Gevaar van data exposure
- Importance van security by design

---

## 14. Bronnen

- OWASP API Security Top 10: https://owasp.org/www-project-api-security/
- Spring Boot Security: https://spring.io/projects/spring-security
- Spring Boot Documentation: https://spring.io/projects/spring-boot
- H2 Database: https://h2database.com/

---

## 15. Contactinformatie

**Project Status:** Educatief demonstratieproject
**Versie:** 0.0.1-SNAPSHOT
**Framework:** Spring Boot 3.5.13
**Java:** 17+

⚠️ **Nog eens:** Dit project mag NOOIT in productie gebruikt worden. Het is opzettelijk kwetsbaar.