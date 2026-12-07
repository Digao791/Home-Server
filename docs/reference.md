# 📚 Reference

## REST API

All API routes require an authenticated session except `/api/auth/login`, `/api/auth/csrf`, and, by Spring Security configuration, public health if also matched? In implementation `/api/health` is **not** permitAll and is therefore authenticated. The table below reflects effective security configuration: only login and CSRF are public.

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/auth/login` | Form login; expects `username` and `password` |
| POST | `/api/auth/logout` | Invalidate session and delete `JSESSIONID` |
| GET | `/api/auth/csrf` | Get CSRF token/header name |
| GET | `/api/auth/me` | Current authenticated user |
| GET | `/api/health` | Plain-text `OK` health response |
| GET | `/api/user` | Minimal placeholder response containing the string `User` |
| GET | `/api/applications` | List applications |
| GET | `/api/applications/{id}` | Get application |
| POST | `/api/applications` | Create application |
| PUT | `/api/applications/{id}` | Update application |
| DELETE | `/api/applications/{id}` | Delete application |
| GET | `/api/applications/{id}/health` | Probe configured health URL |
| GET | `/api/system/info` | Host metrics |
| GET | `/api/files` | List storage directory |
| POST | `/api/files/directory` | Create directory |
| POST | `/api/files/upload` | Upload multipart file |
| GET | `/api/files/download` | Download file |
| DELETE | `/api/files` | Delete entry |
| PATCH | `/api/files/rename` | Rename entry |
| PATCH | `/api/files/move` | Move entry |
| GET | `/api/photos` | List photo albums/photos |
| GET | `/api/photos/thumbnail` | Generate/read photo thumbnail |
| GET | `/api/photos/content` | Read original photo |
| GET | `/api/videos` | List video folders/videos |
| GET | `/api/videos/stream` | Stream original video |
| GET | `/api/videos/thumbnail` | Generate/read video thumbnail |
| GET | `/api/videos/metadata` | Read cached or extracted metadata |
| GET | `/api/docker/status` | Docker integration status |
| GET | `/api/docker/containers` | List Docker containers |
| GET | `/api/docker/images` | List Docker images |
| POST | `/api/docker/containers/{id}/start` | Start container |
| POST | `/api/docker/containers/{id}/stop` | Stop container |
| POST | `/api/docker/containers/{id}/restart` | Restart container |

## Request models

### ApplicationRequest

| Field | JSON type | Constraint |
|---|---|---|
| `name` | string | required, 1–100 characters |
| `description` | string | optional, maximum 500 characters |
| `url` | string | required, maximum 500 characters |
| `healthCheckUrl` | string | optional, maximum 500 characters |
| `icon` | string | optional, maximum 100 characters |
| `enabled` | boolean | required |

### File operations

| Model | Fields |
|---|---|
| `CreateDirectoryRequest` | `path`, `name` |
| `RenameFileRequest` | `path`, `newName` |
| `MoveFileRequest` | `path`, `destinationPath` |

`FileResponse` contains `name`, storage-relative `path`, `type` (`DIRECTORY` or `FILE`), nullable `size`, and `lastModified`.

## Core response models

| Record | Important fields |
|---|---|
| `ApplicationResponse` | `id`, `name`, `description`, `url`, `healthCheckUrl`, `icon`, `enabled`, timestamps |
| `ApplicationHealthResponse` | `status`, HTTP `statusCode`, elapsed milliseconds, timestamp |
| `SystemInfoDTO` | hostname, OS, architecture, uptime, CPU, memory, storage, instant |
| `PhotoGalleryResponse` | relative path, albums, photos |
| `VideoGalleryResponse` | relative path, folders, videos |
| `DockerStatusDTO` | `enabled`, `available`, `message` |
| `DockerContainerDTO` | Docker `Id`, names, image, state/status, labels-derived management flags |
| `DockerImageDTO` | Docker image fields |
| `UserResponse` | `id`, `username`, `enabled`, `createdAt` |

> [!NOTE]
> The API uses JSON records and also serves binary resources for downloads, photos, and videos.

## Configuration properties

| Property/environment | Default | Purpose |
|---|---|---|
| `ADMIN_USERNAME` / `app.admin.username` | `admin` | Initial administrator username |
| `ADMIN_PASSWORD` / `app.admin.password` | none | Initial administrator password |
| `STORAGE_ROOT` / `app.storage.root` | `./storage` | Local storage root |
| `THUMBNAIL_ROOT` | `./cache/thumbnails` | Photo thumbnail cache |
| `VIDEO_THUMBNAIL_ROOT` | `./cache/videos/thumbnails` | Video thumbnail cache |
| `VIDEO_METADATA_ROOT` | `./cache/videos/metadata` | Video metadata cache |
| `FFMPEG_PATH` | `ffmpeg` | FFmpeg executable |
| `FFPROBE_PATH` | `ffprobe` | FFprobe executable |
| `HOST_MONITORING_ENABLED` | `false` | Enable host file overrides |
| `HOST_HOSTNAME_PATH` | `/host/etc/hostname` | Hostname source |
| `HOST_OS_RELEASE_PATH` | `/host/etc/os-release` | OS-release source |
| `DOCKER_ENABLED` | `false` | Enable Docker API integration |
| `DOCKER_HOST_URL` | `http://localhost:2375` | Docker proxy base URL |
| `SERVER_FORWARD_HEADERS_STRATEGY` | `none` | Spring forwarded-header handling |
| `SERVER_SERVLET_SESSION_COOKIE_SECURE` | `false` | Secure session cookie |

Database properties come from Spring datasource variables in local and Compose environments:

| Property | Compose source |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://database:5432/homesystem` |
| `SPRING_DATASOURCE_USERNAME` | `homesystem` |
| `SPRING_DATASOURCE_PASSWORD` | `DB_PASSWORD` |

## Database schema

```mermaid
erDiagram
    APPLICATIONS {
        bigint id PK
        varchar name UK
        varchar description
        varchar url
        varchar health_check_url
        varchar icon
        boolean enabled
        timestamptz created_at
        timestamptz updated_at
    }
    USERS {
        bigint id PK
        varchar username UK
        varchar password
        boolean enabled
        timestamptz created_at
    }
```
