# Slot Booking Management System — Backend

A Java 21 / Spring Boot REST API for the FSD-02 Slot Booking Management System. This repository contains the backend only; no frontend is included.

## Implemented requirements

- USER registration and login; MANAGER login through an environment-configured bootstrap account.
- JWT bearer authentication for protected APIs.
- Role-based API authorization (`USER` and `MANAGER`) using Spring Security and method-level authorization.
- PostgreSQL persistence through Spring Data JPA / Hibernate.
- Flyway-managed database schema; Hibernate schema generation is set to `validate`.
- Dynamic upcoming slot listing and availability status.
- Manager slot creation, blocking, and unblocking.
- User booking, personal booking history, and manager-wide booking listing.
- Overlap prevention for the same resource using a PostgreSQL GiST exclusion constraint. Time intervals use `[start, end)`, so adjacent slots are allowed while intersecting slots are rejected.
- Booking concurrency protection using a pessimistic row lock and a unique database constraint on `bookings.slot_id`.
- Secrets and credentials are supplied through environment variables.

## Stack

Java 21, Spring Boot 3.4, Spring Web, Spring Security, Spring Data JPA, Hibernate, PostgreSQL 16, Flyway, JJWT, Jakarta Validation, Maven, Docker, JUnit 5, Mockito/Spring Boot Test, and Springdoc OpenAPI.

## Run locally with Docker Compose

1. Install Docker Engine / Docker Desktop and Docker Compose.
2. Copy `.env.example` to `.env`.
3. Replace the database password, JWT secret (at least 32 bytes), manager email, and manager password. Do not commit `.env`.
4. Start the database and backend:

   ```bash
   docker compose up --build -d
   ```

5. The API listens at `http://localhost:8080`. Swagger UI is at `http://localhost:8080/swagger-ui/index.html`.
6. Stop the services with `docker compose down`. Persistent PostgreSQL data remains in the `slotbooking_data` volume. To remove it as well, use `docker compose down -v`.

## Run without Docker

Requirements: Java 21, Maven 3.9+, and PostgreSQL 16. Create a database named `slotbooking`, then export the variables shown below and run `mvn spring-boot:run`.

```bash
export DATABASE_URL='jdbc:postgresql://localhost:5432/slotbooking'
export DB_USERNAME='slotbooking'
export DB_PASSWORD='your-db-password'
export JWT_SECRET='replace-with-at-least-32-random-characters'
export MANAGER_EMAIL='manager@example.com'
export MANAGER_PASSWORD='replace-with-a-strong-password'
export MANAGER_NAME='Slot Booking Manager'
export MANAGER_REGISTRATION_CODE='replace-with-a-random-32-byte-secret'
mvn spring-boot:run
```

Flyway creates the schema automatically. Do not set `spring.jpa.hibernate.ddl-auto` to `create` or `update` in production.

## Authentication and roles

- Public: `POST /api/auth/register`, `POST /api/auth/login`.
- Registration accepts `role: "USER"` or `role: "MANAGER"`. If the role is omitted, it defaults to `USER` for backward compatibility.
- USER registration needs no invitation code. MANAGER registration needs a valid `managerInvitationCode` in the request body.
- A MANAGER registration must include `managerInvitationCode`; the backend validates it against `MANAGER_REGISTRATION_CODE`. The secret is stored only in backend environment configuration and must never be placed in frontend code.
- The manager invitation code is a shared bearer secret. Share it only with approved managers and rotate it immediately if exposed. For larger deployments, replace it with individually issued, expiring, single-use invitations.
- A manager account is created on startup only when `MANAGER_EMAIL` and `MANAGER_PASSWORD` are configured. If the email already exists, it is not overwritten.
- Send `Authorization: Bearer <accessToken>` with protected requests.
- USER and MANAGER permissions are enforced by the backend. The frontend should show role-appropriate actions based on the authenticated role, while treating backend authorization as authoritative.

## API endpoints

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a USER, or a MANAGER with a valid invitation code |
| POST | `/api/auth/login` | Public | Login and receive JWT |
| GET | `/api/slots` | USER, MANAGER | List upcoming slots; accepts `availableOnly=true` |
| POST | `/api/slots` | MANAGER | Create a slot |
| PATCH | `/api/slots/{id}/block` | MANAGER | Block an unbooked slot |
| PATCH | `/api/slots/{id}/unblock` | MANAGER | Make a slot available again |
| POST | `/api/bookings/{slotId}` | USER | Book an available slot |
| GET | `/api/bookings/me` | USER | View the caller's booking history |
| GET | `/api/manager/bookings` | MANAGER | View all bookings |

### Example requests

Register a USER (the role may also be omitted, in which case it defaults to USER):

```http
POST /api/auth/register
Content-Type: application/json

{"fullName":"Alex User","email":"alex@example.com","password":"StrongPassword123","role":"USER"}
```

Register a MANAGER (the backend must have `MANAGER_REGISTRATION_CODE` configured, and the request must include the matching invitation code):

```http
POST /api/auth/register
Content-Type: application/json

{"fullName":"Alex Manager","email":"manager2@example.com","password":"StrongPassword123","role":"MANAGER","managerInvitationCode":"<manager-invitation-code>"}
```

Login:

```http
POST /api/auth/login
Content-Type: application/json

{"email":"manager@example.com","password":"your-manager-password"}
```

Create a slot (manager token required; timestamps must be ISO-8601 instants):

```http
POST /api/slots
Authorization: Bearer <manager-token>
Content-Type: application/json

{"resourceName":"Consultation Room A","startTime":"2030-01-10T09:00:00Z","endTime":"2030-01-10T09:30:00Z"}
```

Book a slot (user token required):

```http
POST /api/bookings/1
Authorization: Bearer <user-token>
```

## Database schema

- `app_users`: account identity, BCrypt password hash, role.
- `slots`: resource, start/end timestamps, availability state, creator.
- `bookings`: one booking per slot, booking owner, status, booking timestamp.

The `ex_slots_no_resource_overlap` PostgreSQL exclusion constraint rejects intersecting time ranges for the same normalized `resource_key`. The range is half-open (`[)`), meaning a slot ending at 10:00 and another beginning at 10:00 do not overlap. A unique constraint on `bookings.slot_id` prevents two bookings for one slot even under concurrent requests. Slots are not deleted by this API, preserving booking history.

## Configuration

| Variable | Required | Description |
|---|---|---|
| `DATABASE_URL` | No (local default) | JDBC PostgreSQL URL |
| `DB_USERNAME` | No (local default) | Database user |
| `DB_PASSWORD` | Yes for Compose | Database password |
| `JWT_SECRET` | Yes | HMAC signing secret, minimum 32 bytes |
| `JWT_EXPIRATION_MS` | No | Token lifetime; default 3,600,000 ms |
| `MANAGER_EMAIL` | Yes to bootstrap manager | Initial manager email |
| `MANAGER_PASSWORD` | Yes to bootstrap manager | Initial manager password |
| `MANAGER_NAME` | No | Initial manager display name |
| `MANAGER_REGISTRATION_CODE` | No; required for public MANAGER registration | Backend-only shared invitation secret; leave unset to disable public MANAGER registration |
| `PORT` | No | HTTP port; default 8080 |

## Tests and build

```bash
mvn test
mvn package
```

## Deployment (Render example)

The backend deployment used for the FSD-02 submission is available at `https://slot-booking-system-13sy.onrender.com`. Health check: `https://slot-booking-system-13sy.onrender.com/actuator/health`; Swagger UI: `https://slot-booking-system-13sy.onrender.com/swagger-ui/index.html`.

For a new deployment or redeployment, configure the following environment variables:

1. Create a PostgreSQL database in Render and note its internal host, port, database name, username, and password.
2. Create a Render Web Service connected to the repository. Select Docker as the runtime; Render will use the included `Dockerfile`.
3. Configure these environment variables in the Web Service:
   - `SPRING_DATASOURCE_URL=jdbc:postgresql://<internal-host>:<port>/<database-name>`
   - `SPRING_DATASOURCE_USERNAME=<database-username>`
   - `SPRING_DATASOURCE_PASSWORD=<database-password>`
   - `JWT_SECRET=<unique-random-secret-at-least-32-bytes>`
   - `MANAGER_EMAIL=<manager-login-email>`
   - `MANAGER_PASSWORD=<strong-manager-password>`
   - `MANAGER_NAME=Slot Booking Manager`
   - `MANAGER_REGISTRATION_CODE=<random-32-byte-manager-invitation-secret>` (optional; required to enable public MANAGER registration)
   - `PORT=8080`
4. Deploy. Flyway will initialize the database during application startup.

The Render `SPRING_DATASOURCE_*` variables take precedence over the local `DATABASE_URL` settings in `application.yml`. Never commit production credentials, the manager invitation code, or the `.env` file. Keep `MANAGER_REGISTRATION_CODE` only in the backend hosting provider's secret environment configuration.

## Scope notes

- The React frontend is maintained separately at `https://github.com/apexajay-rc/slot-booking-frontend-vercel`.
- The assignment specifies slot creation and booking but does not define cancellation, recurring slots, multiple managers, or slot deletion; these are not added as assumed requirements.
- Slot overlap is scoped by the normalized resource name. If the evaluator expects a separately managed resource catalogue or a different resource identity rule, that should be confirmed before extending the data model.
"# slot-booking-system" 
