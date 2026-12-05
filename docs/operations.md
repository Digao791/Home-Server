# 🐳 Operations

## Compose topology

```mermaid
flowchart LR
    H[Host port 80/443] --> W[home-web]
    W -->|/api| A[home-api]
    A -->|5432| D[home-database]
    A -->|2375| P[home-docker-proxy]
    P -->|Docker socket| X[Docker Engine]
    A -->|bind mounts| F[Storage and cache]
```

The base stack defines:

| Service | Published port | Memory limit | Key storage |
|---|---|---|---|
| `database` | None | 192 MB | `postgres_data` |
| `api` | None | 512 MB | `./data/storage`, `./data/cache` |
| `web` | 80:80 | 64 MB | Nginx static output |
| `docker-proxy` | None | 64 MB | Read-only Docker socket |

PostgreSQL tuning is constrained to 32 MB shared buffers, 20 connections, and 2 MB work memory.

## Persistence

| Data | Location |
|---|---|
| PostgreSQL | Docker volume `postgres_data` |
| Uploaded/general files | `./data/storage` |
| Photo thumbnails | `./data/cache/photos` |
| Video thumbnails | `./data/cache/videos/thumbnails` |
| Video metadata | `./data/cache/videos/metadata` |

Both storage and cache bind mounts are also used through container-specific paths:

- API storage root: `/data/storage`
- Photo thumbnails: `/data/cache/photos`
- Video thumbnails: `/data/cache/videos/thumbnails`
- Video metadata: `/data/cache/videos/metadata`

The API image adds FFmpeg; `ffprobe` is included in the FFmpeg package.

## Base deployment

```powershell
docker compose up -d
docker compose ps
docker compose logs --tail=100 api
docker compose logs --tail=100 web
```

Database startup is health-gated. The API waits for `pg_isready` before starting.

## HTTPS deployment

Apply the HTTPS override:

```powershell
docker compose -f compose.yml -f compose.https.yml up -d
```

The override:

- switches the web host port to `443:443`
- mounts the certificate and key read-only
- uses `infra/nginx.https.conf`
- redirects HTTP to HTTPS
- forwards HTTPS, host, and port headers to Spring
- sets secure session cookies

Spring `SERVER_FORWARD_HEADERS_STRATEGY=framework` is necessary for framework-aware forwarding in this mode.

## Docker security

`docker-proxy.cfg` allows only:

- `GET /_ping`
- `GET /version`
- `GET /info`
- `GET /containers/json`
- `GET /images/json`
- lifecycle POST routes for full 64-character container IDs

All other requests return `403`. The proxy runs on an internal bridge network and receives the Docker socket read-only.

`DockerContainerPolicy` is a second guard:

- containers labeled `homesystem.protected=true` cannot be changed
- containers lacking `homesystem.managed=true` cannot be changed

The Compose core containers are protected, but also verify management labels before exposing lifecycle controls to an operator.

## Resource limits

| Component | Limit |
|---|---|
| PostgreSQL | 192 MB |
| API | 512 MB |
| Web | 64 MB |
| Docker proxy | 64 MB |
| JVM | 64 MB initial heap, 256 MB maximum |

The API uses the serial garbage collector and `ActiveProcessorCount=2` in Compose.

## CI/CD

The main workflow triggers for pushes to `main` that change `src/**`, pull requests to `main`, and manual dispatch.

It calls `backend-ci.yml`, which:

1. checks out the repository
2. sets up Temurin JDK 21
3. runs `mvn --batch-mode test`
4. runs `mvn -DskipTests package`

The workflow tests backend code only; it does not build or test the React application or container images.

## Backup considerations

Existing operational procedures do not include automated backup scripts. For a manual backup:

1. stop or quiesce write traffic
2. dump PostgreSQL
3. archive `./data/storage`
4. optionally archive cache data, though it can be regenerated

> [!WARNING]
> Cache directories are disposable, but PostgreSQL and `./data/storage` contain state that is not stored elsewhere.

## Troubleshooting

| Problem | Check |
|---|---|
| API restart loop | Database logs and required environment variables |
| Web 502 | Nginx access/error logs and API reachability |
| Login session drops | HTTPS override and `JSESSIONID` secure-cookie settings |
| Upload timeout | Nginx 600-second proxy timeout and 2100 MB limits |
| Missing host metrics | Host bind mounts and `HOST_MONITORING_ENABLED` |
| Docker 403 | HAProxy allow-list and container labels |
| Slow/empty thumbnail | FFmpeg/FFprobe availability and cache permissions |

Useful commands:

```powershell
docker compose exec api curl -s http://localhost:8080/api/health
docker compose exec database pg_isready -U homesystem -d homesystem
docker compose logs --tail=200 api
docker compose logs --tail=200 docker-proxy
```
