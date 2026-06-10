# Customer REST API — Secured with Keycloak & Spring Security

A Spring Boot 3.x REST API with **JWT-based authentication**, **role-based authorization**, and **department-level claim-based access control** using Keycloak as the Identity Provider.

---

## Tech Stack

| Layer        | Technology                              |
|--------------|-----------------------------------------|
| Language     | Java 21                                 |
| Framework    | Spring Boot 3.4.x                       |
| Build        | Maven                                   |
| Web          | Spring Web (REST)                       |
| Security     | Spring Security + OAuth2 Resource Server|
| Persistence  | Spring Data JPA + H2 (in-memory)        |
| IAM          | Keycloak 24 (Docker Compose)            |
| Auth         | JWT (RS256)                             |

---

## Project Structure

```
src/main/java/com/example/customerapi/
├── CustomerApiApplication.java          # Entry point
├── config/
│   ├── SecurityConfig.java              # Security filter chain, OAuth2 resource server
│   └── DataSeeder.java                  # Seed data on startup
├── controller/
│   ├── CustomerController.java          # REST endpoints with @PreAuthorize
│   └── GlobalExceptionHandler.java      # Centralized error handling
├── dto/
│   ├── CustomerRequest.java             # Request DTO (record)
│   ├── CustomerResponse.java            # Response DTO (record)
│   └── CustomerMapper.java              # Entity ↔ DTO mapper
├── entity/
│   ├── Customer.java                    # JPA entity
│   └── CustomerStatus.java             # Enum: ACTIVE, INACTIVE
├── repository/
│   └── CustomerRepository.java          # Spring Data JPA repository
├── security/
│   ├── KeycloakJwtTokenConverter.java   # realm_access.roles → ROLE_ authorities
│   └── DepartmentAuthorizationManager.java  # Department claim check
└── service/
    ├── CustomerService.java             # Business logic
    └── CustomerNotFoundException.java   # Custom exception
```

---

## Quick Start

### 1. Start Keycloak

```bash
docker compose up -d
```

Wait ~30 seconds for Keycloak to start and import the realm.  
Admin console: [http://localhost:8180](http://localhost:8180) (admin / admin)

### 2. Run the Application

```bash
./mvnw spring-boot:run
# or
mvn spring-boot:run
```

The API starts on [http://localhost:8080](http://localhost:8080).  
H2 console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:customerdb`)

### 3. Test with IntelliJ HTTP Client

Open `requests.http` in IntelliJ IDEA and execute requests in order:
1. Get tokens (requests 1–3)
2. Test scenarios (requests 4–13)

---

## API Endpoints

| Method | Endpoint                | Role Required      | Description          |
|--------|-------------------------|--------------------|----------------------|
| POST   | `/api/customers`        | `customer-admin`   | Create customer      |
| GET    | `/api/customers`        | `customer-reader`+ | List customers       |
| GET    | `/api/customers/{id}`   | `customer-reader`+ | Get customer by id   |
| PUT    | `/api/customers/{id}`   | `customer-admin`   | Update customer      |
| DELETE | `/api/customers/{id}`   | `customer-admin`   | Delete customer      |

---

## Security Model

### Roles (Keycloak realm roles)

| Role              | Permissions                                      |
|-------------------|--------------------------------------------------|
| `customer-reader` | GET only; restricted to own department            |
| `customer-admin`  | Full CRUD; all departments                        |

### Department Claim

The JWT contains a custom `department` claim (e.g., `"sales"`).  
- **Readers** can only see customers whose `department` matches their own claim.  
- **Admins** bypass the department filter entirely.

### HTTP Status Codes

| Code | Meaning                                      |
|------|----------------------------------------------|
| 401  | Missing or invalid JWT token                 |
| 403  | Valid token but insufficient role/department  |

---

## Test Users (pre-configured in Keycloak)

| Username            | Password  | Role              | Department   |
|---------------------|-----------|-------------------|--------------|
| `reader-sales`      | password  | customer-reader   | sales        |
| `reader-engineering`| password  | customer-reader   | engineering  |
| `admin-user`        | password  | customer-admin    | sales        |

---

## Seed Data

| ID | Name            | Email                | Status   | Department  |
|----|-----------------|----------------------|----------|-------------|
| 1  | Alice Smith     | alice@example.com    | ACTIVE   | sales       |
| 2  | Bob Johnson     | bob@example.com      | ACTIVE   | sales       |
| 3  | Charlie Brown   | charlie@example.com  | INACTIVE | engineering |
| 4  | Diana Prince    | diana@example.com    | ACTIVE   | engineering |
| 5  | Eve Wilson      | eve@example.com      | ACTIVE   | marketing   |

---

## Concepts Explained

### Authentication vs Authorization

- **Authentication (AuthN)**: Verifying *who you are*. In this project, Keycloak issues a signed JWT after verifying username/password. Spring Security validates the JWT signature + expiry.
- **Authorization (AuthZ)**: Verifying *what you can do*. Spring Security checks `ROLE_` authorities (from JWT `realm_access.roles`) and the `department` claim to decide if the request is allowed.

### JWT Validation Flow

```
Client → sends JWT in Authorization: Bearer <token>
  ↓
Spring Security OAuth2 Resource Server
  ↓
1. Fetches Keycloak's public keys from JWKS endpoint
2. Validates signature (RS256)
3. Checks expiry (exp claim)
4. Checks issuer (iss claim matches configured issuer-uri)
  ↓
KeycloakJwtTokenConverter
  ↓
5. Extracts realm_access.roles → maps to ROLE_ authorities
  ↓
SecurityFilterChain + @PreAuthorize
  ↓
6. URL-level check: GET needs reader or admin, others need admin
7. Method-level check: @PreAuthorize enforces roles
8. Department check: DepartmentAuthorizationManager compares claims
```

### Role Mapping

Keycloak puts roles in `realm_access.roles` (nested JSON). By default, Spring's `JwtGrantedAuthoritiesConverter` reads `scope` claims. The custom `KeycloakJwtTokenConverter` bridges the gap:

```json
{
  "realm_access": {
    "roles": ["customer-reader"]
  }
}
```
→ maps to `ROLE_customer-reader` `GrantedAuthority` → works with `hasRole('customer-reader')`.

### Department Claim Authorization

The `DepartmentAuthorizationManager` is a dedicated Spring `@Component` (bean name: `departmentAuth`) that encapsulates the department check logic:
- Extracts the `department` claim from the JWT.
- Compares it to the customer's department.
- Admins always pass; readers must match.
- Used via `@PreAuthorize` SpEL or called directly in the controller.

### 401 vs 403

| Code | When                                           | Example                                |
|------|------------------------------------------------|----------------------------------------|
| 401  | No token, expired token, invalid signature     | `GET /api/customers` with no header    |
| 403  | Valid token, but role or department doesn't match | Reader trying `POST`, or reader accessing another department |

### AI Usage & Verification

- Project structure, code, and Keycloak configuration were generated step-by-step.
- Each step was compiled and verified (`mvn compile`, `mvn package`).
- The Keycloak realm export was crafted to auto-import roles, users, and the department claim mapper.
- The `.http` file provides a full test script covering all authorization scenarios.
- Manual verification: run `docker compose up -d`, then `mvn spring-boot:run`, then execute `requests.http` in IntelliJ.
