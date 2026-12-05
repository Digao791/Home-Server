# ⚙️ Engineering

## Backend entry points

[`HomeSystemApplication.java`](../src/main/java/com/project/home_system/HomeSystemApplication.java) enables Spring Boot auto-configuration and component discovery:

```java
@SpringBootApplication
public class HomeSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(HomeSystemApplication.class, args);
    }
}
```

## Security model

`SecurityConfig` combines form login with a session and CSRF protection:

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/auth/login", "/api/auth/csrf")
    .permitAll()
    .anyRequest().authenticated()
)
.sessionManagement(session ->
    session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
)
```

`/api/auth/me` is the frontend's session check. `BCryptPasswordEncoder` hashes the initial administrator password and `UserService` loads that account as a Spring `UserDetailsService`. The `/api/auth/login` form handler returns 200/401 instead of redirects, and logout invalidates the session and deletes `JSESSIONID`.

The frontend refreshes CSRF state before login and mutating calls:

```typescript
const csrf = await getCsrfToken();
headers.set(csrf.headerName, csrf.token);
```

The CSRF endpoint returns Spring's `CsrfToken`, and the frontend stores the token and header name. This is why login refreshes CSRF once before authentication and once afterward.

## Persistence

JPA entities use the `applications` and `users` tables. Flyway owns schema creation and JPA uses `ddl-auto: validate`.

```java
@Entity
@Table(name = "applications")
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }
}
```

The `@PrePersist` and `@PreUpdate` callbacks maintain timestamps without requiring service callers to set them.

`ApplicationService` uses a read-only class-level transaction and overrides writes with `@Transactional`:

```java
@Service
@Transactional(readOnly = true)
public class ApplicationService {
    @Transactional
    public ApplicationResponse create(ApplicationRequest request) {
        // uniqueness check, mapping, saveAndFlush
    }
}
```

This keeps read operations consistent while allowing method-level write transactions.

## Application health

`ApplicationHealthService` validates enabled applications and health-check URLs:

- Disabled application: `DISABLED`
- Missing or invalid HTTP(S) URL: `UNKNOWN`
- 2xx response: `ONLINE`
- Non-2xx or connection failure: `OFFLINE`

The result includes the HTTP status code and elapsed milliseconds when available. External health checks use a `RestClient` with 2-second connect and 3-second read timeouts.

## Storage safety

`StorageService` resolves every user-relative path against a canonical storage root:

```java
Path resolved = root.resolve(relative).normalize();
if (!resolved.startsWith(root)) {
    throw new ResponseStatusException(
        HttpStatus.FORBIDDEN,
        "Access outside storage is forbidden"
    );
}
```

It then rejects symbolic links and absolute paths. Uploads are first written to a `.upload-*.tmp` file in the destination directory and moved into place, which avoids exposing partial multipart copies. Directory deletion is delegated to `Files.delete`, so non-empty directories return `409 Conflict`.

`StorageInitializer` creates the storage root plus `Photos` and `Videos`.

## Photo processing

`PhotoService` accepts only JPEG, PNG, and GIF names and delegates listing/content checks to `StorageService`. `ThumbnailService`:

1. Builds a SHA-256 cache key from the absolute path, modification time, size, and thumbnail size.
2. Returns an existing cache file.
3. Reads image dimensions.
4. Rejects images over 25 million pixels.
5. Generates a 400-pixel square-constrained JPEG and atomically moves it into the cache.

The cache key is therefore invalidated by file modification or size changes.

## Video processing

`VideoService` accepts MP4/M4V, WebM, and OGV files. `VideoThumbnailService` uses FFmpeg to extract a frame at one second, while `VideoMetadataService` uses FFprobe JSON output for duration, dimensions, codecs, bitrate, and file size.

Both services use synchronized cache access and generate cache keys from media metadata:

```java
String key = MediaCacheKey.generate(
    video,
    "video-thumbnail-v1:" + properties.getThumbnailSize()
);
```

Interruptions are converted into `503`, and I/O failures into `500` by `VideoController`.

## Docker integration

The API calls Docker through a dedicated `dockerRestClient`:

- Base URL: `DOCKER_HOST_URL`
- Connect timeout: 2 seconds
- Read timeout: 30 seconds

HAProxy is the only process with socket access. It allows a strict set of paths and lifecycle methods. `DockerContainerPolicy` applies a second check:

```java
if (container.isProtectedContainer()) {
    throw new ResponseStatusException(
        HttpStatus.FORBIDDEN,
        "This container is protected"
    );
}
if (!container.isManaged()) {
    throw new ResponseStatusException(
        HttpStatus.FORBIDDEN,
        "This container is not managed by Home-System"
    );
}
```

The Docker labels come from container metadata and are not derived from the Compose container name.

## Frontend architecture

`main.tsx` wraps the SPA in `BrowserRouter` and `AuthProvider`. `ProtectedRoute` waits for initial authentication and redirects unauthenticated users to `/login`.

Most server state uses SWR. Examples include system metrics every five seconds and Docker information every five to thirty seconds. The API wrapper centralizes:

- Same-origin credentials
- CSRF header injection for mutating methods
- `ApiError(status, message)`
- JSON or empty-response decoding

The upload flow is a separate context/provider. It serializes queued files, tracks progress, supports AbortController cancellation, and refreshes relevant SWR keys after completion.

## Testing

The unit tests currently cover:

| Test suite | Focus |
|---|---|
| `ApplicationServiceTest` | CRUD mapping, duplicate names, missing entities |
| `StorageServiceTest` | uploads, downloads, rename/move/delete, traversal and root protection |
| `SystemServiceTest` | CPU/memory calculations and unavailable temperature |

Tests use Mockito and JUnit 5. Storage tests use `@TempDir`.
