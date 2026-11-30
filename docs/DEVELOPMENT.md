# Development Guide

## Requirements

- Java 21.
- Node.js 22.
- npm.
- Docker and Docker Compose.
- FFmpeg and FFprobe.
- Git.

The project includes Maven Wrapper, so a separate Maven installation is not required.

## Development Environment

```mermaid
flowchart LR
    Vite["Vite :5173"] --> Spring["Spring Boot :8080"]
    Spring --> PostgreSQL["PostgreSQL :5432"]
    Spring --> HAProxy["HAProxy :2375"]
    HAProxy --> Docker["Docker Engine"]
```

## Running Locally

### Database

Start the PostgreSQL service using the project's Compose configuration.

```bash
docker compose up -d database
```

Ensure that the datasource credentials match the database configuration.

### Docker Proxy

```bash
docker compose -f compose.docker-dev.yml up -d
```

Verify connectivity:

```bash
curl http://127.0.0.1:2375/_ping
```

Expected response:

```text
OK
```

### Backend

Windows PowerShell:

```powershell
$env:DOCKER_ENABLED="true"
$env:DOCKER_HOST_URL="http://127.0.0.1:2375"

.\mvnw.cmd spring-boot:run
```

Linux:

```bash
export DOCKER_ENABLED=true
export DOCKER_HOST_URL=http://127.0.0.1:2375

./mvnw spring-boot:run
```

The backend runs on port `8080` by default.

Configure database and administrator credentials before starting the application.

### Frontend

```bash
cd web
npm ci
npm run dev
```

The frontend runs on port `5173` by default.

## Configuration

| Variable | Purpose |
|---|---|
| `ADMIN_USERNAME` | Initial administrator username |
| `ADMIN_PASSWORD` | Initial administrator password |
| `STORAGE_ROOT` | Root directory for personal files |
| `DOCKER_ENABLED` | Enable Docker integration |
| `DOCKER_HOST_URL` | Docker proxy address |

Database credentials must also be configured according to the selected environment.

## Implementing New Features

Backend implementation should follow this sequence:

```text
DTO → Service → Controller → Tests
```

For persistent features:

```text
Migration → Entity → Repository → Service → Controller
```

Frontend implementation should follow:

```text
TypeScript Types → API Module → Hook → Component → Page
```

Business logic belongs in backend services. Frontend components should focus on presentation and user interaction.

## Database Migrations

Database migrations are managed by Flyway and stored under:

```text
src/main/resources/db/migration/
```

Create a new versioned migration whenever the database schema changes.

```text
V1__create_applications.sql
V2__create_users.sql
```

Previously applied migrations should not be modified.

## Testing

### Backend

Windows:

```powershell
.\mvnw.cmd test
```

Linux:

```bash
./mvnw test
```

Tests should cover business logic, validation, filesystem operations, authorization, and infrastructure communication.

### Frontend

```bash
cd web
npm ci
npm run build
```

The build validates TypeScript compilation and generates production assets.

### Docker Integration

Create a disposable managed container:

```bash
docker run -d --name managed-test --label homesystem.managed=true nginx:alpine
```

Validate container listing, start, stop, restart, and authorization restrictions.

Remove the test container when finished:

```bash
docker rm -f managed-test
```

## Building the Application

### Backend

```bash
./mvnw clean package
```

The executable JAR is generated under `target/`.

### Frontend

```bash
cd web
npm run build
```

Production assets are generated under `web/dist/`.

### Docker

```bash
docker compose build
```

The backend and frontend use independent Dockerfiles located under `infra/`.

## Troubleshooting

| Problem | Possible Cause |
|---|---|
| Vite ECONNREFUSED | Backend unavailable or incorrect proxy target |
| Database connection failure | Invalid credentials or unavailable PostgreSQL |
| HTTP 401 | Missing or expired authentication session |
| HTTP 403 | Authorization or CSRF validation failure |
| Media thumbnail failure | Missing FFmpeg or unsupported media |
| Docker API failure | Unavailable proxy or upstream Docker error |

For Docker-specific troubleshooting, see [Docker Integration](DOCKER.md).

## Related Documentation

- [Architecture](ARCHITECTURE.md)
- [Docker Integration](DOCKER.md)
- [Security](SECURITY.md)
- [Deployment](DEPLOYMENT.md)
- [Roadmap](ROADMAP.md)