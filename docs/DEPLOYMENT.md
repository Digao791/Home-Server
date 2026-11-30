# Deployment

## Target environment

The initial target is a Raspberry Pi 3 running 64-bit Raspberry Pi OS with Docker Engine and Docker Compose. The application has previously run on this device; the latest Docker lifecycle integration and TLS configuration have not yet been validated there.

## Production topology

Nginx serves the React build and proxies `/api/` to Spring Boot. PostgreSQL and the backend communicate over a private application network. The proposed Docker gateway uses a separate internal network shared only with the backend. Only the web service should publish client-facing ports.

## Build images

The production Compose configuration uses prebuilt images. From the repository root, build images with tags matching `compose.yaml`:

```bash
docker buildx build --platform linux/arm64 -f infra/Dockerfile.api -t home-system-api:1.0.0 --load .
docker buildx build --platform linux/arm64 -f infra/Dockerfile.web -t home-system-web:1.0.0 --load .
docker save -o home-system.tar home-system-api:1.0.0 home-system-web:1.0.0
```

Use `linux/amd64` instead for an x86-64 deployment. Run tests before packaging. The backend image includes the Java runtime and FFmpeg; the frontend image contains the Vite build served by Nginx.

## Transfer and start

Example using the existing Raspberry Pi hostname and account:

```bash
ssh -4 homelab@homelab.local 'mkdir -p ~/home-system/infra'
scp -4 home-system.tar compose.yaml homelab@homelab.local:~/home-system/
scp -4 infra/docker-proxy.cfg homelab@homelab.local:~/home-system/infra/
```

Transfer the proxy configuration only when the production Compose file includes that service. Create a private `.env` on the Pi with `DB_PASSWORD`, `ADMIN_USERNAME` and `ADMIN_PASSWORD`. Restrict access with `chmod 600 .env`.

On the Pi:

```bash
cd ~/home-system
docker load -i home-system.tar
docker compose pull database
# If the production proxy service is configured:
# docker compose pull docker-proxy
docker compose up -d --pull never
docker compose ps
```

The existing HTTP deployment uses `http://homelab.local`. After completing [TLS](TLS.md), use `https://homelab.local`. For offline deployment, export and transfer all required images in advance, including PostgreSQL and HAProxy when used.

## Production Docker proxy

When promoting the tested development integration, use the same HAProxy configuration and explicit startup arguments, but remove the published port. Attach the API and proxy to a dedicated `internal: true` network. Configure `DOCKER_ENABLED=true` and `DOCKER_HOST_URL=http://docker-proxy:2375` in the API service. Apply protected labels to core infrastructure. See [Docker Integration](DOCKER.md) and [Security](SECURITY.md).

## Persistent storage

| Data | Existing deployment location |
|---|---|
| PostgreSQL | Named volume mounted at `/var/lib/postgresql` |
| Personal files | `./data/storage` mapped to `/data/storage` |
| Media caches | `./data/cache` mapped to `/data/cache` |

For an external HDD, mount the filesystem on the host using a stable UUID and bind the mounted directory into the API container. Verify mount availability before starting the service. Do not format an existing disk unless data loss is intended. Multi-drive discovery and safe removal are future features. Use adequate power for the Pi and external drives.

## Resource constraints

The previously tested Pi configuration used memory limits of 512 MiB for the API, 192 MiB for PostgreSQL and 64 MiB for the web service. The proposed proxy limit is 64 MiB. The JVM was configured with `-Xms64m -Xmx256m -XX:+UseSerialGC -XX:ActiveProcessorCount=2`. These are starting values, not guaranteed capacity limits for every workload.

```bash
free -h
docker stats --no-stream
docker system df
cat /sys/fs/cgroup/cgroup.controllers
```

If the memory controller is absent, investigate the OS boot configuration. On the previously tested Pi, adding `cgroup_enable=memory cgroup_memory=1` to the existing single line in `/boot/firmware/cmdline.txt` and rebooting enabled memory accounting. Verify applicability before changing boot settings.

## Updates and recovery

Build and transfer versioned images, update Compose image tags, and recreate only the changed services. Restart Nginx after backend replacement if its upstream address becomes stale. Keep previous image tags and back up the database before migrations. Never use `docker compose down -v` during a routine update: it removes named volumes.

Back up PostgreSQL with `pg_dump` and separately back up personal files, configuration and TLS material. Test recovery on a separate environment. Media caches can generally be regenerated. A rollback may require database restoration if a migration is incompatible with the previous application version.
