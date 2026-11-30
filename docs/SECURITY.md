# Security

## Scope and trust boundaries

Home-System is intended for a private network. It handles personal files, administrator sessions and privileged Docker operations. A private network alone does not guarantee confidentiality or authorization.

## Authentication

Spring Security provides session-based authentication. The initial administrator is provisioned from `ADMIN_USERNAME` and `ADMIN_PASSWORD`; passwords are hashed with BCrypt. Use strong unique credentials and never commit `.env` files.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/auth/csrf` | Obtain CSRF token |
| POST | `/api/auth/login` | Authenticate with form credentials |
| GET | `/api/auth/me` | Retrieve current user |
| POST | `/api/auth/logout` | Invalidate session |

Protected endpoints require an authenticated session. State-changing requests require a valid CSRF token. The frontend API client manages token retrieval and refresh after authentication. The session cookie should be HttpOnly and SameSite=Lax; enable Secure in HTTPS production only. See [TLS](TLS.md) for the proposed configuration.

## Filesystem security

Storage operations must remain within the configured storage root. Validate normalized paths, reject traversal and absolute paths, and prevent symbolic links from escaping the root. Apply these checks to uploads, downloads, media access, moves, renames and deletion. Avoid overwriting existing files unintentionally. Treat externally mounted storage as unavailable when its mount is missing, rather than writing to the system disk.

## Docker security

The backend validates `homesystem.managed` and `homesystem.protected` labels before lifecycle operations. HAProxy restricts the Docker API methods and paths that may reach the engine. See [Docker Integration](DOCKER.md).

Important limitations:

- A read-only bind mount of the Docker socket does not make Docker API requests read-only.
- HAProxy does not enforce container labels. A client with direct proxy access can bypass backend label checks.
- Path allowlisting does not automatically constrain query parameters or request bodies.
- Docker socket access remains highly privileged. Compromise of the proxy or backend may have host-level consequences.

Keep the proxy on an isolated internal network in production, without publishing port 2375. Do not expose the database or backend directly to clients. Review every new Docker API permission before enabling it.

## Application health checks

Health-check URLs cause server-side HTTP requests. Restrict who can configure them, validate schemes and destinations, apply timeouts, and consider redirect handling and network allowlists. Private network services are legitimate targets in this project, so a blanket private-address block may be unsuitable. A dedicated destination policy is recommended; comprehensive SSRF protection has not been verified.

## Transport security

HTTPS termination at Nginx is planned, not yet implemented. Until enabled, HTTP traffic can expose credentials, session cookies and personal data to network observers. Do not expose the current HTTP deployment to the internet. Internal Docker traffic will remain unencrypted in the initial TLS design. See [TLS](TLS.md).

## Operational checklist

- [ ] Replace default credentials and restrict access to environment files.
- [ ] Confirm backend and database ports are not published in production.
- [ ] Confirm Docker proxy is isolated and forbidden endpoints return 403.
- [ ] Test backend rejection of unmanaged and protected containers.
- [ ] Enable HTTPS and validate certificate trust and Secure cookies.
- [ ] Back up database and personal files; test restoration.
- [ ] Review dependencies, container images and logs periodically.

These are verification requirements, not claims that all controls have already been tested.
