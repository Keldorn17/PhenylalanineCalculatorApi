# Phenylalanine Calculator API

REST API for tracking dietary phenylalanine intake for individuals managing Phenylketonuria (PKU), built with **Spring Boot 4.1**, **Java 25**, **MySQL**, and **Keycloak** (OAuth2 / OIDC Resource Server).

## Tech Stack

- **Runtime & Framework:** Java 25, Spring Boot 4.1.2 (WebMVC, Data JPA, Validation, Cache/Caffeine)
- **Authentication & Authorization:** Spring Security OAuth2 Resource Server + **Keycloak 26** (JWT validation, JIT user provisioning, Keycloak Admin REST API for account deletion, short-lived deleted-account denylist)
- **Database & Migrations:** MySQL 9.6, Liquibase, RSQL dynamic querying
- **API Documentation:** Springdoc OpenAPI / Swagger UI (enabled in local profile)
- **Observability:** OpenTelemetry (traces, metrics, logs) + Grafana LGTM stack for local development
- **Deployment:** Docker, GitHub Actions (multi-arch `linux/amd64` & `linux/arm64`), Oracle Cloud Infrastructure (OCI Vault + Compute), Cloudflare Tunnels

## Prerequisites

- **Java 25** (GraalVM or OpenJDK)
- **Docker** & **Docker Compose** (used for local MySQL, Keycloak, Grafana LGTM, and Testcontainers)
- **Maven** *(optional — Maven Wrapper `./mvnw` / `.\mvnw.cmd` is included)*
- **Recommended IDE:** IntelliJ IDEA

---

## Quick Start (Local Development)

The project includes preconfigured defaults in [`dummy-config/`](dummy-config/) and [`compose.yaml`](compose.yaml), so you can run it locally with zero manual setup.

1. Make sure Docker is running.
2. Start the application:
   ```bash
   # Linux / macOS
   ./mvnw spring-boot:run

   # Windows (PowerShell)
   .\mvnw.cmd spring-boot:run
   ```
   Spring Boot Docker Compose support automatically starts:
   - **MySQL 9.6** on port `3306`
   - **Keycloak 26** on port `8081` (auto-importing [`docker/keycloak/realm-export.json`](docker/keycloak/realm-export.json) with realm `phe-dev`)
   - **Grafana LGTM** on port `3000` (OpenTelemetry traces, metrics, and logs)

### Local Services & Dev Credentials

| Service | URL | Credentials / Details |
| :--- | :--- | :--- |
| **API** | `http://localhost:8080` | Health: `/actuator/health` |
| **Swagger UI** | `http://localhost:8080/swagger-ui.html` | Enabled in `local` profile |
| **Keycloak Console** | `http://localhost:8081` | Admin: `admin` / `admin` |
| **Dev Test User** | Realm `phe-dev` | `devuser` / `devpass` (role `USER`) |
| **Grafana LGTM** | `http://localhost:3000` | Preconfigured OTLP receiver (`4317`/`4318`) |

#### Getting a Local Access Token

The dev realm `phe-dev` enables both **Authorization Code + PKCE (`S256`)** (for frontends & Postman using `https://oauth.pstmn.io/v1/callback`) and **Direct Access Grants** for quick local CLI testing:

```bash
curl -s -X POST http://localhost:8081/realms/phe-dev/protocol/openid-connect/token \
  -d "client_id=phe-frontend" \
  -d "grant_type=password" \
  -d "username=devuser" \
  -d "password=devpass"
```

Pass the returned `access_token` as `Authorization: Bearer <token>` to API endpoints (e.g., `GET http://localhost:8080/api/v1/users/me`).

---

## Custom Local Configuration (Optional)

Files in `local-config/` and `.env` are gitignored and automatically override the defaults in `dummy-config/`.

### 1. Docker Environment (`.env`)

Create a `.env` file in the project root if you want custom DB credentials or need to avoid a port conflict on `3306`:

```properties
MYSQL_DB=phenylalanine
MYSQL_USER=phenylalanine
MYSQL_PASS=your_local_password
MYSQL_ROOT_PASS=your_local_root_password

# Optional: change if port 3306 is already in use on your machine
EXTERNAL_MYSQL_PORT=3307
```

### 2. Spring Overrides (`local-config/`)

Create a `local-config/` directory in the project root with either or both files:

#### `local-config/application-db.properties`

```properties
# Match the port to EXTERNAL_MYSQL_PORT in .env
spring.datasource.url=jdbc:mysql://localhost:3307/phenylalanine?createDatabaseIfNotExist=true
spring.datasource.username=phenylalanine
spring.datasource.password=your_local_password
```

#### `local-config/application-secrets.properties`

```properties
# Keycloak OAuth2 Resource Server
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8081/realms/phe-dev
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:8081/realms/phe-dev/protocol/openid-connect/certs

# Keycloak Admin REST Client (account deletion + token denylist TTL)
app.keycloak.server-url=http://localhost:8081
app.keycloak.realm=phe-dev
app.keycloak.admin-client-id=phe-api
app.keycloak.admin-client-secret=dummy-secret
app.keycloak.denylist-ttl=5m

# Comma-separated CORS allowed origins
app.cors.allowed-origins=http://localhost:4200
```

---

## Running Tests

Docker must be running for integration tests (powered by Testcontainers MySQL):

```bash
# Unit, slice, and repository tests
./mvnw test

# Full verification suite (unit + integration tests)
./mvnw verify
```