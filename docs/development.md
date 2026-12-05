# 💻 Development

## Development environment

Run PostgreSQL locally or through Docker, start the API, and start Vite. PostgreSQL must satisfy the datasource settings in `application.yml` or their environment-variable overrides.

```powershell
# Terminal 1
./mvnw spring-boot:run

# Terminal 2
cd web
npm ci
npm run dev
```

The frontend scripts are:

| Command | Purpose |
|---|---|
| `npm run dev` | Start Vite |
| `npm run build` | Run TypeScript build and Vite production build |
| `npm run lint` | Run Oxlint |
| `npm run preview` | Preview the built frontend |

Backend commands:

| Command | Purpose |
|---|---|
| `./mvnw test` | Run JUnit tests |
| `./mvnw package` | Create the Spring Boot JAR |
| `./mvnw spring-boot:run` | Run the backend |

## Coding conventions

- Backend packages are organized by responsibility: `controller`, `service`, `dto`, `model`, and `repository`.
- Controllers are thin; they delegate to services and use Lombok constructor injection.
- DTOs are Java records for immutable API contracts.
- JPA entities use Lombok `@Data` and lifecycle callbacks for timestamps.
- React API modules return typed promises and never duplicate credentials/CSRF logic.
- Route screens use hooks and keep server state in SWR or React contexts.
- New filesystem operations must preserve `StorageService.resolvePath` checks.

## Adding an application registry field

A field that affects persisted applications requires coordinated updates:

1. Add the migration column under `src/main/resources/db/migration/`.
2. Update `Application`.
3. Update `ApplicationRequest` and `ApplicationResponse`.
4. Update mapping in `ApplicationService`.
5. Update the matching TypeScript type and form.

> [!NOTE]
> Use a new Flyway migration for an existing database. Do not change an applied migration in place.

## Adding a backend endpoint

Follow the existing controller-to-service pattern:

```java
@RestController
@RequestMapping("/api/example")
@RequiredArgsConstructor
public class ExampleController {
    private final ExampleService exampleService;

    @GetMapping("/{id}")
    public ExampleResponse findById(@PathVariable long id) {
        return exampleService.findById(id);
    }
}
```

- Use `@Valid` and Jakarta validation on request bodies.
- Use `ResponseStatusException` or explicit status annotations for meaningful HTTP states.
- Keep database entities out of controller JSON contracts.
- Add unit coverage for service behavior.

## Adding a frontend route

1. Create a page under `web/src/pages`.
2. Add any typed API function under `web/src/api`.
3. Add an SWR hook if server state needs cache/revalidation.
4. Register the route in `App.tsx`.
5. Add navigation in `Sidebar.tsx` when it belongs in the main shell.

Because `ProtectedRoute` is the parent of `MainLayout`, new application routes are authenticated by default unless intentionally placed outside that group.

## Working with media

Uploaded photos and videos should use the configured directories:

- `STORAGE_ROOT/Photos`
- `STORAGE_ROOT/Videos`

Supported formats are implemented explicitly in `PhotoService` and `VideoService`; adding a format requires both backend media-type support and, for video, thumbnail/stream assumptions.

## Debugging

### Authentication

The development configuration enables DEBUG/TRACE logging for Spring Security and web processing. Expect verbose request traces. In production Compose, these log levels are overridden to WARN.

### Storage

Test path resolution with `StorageServiceTest`, especially:

- absolute paths
- `..` traversal
- symbolic links
- moving directories into themselves
- reserved upload temporary names

### Docker

Check both policy layers:

1. Compose/HAProxy allow-list.
2. `homesystem.managed` and `homesystem.protected` container labels.

Use `GET /api/docker/status` to distinguish disabled integration from an unavailable Docker Engine.

## Test guidance

Add tests only for behavior that can regress:

- duplicate application names
- transaction/service mapping
- path traversal and file operation conflicts
- CPU, memory, and unavailable sensor values

Run the smallest relevant suite first, then the backend suite:

```powershell
./mvnw -Dtest=StorageServiceTest test
./mvnw test
cd web
npm run build
npm run lint
```
