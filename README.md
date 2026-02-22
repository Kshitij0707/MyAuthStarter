# auth-module

> Plug-and-play JWT authentication for any Spring Boot project.
> Register, Login, Logout, Role-based access — zero boilerplate.

---

## What you get out of the box

| Endpoint | Method | Auth required |
|---|---|---|
| `/auth/register` | POST | No |
| `/auth/login` | POST | No |
| `/auth/logout` | POST | Yes (Bearer token) |

Role-based authorization via `@PreAuthorize("hasRole('ADMIN')")` on any endpoint in your project.

---

## Integration (3 steps)

### Step 1 — Install the JAR locally

```bash
cd auth-module
mvn clean install -DskipTests
```

### Step 2 — Add dependency to your project's pom.xml

```xml
<dependency>
    <groupId>com.kshitij</groupId>
    <artifactId>auth-module</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Step 3 — Scan auth module packages from your main class

```java
@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = {"com.kshitij.auth", "com.yourpackage"})
public class YourApplication {
    public static void main(String[] args) {
        SpringApplication.run(YourApplication.class, args);
    }
}
```

---

## application.properties (copy into your project)

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/your_db
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.sql.init.mode=always

# JWT — CHANGE THE SECRET
auth.jwt.secret=YOUR_SECRET_KEY_MUST_BE_AT_LEAST_32_CHARACTERS_LONG
auth.jwt.expiration-ms=86400000

# Optional: add your own public paths (no auth needed)
# auth.public-paths=/health,/actuator/**
```

---

## Database setup

On first startup, `data.sql` automatically seeds:

```sql
INSERT IGNORE INTO auth_roles (id, name) VALUES (1, 'ROLE_ADMIN');
INSERT IGNORE INTO auth_roles (id, name) VALUES (2, 'ROLE_USER');
```

**Tables created automatically by Hibernate:**
- `auth_users`
- `auth_roles`
- `auth_user_roles` (join table)

To make a user an admin, run this in your DB:

```sql
INSERT INTO auth_user_roles (user_id, role_id)
SELECT u.id, 1
FROM auth_users u WHERE u.username = 'your_admin_username';
```

---

## Using roles in your controllers

```java
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/admin/dashboard")
public String adminDashboard() { ... }

@PreAuthorize("hasRole('USER')")
@GetMapping("/profile")
public String profile() { ... }

// Get current logged-in user
@GetMapping("/me")
public String me(Authentication auth) {
    return auth.getName(); // returns username
}
```

---

## API Usage

### Register
```bash
POST /auth/register
Content-Type: application/json

{
  "username": "john",
  "password": "secret123"
}
```

### Login
```bash
POST /auth/login
Content-Type: application/json

{
  "username": "john",
  "password": "secret123"
}

# Response:
{
  "token": "eyJhbGc...",
  "type": "Bearer"
}
```

### Authenticated request
```bash
GET /your-protected-route
Authorization: Bearer eyJhbGc...
```

### Logout
```bash
POST /auth/logout
Authorization: Bearer eyJhbGc...
```

---

## Token Blacklist

Default: **in-memory**. Works fine for single-instance apps and hackathons.

For production (multi-instance), provide a Redis-backed implementation:

```java
@Service
@Primary
public class RedisTokenBlacklist implements TokenBlacklist {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public void blacklist(String token) {
        // store with TTL matching token expiry
        redisTemplate.opsForValue().set("blacklist:" + token, "1",
            Duration.ofMillis(expirationMs));
    }

    @Override
    public boolean isBlacklisted(String token) {
        return Boolean.TRUE.equals(
            redisTemplate.hasKey("blacklist:" + token)
        );
    }
}
```

---

## Project structure

```
com.kshitij.auth
├── config/
│   ├── AuthProperties.java      # Externalized config
│   └── SecurityConfig.java      # Filter chain
├── controller/
│   └── AuthController.java      # /auth/* endpoints
├── dto/
│   ├── request/                 # LoginRequest, RegisterRequest
│   └── response/                # AuthResponse, RegisterResponse
├── entity/
│   ├── AuthUser.java            # auth_users table
│   └── AuthRole.java            # auth_roles table
├── exception/
│   ├── GlobalExceptionHandler.java
│   └── UserAlreadyExistsException.java
├── filter/
│   └── JwtAuthFilter.java
├── repo/
│   ├── AuthUserRepo.java
│   └── AuthRoleRepo.java
├── service/
│   ├── AuthService.java
│   └── CustomUserDetailsService.java
└── util/
    ├── JwtUtil.java
    ├── TokenBlacklist.java          # Interface
    └── InMemoryTokenBlacklist.java  # Default impl
```
