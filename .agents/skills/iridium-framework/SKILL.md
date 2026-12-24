---
name: iridium-framework
description: >-
  Explains how to build, configure, run, and test applications using the Iridium
  Java framework ("Hardwired Java"), including compile-time DI, HTTP routing,
  configuration, validation, serialization, events, OpenAPI, Actuator, hot
  reloading, and in-process testing. Use whenever writing or modifying code,
  configuration, or Gradle settings in this Iridium application.
---

# Iridium Framework (Application Guide)

Iridium ("Hardwired Java") is a small, full-stack Java 25 / Gradle 9 framework.
Compile-time annotation processors generate `BeanRegistrar`, `WebRegistrar`,
validators, serialization targets, event definitions, and `META-INF/services/*`
files — there is zero runtime reflection or classpath scanning.

## Project Setup & Commands

Configured in [build.gradle.kts](../../../build.gradle.kts) via
`id("cc.asylum.iridium") version "27.0.0"`:

- Default `mainClass` is `cc.asylum.iridium.Main` (no bootstrap class needed).
- Default slots are wired dynamically from `requires` in module descriptors:
  `iridium-web` -> Undertow (`web-server`), `iridium-serialization` -> Avaje
  JSON (`json`) & Jackson XML (`xml`). WebSockets are opt-in: add
  `implementation("cc.asylum:iridium-ws")` (or a `websocket` component) to
  dynamically wire `iridium-netty-websocket` and mirror the `iridium-ws`
  annotation processor.
- Packaging: plain `jar` is disabled; `shadowJar` builds a fat JAR with
  `mergeServiceFiles()` so multiple `META-INF/services` registrars survive.
- Pre-installed extensions in this template:
  - `cc.asylum:iridium-openapi` — Swagger UI at `/api-docs`, spec at `/api-docs/openapi.json`
  - `cc.asylum:iridium-actuator` — `/actuator/health`, `/actuator/info`, `/actuator/metrics`

```bash
./gradlew iridiumDev             # Run with hot-reloading agent (recompile via ./gradlew classes)
./gradlew run                    # Run without hot reloading
./gradlew test                   # Run JUnit 5 tests
./gradlew shadowJar              # Build runnable fat JAR
./gradlew iridiumInfo            # Print resolved version, components, extensions, processors
./gradlew iridiumBeanGraph       # Write build/bean-graph.json + SVG/PNG dependency diagrams
./gradlew iridiumGenerateOpenApi # Generate API interfaces & models (when iridium.openApi.inputSpec is set)
```

## Core Programming Model

See [annotations-and-apis.md](./references/annotations-and-apis.md) for exact
fully qualified names and the full `iridium { ... }` Gradle DSL reference.

### Dependency Injection
- Mark beans with `@Component` or `@Bean` factory methods.
- Every `@Register` type (`@Component`, `@RestController`, `@WSController`,
  `@HttpClient`) **must have exactly one constructor**.
- Constructor parameters resolve from `BeanPool` by type (`T` -> `get`,
  `List<T>` -> `all`, `Optional<T>` -> `find`) unless bound by `@Value`.
- No qualifiers, scopes, or runtime proxies.

### HTTP Controllers & Threading Pitfall
- Annotate controllers with `@RestController("/prefix")` and methods with
  `@GET`, `@POST`, `@PUT`, `@PATCH`, `@DELETE`, `@HEAD`, `@OPTIONS`, or `@PUSH`.
  See [GreetingController.java](../../../src/main/java/com/example/iridium/controller/GreetingController.java).
- Bind inputs with `@PathVariable`, `@RequestParam`, `@RequestHeader`,
  `@CookieValue`, and `@RequestBody`.
- Return `Response<T>` (`Response.ok(...)`, `Response.created(uri).body(...)`,
  `Response.noContent().build()`, `Response.notFound()`, `Response.status(code)`).
- **Critical threading pitfall:** Handlers without a request body execute
  **inline on the Undertow IO thread** (body-reading handlers offload to virtual
  threads). Mark blocking bodyless handlers (or their controller class) with
  `@Blocking`, or set `iridium.server.offload-all=true`.

### Middleware
- Implement `cc.asylum.iridium.web.middleware.Middleware` as a `@Component`.
- Runs in ascending `priority()`; short-circuit by not calling `next.proceed()`.

### Configuration
- Lookup order: CLI args > env vars > system properties > classpath
  (`application.yml` / `application.yaml` / `application.properties`, base then
  profile). See [application.yml](../../../src/main/resources/application.yml).
- Bind via `@ConfigurationProperties("prefix")` records (with `@Default`,
  `@Nullable`, and compact-constructor invariants) — see
  [AppConfig.java](../../../src/main/java/com/example/iridium/config/AppConfig.java)
  — or `@Value` constructor DI. Avoid manual `Config.*` or `ConfigLookup`
  calls. Missing required keys fail startup.
- Built-in server keys: `iridium.server.host` (`0.0.0.0`),
  `iridium.server.port` (`8080`), `iridium.server.offload-all` (`false`).
- Built-in WebSocket keys (when `iridium-ws` is enabled): `iridium.ws.host`
  (`0.0.0.0`), `iridium.ws.port` (`8081`), `iridium.ws.max-frame-size`
  (`65536`, clamped `>= 1024`), `iridium.ws.client.url` (optional default
  outbound target URL).

### Serialization
- Annotate DTOs/records with `@Serializable`
  ([GreetingResponse.java](../../../src/main/java/com/example/iridium/model/GreetingResponse.java)).
- JSON (Avaje) and XML (Jackson) mappers are wired by default.

### Validation & HTML Escaping
- Annotate fields/record components with constraints (`@NotNull`, `@NotBlank`,
  `@NotEmpty`, `@Email`, `@Size`, `@Min`, `@Max`, `@Pattern`, `@Positive`, etc.)
  and `@EscapeHtml`.
- Use `@Valid` on controller parameters, or call `Validation.validate(obj)`
  (returns `Result`) and `Validation.escape(obj)`.

### Events & Application Lifecycle
- Annotate event records/classes with `@Event` and handler methods with
  `@Subscribe(priority = ...)`.
- Publish via `EventBus.publish(...)` (returns `Result<Unit, ...>` — a full
  lane is an error value, not a thrown exception).
- Hook startup/shutdown by subscribing to `StartupEvent` and `ShutdownEvent`
  (`cc.asylum.iridium.event.*`, published synchronously by
  `EventBusLifecycle`), or implement
  `cc.asylum.iridium.core.lifecycle.ApplicationLifecycle` (prefer `@Component`
  with constructor DI; `BeanPool` takes precedence over `@ServiceProvider`) to
  participate in startup, reload, keep-alive, and reverse-priority shutdown
  orchestrated by `cc.asylum.iridium.Iridium`.

### OpenAPI
- **Annotation-first:** Annotate controllers with `@OpenApiTag`, `@OpenApi`,
  `@OpenApiOperation`, `@OpenApiParameter`, `@OpenApiResponse`,
  `@OpenApiRequestBody`.
- **Contract-first:** Configure `iridium { openApi { inputSpec.set(...); basePackage.set(...); openApiAnnotations.set(true) } }`
  and implement the generated `*Api` interfaces (auto-registered via
  `@Register(inherited = true)`).

### Actuator
- Implement `HealthIndicator` as a `@Component` to contribute custom health
  checks — see [AppHealthIndicator.java](../../../src/main/java/com/example/iridium/health/AppHealthIndicator.java).

### Error Handling (`Result<T, E>`)
- `Result<T, E>` (`Ok`, `Err`, `Unit`) is used across expected failures
  (`Config`, `EventBus`, `Validation`, `ObjectMapper`). Startup and
  programming errors throw.

## Testing & Conventions

- **Fast in-process tests:** Mirror
  [ApplicationTest.java](../../../src/test/java/com/example/iridium/ApplicationTest.java):
  call `BeanPool.initialize()`, `Router.load()`, and
  `router.dispatch(new Request(method, path, headers, queryParams, cookies, body))`
  to exercise routing, middleware, validation, serialization, events, OpenAPI,
  and Actuator without opening a socket.
- **Avoid `@Internal` types:** Application packages outside `cc.asylum.iridium.*`
  must not reference `@Internal` framework types (`InternalUsageProcessor` emits
  compiler warnings).
- **Code style (`.editorconfig`):** UTF-8, LF, 2-space indent for Java, max
  line length 160.

## Verification

1. `./gradlew test` — run unit and in-process integration tests.
2. `./gradlew iridiumInfo` — confirm resolved components, extensions, and processors.
3. `./gradlew shadowJar` — verify fat JAR builds with merged service files.
4. `./gradlew iridiumBeanGraph` — inspect `build/bean-graph.json` for unresolved
   dependencies after wiring changes.
