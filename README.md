# 🏠 Home-Server

Home-Server is a self-hosted management dashboard for an internal home lab. It combines system monitoring, application bookmarks, file management, photo and video galleries, and controlled Docker visibility in one authenticated web interface.

![Home-Server hero](web/src/assets/hero.png)

## ✨ Implemented features

- Session-based authentication with BCrypt password storage and CSRF protection.
- Host dashboard with CPU, memory, uptime, operating system, architecture, and storage metrics.
- Application registry with configurable health-check URLs and online/offline status.
- Storage browser for listing, creating, renaming, moving, uploading, downloading, and deleting entries.
- Photo gallery with nested albums, image delivery, and generated JPEG thumbnails.
- Video gallery with streaming, FFprobe metadata, and FFmpeg thumbnails.
- Docker status, container and image views, and protected lifecycle actions.
- HTTP and HTTPS/Nginx deployment modes.

## 🧱 Technology

| Area | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Security, Spring Data JPA |
| Database | PostgreSQL 18, Flyway |
| Frontend | React 19, TypeScript 7, Vite 8, React Router 7, SWR |
| Infrastructure | Docker Compose, Nginx, HAProxy |
| Media | Thumbnailator, FFmpeg, FFprobe, OSHI |

## 🚀 Quick start

The standard deployment uses Docker Compose. Supply secrets through a local `.env` file:

```env
DB_PASSWORD=replace-with-a-database-password
ADMIN_USERNAME=admin
ADMIN_PASSWORD=replace-with-an-admin-password
```

Build the API and web images, then start the stack:

```powershell
docker build -f infra/Dockerfile.api -t home-system-api:1.0.0 .
docker build -f infra/Dockerfile.web -t home-system-web:1.0.0 .
docker compose up -d
```

Open `http://localhost`. The API is behind Nginx at `/api/*`; PostgreSQL is not published to the host.

> [!IMPORTANT]
> Never commit real database or administrator passwords. `.env` is excluded by `.gitignore`.

For local development, the backend and frontend can run separately:

```powershell
./mvnw spring-boot:run
cd web
npm ci
npm run dev
```

The frontend uses same-origin `/api/*` URLs, so Vite or an equivalent proxy must forward API traffic during local development. The repository's main Compose deployment provides that routing through Nginx.

## 📚 Documentation

- [Getting started](docs/getting-started.md)
- [Architecture](docs/architecture.md)
- [Engineering](docs/engineering.md)
- [Development](docs/development.md)
- [Reference](docs/reference.md)
- [Operations](docs/operations.md)

## ⚠️ Current boundaries

- The Settings route is a placeholder in the React application.
- `/api/user` is a minimal placeholder endpoint.
- Docker integration is disabled unless `DOCKER_ENABLED=true`; container actions require both a `homesystem.managed=true` label and not a `homesystem.protected=true` label.
- Video streaming is a direct file response and does not implement an HTTP range parser.
