# 🚀 Getting Started

## Prerequisites

| Component | Development | Docker deployment |
|---|---|---|
| Java | JDK 21 | Not needed on the host |
| Maven | Wrapper included | Not needed on the host |
| Node.js | 22+ recommended | Not needed on the host |
| PostgreSQL | Required locally if not containerized | Provided by Compose |
| Docker | Optional for Docker integration | Required for Compose |
| FFmpeg/FFprobe | Required for video thumbnails and metadata | Included in the API image |

The backend uses Java 21, as declared in [`pom.xml`](../pom.xml). The frontend package scripts are in [`web/package.json`](../web/package.json).

## Docker deployment

1. Create `.env` in the repository root.

```env
DB_PASSWORD=replace-me
ADMIN_USERNAME=admin
ADMIN_PASSWORD=replace-me
```

`DB_PASSWORD` and `ADMIN_PASSWORD` are mandatory in [`compose.yml`](../compose.yml). `ADMIN_USERNAME` defaults to `admin`.

2. Build the application images.

```powershell
docker build -f infra/Dockerfile.api -t home-system-api:1.0.0 .
docker build -f infra/Dockerfile.web -t home-system-web:1.0.0 .
```

The API Dockerfile uses a Maven build stage and adds FFmpeg to the Java runtime image. The web Dockerfile installs dependencies with `npm ci`, runs `npm run build`, and serves `dist/` from Nginx.

3. Start the stack.

```powershell
docker compose up -d
```

4. Verify containers and health.

```powershell
docker compose ps
curl http://localhost/api/health
```

The health endpoint is implemented by `HealthController` and returns the plain text `OK`.

## Local backend

Create a local PostgreSQL database named `homesystem` and start the backend:

```powershell
./mvnw spring-boot:run
```

The default datasource in [`application.yml`](../src/main/resources/application.yml) uses `localhost:5432/homesystem`, username `homesystem`, and password `homesystem`. Flyway runs migrations before normal JPA validation (`ddl-auto: validate`). Set `ADMIN_USERNAME` and `ADMIN_PASSWORD` before first startup if you do not want the development defaults.

To test Docker integration while developing the backend locally, start the Docker proxy override:

```powershell
docker compose -f compose.docker-dev.yml up -d
```

The proxy publishes HAProxy on `127.0.0.1:2375` and forwards only its allow-listed Docker Engine routes. Start the backend with `DOCKER_ENABLED=true` and `DOCKER_HOST_URL=http://localhost:2375`.

## Local frontend

```powershell
cd web
npm ci
npm run dev
```

[`vite.config.ts`](../web/vite.config.ts) proxies `/api` to `http://localhost:8080`, so the frontend and backend can run separately on their default ports. In the repository's Compose deployment, Nginx handles this routing instead.

## HTTPS deployment

Combine the base Compose file with the HTTPS override:

```powershell
docker compose -f compose.yml -f compose.https.yml up -d
```

The override expects:

- TLS certificate: `/etc/homelab/tls/homelab.crt`
- TLS private key: `/etc/homelab/tls/homelab.key`

It redirects port 80 to HTTPS on port 443 and enables secure session cookies.

> [!CAUTION]
> Keep private keys outside the repository and restrict their filesystem permissions.

## Setup troubleshooting

| Symptom | Likely cause | Action |
|---|---|---|
| API cannot start | Missing `DB_PASSWORD` or database not ready | Check `.env` and `docker compose ps database` |
| Login fails | Initial administrator was not configured | Set `ADMIN_PASSWORD`; the initializer only creates a missing username |
| Upload is rejected | Size or proxy limit exceeded | Check the 2 GB application limit and Nginx `client_max_body_size` |
| Docker page says unavailable | Docker integration disabled or proxy unreachable | Set `DOCKER_ENABLED=true` and verify `docker-proxy` |
| HTTPS page fails | Certificate/key missing or names mismatch | Verify both bind-mounted paths and `homelab.local` DNS |
