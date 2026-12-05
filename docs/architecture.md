# 🏗️ Architecture

## System overview

Home-Server is a three-tier web application with two networks in production:

```mermaid
flowchart LR
    U[Browser] -->|HTTP or HTTPS| W[Nginx web container]
    W -->|Static files| U
    W -->|/api/* reverse proxy| A[Spring Boot API]
    A -->|JDBC| D[(PostgreSQL)]
    A -->|Host filesystem| S[(Storage and cache)]
    A -->|Docker REST| P[HAProxy Docker proxy]
    P -->|Read-only socket| H["/var/run/docker.sock"]
    A -->|JVM monitoring| O[OSHI host metrics]
```

Nginx serves the compiled React application and proxies API requests to `api:8080`. The API owns business logic and filesystem operations. PostgreSQL stores application bookmarks and administrator accounts. Docker access is isolated behind HAProxy and an internal network.

## Component responsibilities

| Component | Responsibility |
|---|---|
| React SPA | Routing, authentication state, SWR data access, media/file interactions |
| Spring Security | Form login, session management, CSRF, route authorization |
| REST controllers | HTTP contract, request validation, status mapping |
| Services | Business and filesystem logic, external process/Docker communication |
| JPA repositories | PostgreSQL entity access |
| Flyway | Versioned database schema creation |
| Nginx | Static hosting, SPA fallback, API reverse proxy, TLS termination |
| HAProxy | Allow-list for Docker Engine HTTP calls |

## Request flow

```mermaid
sequenceDiagram
    participant Browser
    participant Nginx
    participant API as Spring Boot
    participant Service
    participant DB as PostgreSQL

    Browser->>Nginx: GET /api/applications
    Nginx->>API: Proxy request + session cookie
    API->>API: SecurityFilterChain checks session
    API->>Service: ApplicationService.findAll()
    Service->>DB: JpaRepository.findAll()
    DB-->>Service: Application entities
    Service-->>API: ApplicationResponse records
    API-->>Nginx: JSON 200
    Nginx-->>Browser: JSON response
```

Mutating frontend requests obtain a CSRF token from `/api/auth/csrf`, place it in the header identified by the server response, and send the same session cookie.

```mermaid
sequenceDiagram
    participant React
    participant API as Spring Boot
    participant Session

    React->>API: GET /api/auth/csrf
    API-->>React: headerName + token
    React->>API: POST /api/auth/login with CSRF + credentials
    API->>Session: Create JSESSIONID session
    API-->>React: 200
    React->>API: GET /api/auth/me
    API-->>React: UserResponse
```

## Repository structure

```text
src/main/java/com/project/home_system/
├── config/       Spring configuration and startup initializers
├── controller/   REST endpoints
├── dto/          API request and response records
├── model/        JPA entities
├── repositories/ Spring Data repositories
├── services/     Business logic and integrations
└── util/         Media cache keys and process execution

web/src/
├── api/          Same-origin fetch wrappers
├── components/   Reusable UI and feature components
├── contexts/     Authentication and upload state
├── hooks/        SWR and context hooks
├── layouts/      Protected application shell
├── pages/        Route-level screens
└── types/        TypeScript API models
```

## Media data flow

```mermaid
flowchart TD
    R[REST controller] --> PS[PhotoService or VideoService]
    PS --> SS[StorageService]
    SS --> FS[Configured storage root]
    PS --> TH[Thumbnail or metadata service]
    TH --> CACHE[Cache directory]
    TH --> FF[Thumbnailator or FFmpeg/FFprobe]
```

Photo and video views are constrained to `Photos` and `Videos` beneath the storage root. Their original files remain in storage, while thumbnails and video metadata are generated in separate cache directories.

## Deployment boundaries

The production Compose network separates public web traffic from Docker Engine access:

- `home-network`: database, API, web, and Compose service communication.
- `docker-network`: API and HAProxy only; marked internal.
- The Docker socket is mounted read-only in HAProxy, not in the API container.
- HAProxy explicitly allows only `_ping`, `/version`, `/info`, container/image reads, and lifecycle routes for 64-character container IDs.

> [!NOTE]
> Container actions are additionally protected by application labels and `DockerContainerPolicy`.
