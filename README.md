# Home-System

Home-System is a self-hosted home server management platform that centralizes personal applications, file storage, media libraries, system monitoring, and Docker container management through a single web interface.

Designed for local network environments and resource-constrained devices such as Raspberry Pi.

## Features

- **System Monitoring:** CPU, memory, temperature, storage, and uptime.
- **Application Management:** application registration and health checks.
- **File Management:** browse, upload, download, and organize files.
- **Media Libraries:** photo galleries, video streaming, thumbnails, and metadata.
- **Docker Management:** list images and containers, start, stop, and restart authorized containers.
- **Security:** session-based authentication, CSRF protection, and restricted infrastructure access.

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot, Maven |
| Frontend | React, TypeScript, Vite, SWR |
| Database | PostgreSQL, Flyway |
| Security | Spring Security, BCrypt |
| Monitoring | OSHI |
| Media Processing | Thumbnailator, FFmpeg, FFprobe |
| Infrastructure | Docker, Docker Compose, HAProxy, Nginx |

## Architecture

```mermaid
flowchart LR
    Browser --> Frontend["React / Nginx"]
    Frontend --> Backend["Spring Boot"]
    Backend --> Database["PostgreSQL"]
    Backend --> Storage["File Storage"]
    Backend --> Monitoring["OSHI"]
    Backend --> Proxy["HAProxy"]
    Proxy --> Docker["Docker Engine"]
```

The backend centralizes business logic, authentication, filesystem operations, and infrastructure communication. Docker Engine access is restricted through an HAProxy gateway.

## Getting Started

### Prerequisites

- Docker and Docker Compose.
- Git.

### Installation

```bash
git clone https://github.com/Digao791/Home-Server.git
cd Home-Server
```

Create a `.env` file with the required credentials:

```env
DB_PASSWORD=your_database_password
ADMIN_USERNAME=admin
ADMIN_PASSWORD=your_secure_password
```

Build and start the application:

```bash
docker compose up -d --build
```

Access the application through the configured frontend port.

For local development without containerizing the backend and frontend, refer to the development guide.

## Documentation

| Document | Description |
|---|---|
| [Architecture](docs/ARCHITECTURE.md) | System components and communication |
| [Development](docs/DEVELOPMENT.md) | Development environment, implementation, and testing |
| [Docker Integration](docs/DOCKER.md) | Docker Engine communication and container management |
| [Security](docs/SECURITY.md) | Authentication, authorization, and infrastructure security |
| [Deployment](docs/DEPLOYMENT.md) | Docker and Raspberry Pi deployment |
| [Roadmap](docs/ROADMAP.md) | Planned features and improvements |

## Project Objectives

Home-System combines practical home server functionality with software engineering concepts, including system design, service communication, REST APIs, infrastructure management, automated testing, and ARM64 deployment.