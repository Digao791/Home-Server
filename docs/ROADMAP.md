# Roadmap

This roadmap distinguishes implemented features from validation work and proposed functionality. Priorities may change as development progresses.

## Implemented

- [x] Session authentication and CSRF protection.
- [x] System monitoring dashboard.
- [x] Application registration and backend health-check endpoint.
- [x] File browsing, upload, download and organization.
- [x] Photo gallery and cached thumbnails.
- [x] Video streaming, thumbnails and metadata.
- [x] Docker container and image listing.
- [x] Docker Start, Stop and Restart, confirmed in local development.
- [x] Initial Raspberry Pi deployment.

## Phase 1 — Security and deployment validation

- [ ] Configure private CA and HTTPS termination at Nginx.
- [ ] Verify certificate trust, Secure cookies and CSRF over HTTPS.
- [ ] Validate unmanaged and protected container rejection at the backend.
- [ ] Validate Docker gateway isolation in production.
- [ ] Deploy and measure the latest Docker integration on Raspberry Pi.
- [ ] Verify uploads over HTTPS and on mobile devices.

## Phase 2 — Docker observability

- [ ] Collect per-container CPU and memory metrics.
- [ ] Display network and block I/O.
- [ ] Provide bounded container log retrieval.
- [ ] Display container ports, networks, volumes and configuration details with sensitive values redacted.
- [ ] Measure polling overhead and avoid unnecessary requests on low-resource hardware.

## Phase 3 — Application orchestration

- [ ] Associate registered applications with one or more containers.
- [ ] Combine application health and container lifecycle status.
- [ ] Start and stop registered applications from the dashboard.
- [ ] Support controlled container creation from approved local images.
- [ ] Define safe port, volume, environment and resource-limit policies.
- [ ] Support authorized removal with explicit confirmation and persistent-data safeguards.

Container provisioning must not expose unrestricted Docker configuration or host mounts. Design and validate the authorization model before enabling these operations.

## Phase 4 — Storage and reliability

- [ ] Support multiple external storage devices and media libraries.
- [ ] Detect unavailable mounts and prevent accidental writes to the system disk.
- [ ] Implement safe device removal and transfer operations.
- [ ] Define backup and restore workflows.
- [ ] Expand backend, frontend and integration test coverage.
- [ ] Optimize memory usage and media processing on ARM64.

## Completion criteria

A feature is complete when its API and interface behavior are validated, relevant authorization and failure cases are tested, documentation is updated, and resource impact is acceptable for the target device. Production readiness is tracked separately from local development success.
