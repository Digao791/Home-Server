# System Architecture

## Overview

Home-System follows a modular client-server architecture. The frontend handles presentation and user interaction, while the backend manages business logic, persistence, security, and infrastructure communication.

```mermaid
flowchart TD
    Browser --> React
    React --> API["REST API"]

    subgraph Backend["Spring Boot"]
        API --> Controllers
        Controllers --> Services
        Services --> Repositories
        Services --> Storage
        Services --> Monitoring
        Services --> Media
        Services --> DockerClient
    end

    Repositories --> PostgreSQL
    Storage --> Filesystem
    Monitoring --> OSHI
    Media --> FFmpeg
    Media --> Thumbnailator
    DockerClient --> HAProxy
    HAProxy --> DockerEngine
```

## Backend

The backend is organized into the following packages:

| Package | Responsibility |
|---|---|
| `controller` | REST endpoints and request handling |
| `services` | Business logic and infrastructure communication |
| `repositories` | Database access |
| `model` | Domain and persistence entities |
| `dto` | Request and response contracts |
| `config` | Application and infrastructure configuration |
| `util` | Shared technical utilities |

## Frontend

The frontend is organized into reusable components and application features.

| Directory | Responsibility |
|---|---|
| `api` | HTTP communication with the backend |
| `components` | Reusable interface components |
| `contexts` | Shared application state |
| `hooks` | Reusable logic and data fetching |
| `pages` | Route-level components |
| `types` | TypeScript data contracts |

React Router manages navigation, SWR manages server state, and React Context provides shared authentication and upload state.

## Communication

### Frontend and Backend

The frontend communicates with the backend through REST endpoints using JSON and multipart requests.

```mermaid
sequenceDiagram
    participant Page as React Page
    participant Hook as SWR Hook
    participant Client as API Client
    participant Controller as Controller
    participant Service as Service

    Page->>Hook: Request data
    Hook->>Client: Fetch resource
    Client->>Controller: HTTP request
    Controller->>Service: Execute operation
    Service-->>Controller: Result
    Controller-->>Client: HTTP response
    Client-->>Hook: Response data
    Hook-->>Page: Update interface
```

During development, Vite proxies API requests to Spring Boot. In production, Nginx serves the frontend and forwards API requests to the backend.

### Backend and Docker Engine

The backend communicates with Docker Engine through Spring RestClient and HAProxy.

```mermaid
flowchart LR
    Service["Docker Service"]
    Client["RestClient"]
    Proxy["HAProxy"]
    Socket["Unix Socket"]
    Engine["Docker Engine"]

    Service --> Client --> Proxy --> Socket --> Engine
```

See [Docker Integration](DOCKER.md) for implementation details.

## Persistence

PostgreSQL stores structured application data, including users and registered applications.

Flyway manages database schema migrations.

Personal files and generated media caches are stored on the filesystem rather than inside the database.

## Architectural Principles

- Separation of concerns.
- Centralized infrastructure access.
- Explicit API contracts.
- Independent frontend and backend builds.
- Persistent data outside disposable containers.
- Restricted access to privileged resources.
- Compatibility with resource-constrained environments.