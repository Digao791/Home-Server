# Docker Integration

## Overview

Home-System communicates with the Docker Engine HTTP API through Spring RestClient and a restricted HAProxy gateway. The browser never accesses the Docker socket directly.

```mermaid
flowchart LR
    React --> DockerController --> DockerService --> RestClient --> HAProxy --> Engine[Docker Engine]
    DockerService --> Policy[Container authorization policy]
```

## Development setup

From the repository root, start the dedicated proxy:

```bash
docker compose -f compose.docker-dev.yml up -d
curl http://127.0.0.1:2375/_ping
```

The expected response is `OK`. On Windows, use `curl.exe`. Enable integration in the backend process with `DOCKER_ENABLED=true` and `DOCKER_HOST_URL=http://127.0.0.1:2375`. See [Development](DEVELOPMENT.md).

The development proxy publishes port 2375 only on loopback. Its Compose project name is `home-docker-dev`, separate from the database project.

## API contracts

| Method | Home-System endpoint | Docker Engine endpoint |
|---|---|---|
| GET | `/api/docker/status` | `/_ping` |
| GET | `/api/docker/containers` | `/containers/json?all=true` |
| GET | `/api/docker/images` | `/images/json` |
| POST | `/api/docker/containers/{id}/start` | `/containers/{id}/start` |
| POST | `/api/docker/containers/{id}/stop` | `/containers/{id}/stop` |
| POST | `/api/docker/containers/{id}/restart` | `/containers/{id}/restart` |

The status endpoint distinguishes disabled integration from an unavailable engine. Lifecycle requests require the full 64-character lowercase hexadecimal container ID. Successful lifecycle operations return HTTP 204 from Home-System.

## Authorization

| Container labels | Management policy |
|---|---|
| None | Read-only |
| `homesystem.managed=true` | Lifecycle operations allowed |
| `homesystem.protected=true` | Lifecycle operations denied |
| Both | Protection takes precedence |

Apply labels when creating containers or recreating Compose services. Protect the Home-System database, API, web server and proxy. The backend must enforce this policy independently of the frontend.

## HAProxy configuration

The configuration resides in `infra/docker-proxy.cfg`. The following is the development configuration used for lifecycle testing:

```haproxy
global
    log stdout format raw local0
    maxconn 32

defaults
    mode http
    log global
    option httplog
    timeout connect 3s
    timeout client 60s
    timeout server 60s

frontend docker_api
    bind :2375
    acl is_get method GET
    acl is_post method POST
    acl allowed_read path -i /_ping
    acl allowed_read path -i /version
    acl allowed_read path -i /info
    acl allowed_read path -i /containers/json
    acl allowed_read path -i /images/json
    acl allowed_lifecycle path_reg ^/containers/[a-f0-9]{64}/(start|stop|restart)$
    http-request allow if is_get allowed_read
    http-request allow if is_post allowed_lifecycle
    http-request deny deny_status 403
    default_backend docker_engine

backend docker_engine
    server docker /var/run/docker.sock
```

Save the file with a final newline. Use a read-only bind mount with `create_host_path: false` for the configuration file. The proxy filters methods and paths, not container labels or all query parameters. It is not a complete authorization boundary; see [Security](SECURITY.md).

## Backend and frontend behavior

`DockerService` checks integration availability, retrieves container information, validates the management policy and submits the lifecycle request. The frontend uses `useDocker` and SWR to refresh container state after mutations. Buttons are disabled according to container state and management eligibility.

The lifecycle request must explicitly specify an empty body. This resolved a Docker HTTP 400 error observed during Start operations:

```java
dockerRestClient.post()
    .uri("/containers/{id}/{action}", id, actionPath)
    .contentLength(0)
    .retrieve()
    .toBodilessEntity();
```

Here `actionPath` represents the lowercase path value of the existing action enum. Log upstream status and response details on failure without exposing sensitive infrastructure information to clients.

## Validation

Create a disposable test container:

```bash
docker run -d --name managed-test --label homesystem.managed=true nginx:alpine
```

Test Stop, Start and Restart through the interface. Also create disposable unlabeled and protected containers and verify that authenticated, CSRF-valid requests to the backend are rejected with HTTP 403. Verify that forbidden proxy paths are rejected:

```bash
curl -i -X POST http://127.0.0.1:2375/containers/create
```

Expected: HTTP 403. Remove only the disposable test containers after testing. Listing and all three lifecycle operations have been confirmed in local development; negative authorization tests and production deployment still require validation.

## Troubleshooting

| Symptom | Action |
|---|---|
| HAProxy exits with usage output | Inspect entrypoint, command and mounted configuration. |
| Configuration is a directory | Check the source path; use `create_host_path: false`. |
| Missing LF on last line | Add a final newline and save as UTF-8. |
| Docker integration disabled | Set backend environment variables and restart it. |
| Start returns HTTP 502 | Inspect upstream response and verify `.contentLength(0)`. |
| Vite ECONNREFUSED | Verify Spring Boot is listening on port 8080. |

```bash
docker compose -f compose.docker-dev.yml logs --tail 30 docker-proxy
docker compose -f compose.docker-dev.yml run --rm --no-deps --entrypoint /usr/local/sbin/haproxy docker-proxy -c -f /usr/local/etc/haproxy/haproxy.cfg
```

See [Deployment](DEPLOYMENT.md) for production isolation and [Roadmap](ROADMAP.md) for planned Docker features.
