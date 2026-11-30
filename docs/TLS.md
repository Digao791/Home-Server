# TLS and HTTPS

**Status: proposed implementation.** The existing deployment has not yet been migrated to HTTPS.

## Design

Terminate TLS at Nginx using a certificate issued by a private certificate authority (CA). This supports the local hostname `homelab.local` without requiring internet access for certificate issuance. Each client must trust the private CA. Internal traffic remains HTTP in the initial design; this is not end-to-end encryption or mutual TLS.

## Generate certificates

Run the following OpenSSL commands on a trusted administration machine using a Bash-compatible shell. Keep the CA private key off the Raspberry Pi and outside the repository.

```bash
umask 077
mkdir -p ~/homelab-pki
cd ~/homelab-pki
openssl genrsa -aes256 -out ca.key 4096
openssl req -x509 -new -key ca.key -sha256 -days 3650 \
  -subj '/CN=Home-System Local CA' \
  -addext 'basicConstraints=critical,CA:TRUE,pathlen:0' \
  -addext 'keyUsage=critical,keyCertSign,cRLSign' -out ca.crt
openssl genrsa -out server.key 2048
openssl req -new -key server.key -subj '/CN=homelab.local' -out server.csr
cat > server.ext <<'EXT'
basicConstraints=critical,CA:FALSE
keyUsage=critical,digitalSignature,keyEncipherment
extendedKeyUsage=serverAuth
subjectAltName=DNS:homelab.local
EXT
openssl x509 -req -in server.csr -CA ca.crt -CAkey ca.key \
  -CAcreateserial -out server.crt -days 365 -sha256 -extfile server.ext
openssl verify -CAfile ca.crt server.crt
```

The certificate covers `homelab.local`, not arbitrary IP addresses or additional hostnames. Add appropriate SAN entries and reissue if other names are required. Verify the CA fingerprint before distributing `ca.crt`.

## Install trust and server files

Install only the public CA certificate (`ca.crt`) in the trusted root store of each authorized client. On Windows, use the Trusted Root Certification Authorities store; browser-specific stores may also require configuration. Mobile platforms have different trust settings. Never distribute `ca.key`.

Copy `server.crt` and `server.key` securely to the Pi under `~/home-system/infra/tls/`. Restrict the private key to the deployment owner and ensure the Nginx master process can read it. Exclude `infra/tls/` from Git and the Docker build context. Mount the files at runtime rather than baking them into an image.

## Nginx configuration

Replace the existing HTTP server configuration with the following proposed configuration, preserving the upload and streaming settings:

```nginx
server {
    listen 80;
    server_name homelab.local;
    return 308 https://homelab.local$request_uri;
}
server {
    listen 443 ssl;
    server_name homelab.local;
    ssl_certificate /etc/nginx/tls/server.crt;
    ssl_certificate_key /etc/nginx/tls/server.key;
    ssl_protocols TLSv1.2 TLSv1.3;
    root /usr/share/nginx/html;
    index index.html;
    client_max_body_size 2100m;
    location / {
        try_files $uri $uri/ /index.html;
    }
    location /api/ {
        proxy_pass http://api:8080;
        proxy_http_version 1.1;
        proxy_set_header Host $http_host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $remote_addr;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_set_header X-Forwarded-Host $host;
        proxy_set_header X-Forwarded-Port $server_port;
        proxy_set_header Forwarded "";
        proxy_request_buffering off;
        proxy_buffering off;
        proxy_connect_timeout 10s;
        proxy_send_timeout 600s;
        proxy_read_timeout 600s;
    }
}
```

The fixed redirect hostname avoids reflecting arbitrary Host headers. Forwarded headers are set by the trusted edge proxy rather than accepted directly from clients. Rebuild the web image if Nginx configuration is copied into it by the Dockerfile.

## Compose changes

Merge these settings into the existing services; do not replace unrelated configuration:

```yaml
services:
  web:
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - type: bind
        source: ./infra/tls
        target: /etc/nginx/tls
        read_only: true
        bind:
          create_host_path: false
  api:
    environment:
      SERVER_FORWARD_HEADERS_STRATEGY: framework
      SERVER_SERVLET_SESSION_COOKIE_SECURE: "true"
      SERVER_SERVLET_SESSION_COOKIE_HTTP_ONLY: "true"
      SERVER_SERVLET_SESSION_COOKIE_SAME_SITE: lax
```

The backend must not publish its port to clients. Keep the Secure cookie setting production-specific so local Vite development over HTTP continues to work. Relative frontend API URLs require no change for HTTPS.

## Validation

After deploying the updated images and configuration:

```bash
docker compose exec web nginx -t
curl -I http://homelab.local
curl --cacert ca.crt -I https://homelab.local
openssl s_client -connect homelab.local:443 -servername homelab.local \
  -CAfile ca.crt -verify_hostname homelab.local -verify_return_error </dev/null
```

Verify the redirect, trusted certificate chain and hostname, successful login/logout, Secure and HttpOnly session cookie attributes, CSRF-protected mutations, uploads, downloads, video seeking and Docker operations. Confirm that direct backend and proxy access is unavailable from the LAN. Do not use `curl -k` or disable browser certificate verification as a permanent workaround.

## Renewal and maintenance

Check expiration periodically with `openssl x509 -in server.crt -noout -enddate`. Reissue the server certificate before expiry, replace the runtime certificate files, validate Nginx configuration and reload Nginx. Keep the CA key encrypted and backed up offline. If the CA key is compromised, replace the CA and remove its trust from every client. If a server key is compromised, replace the key and certificate and consider client-side revocation or trust changes; private PKI revocation is not implemented by this guide.

See [Security](SECURITY.md) and [Deployment](DEPLOYMENT.md).
