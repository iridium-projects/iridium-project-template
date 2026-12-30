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
`id("io.iridium4j") version "27.0.0"` and [settings.gradle.kts](../../../settings.gradle.kts)
via `id("iridium.settings") version "27.0.0"`:

- Default `mainClass` is `io.iridium4j.Main` (no bootstrap class needed).
- **Repositories & `mavenLocal()` scoping:** `io.iridium4j` does **not** mutate
  `project.repositories`. This template uses `iridium.settings` (which sets
  `repositoriesMode` convention `PREFER_SETTINGS`, defers fallback repository
  registration to `settingsEvaluated`, and scopes `mavenLocal()` to
  `io.iridium4j` / `iridium` plus optional `-Piridium.local.groups`), and scopes
  `pluginManagement` `mavenLocal()` to `io.iridium4j` / `iridium`. Standalone
  apps **without** `iridium.settings` must declare `repositories { mavenCentral() }`
  (or `dependencyResolutionManagement.repositories`).
- Default slots are wired dynamically from `requires` in module descriptors:
  `iridium-web` -> Undertow (`web-server`), `iridium-serialization` -> Avaje
  JSON (`json`) & Jackson XML (`xml`). WebSockets are opt-in: add
  `implementation("io.iridium4j:iridium-ws")` (or a `websocket` component) to
  dynamically wire `iridium-websocket-netty` and mirror the `iridium-ws`
  annotation processor.
- Packaging: plain `jar` is disabled; `shadowJar` builds a fat JAR with
  `DuplicatesStrategy.EXCLUDE` (preserving application resources such as
  `log4j2.xml` ahead of dependency defaults), `DuplicatesStrategy.INCLUDE` +
  `mergeServiceFiles()` for `META-INF/services/**`, excludes
  `META-INF/iridium/**`, and fails the build if duplicate generated registrar
  classes or `META-INF/services/io.iridium4j.*` providers collide.
- Dev mode: `iridiumDev` binds JDWP to `127.0.0.1` by default when
  `iridium.dev.debug` is enabled (`iridium { dev { debugHost.set("127.0.0.1") } }`).
- Lombok is automatically wired onto `compileOnly`, `annotationProcessor`,
  `testCompileOnly`, and `testAnnotationProcessor` (never packaged into the
  runtime classpath or fat JAR).
- Pre-installed extensions in this template:
  - `io.iridium4j:iridium-openapi` — Swagger UI at `iridium.openapi.path`
    (default `/api-docs`) and spec at `<path>/openapi.json`; toggleable via
    `iridium.openapi.enabled` (`true`).
  - `io.iridium4j:iridium-actuator` — `/actuator/health` enabled by default
    (offloaded onto blocking worker threads); `/actuator/info` and
    `/actuator/metrics` are **disabled (`404`) by default** — opt in with
    `iridium.actuator.info-enabled=true` / `iridium.actuator.metrics-enabled=true`.
    Master toggle: `iridium.actuator.enabled` (`true`), health toggle:
    `iridium.actuator.health-enabled` (`true`).

```bash
./gradlew iridiumDev             # Run with hot-reloading agent (recompile via ./gradlew classes)
./gradlew run                    # Run without hot reloading
./gradlew test                   # Run JUnit 5 tests
./gradlew iridiumValidate        # Validate config, component slots, and bean graph at build time
./gradlew shadowJar              # Build runnable fat JAR
./gradlew iridiumInfo            # Print resolved version, components, extensions, processors
./gradlew iridiumBeanGraph       # Write build/bean-graph.json + SVG/PNG dependency diagrams
./gradlew iridiumGenerateOpenApi # Generate API interfaces & models (when iridium.openApi.inputSpec is set)
```

## Core Programming Model

See [annotations-and-apis.md](./references/annotations-and-apis.md) for exact
fully qualified names and the full `iridium { ... }` Gradle DSL reference.

### Dependency Injection, Meta-Annotations, Conditions & Compile-Time AOP
- Mark beans with `@Component` or `@Bean` factory methods, or compose reusable stereotypes with meta-annotations and `@AliasFor` (`io.iridium4j.codegen.AliasFor`).
- **`@DefaultBean`** (`io.iridium4j.core.component.DefaultBean`): Fallback bean automatically shadowed whenever any non-default active bean matches the same name or lookup type.
- **Declarative conditions** (`io.iridium4j.core.condition.*`): Gate beans, `@Bean` factories, controllers, and routes with `@RequiresProperty`, `@RequiresBean`, or `@RequiresMissingBean`.
- **Zero-reflection compile-time AOP** (`io.iridium4j.core.aop.*`): Define `@InterceptorBinding` annotations and `@Interceptor` `MethodInterceptor` beans; non-final managed beans receive generated `<Type>$$Intercepted` subclasses at compile time.
- **Caching (`io.iridium4j:iridium-cache`)**: Use `@Cacheable` and `@CacheEvict` on non-final beans, backed by `@DefaultBean InMemoryCacheBackend` (override by supplying a custom `@Component` implementing `CacheBackend`).
- Every `@Register` type (`@Component`, `@Service`, `@Middleware`, `@Interceptor`, `@HealthIndicator`, `@RestController`, `@WSController`, `@HttpClient`) wires its sole constructor automatically; when declaring multiple constructors, annotate the target constructor with `@Inject` (`io.iridium4j.core.component.Inject`).
- Constructor parameters resolve from `BeanPool` by type (`T` -> `get`, `List<T>` -> `all`, `Optional<T>` -> `find`) unless bound by `@Value`.
- `BeanPool.register` rejects duplicate non-default bean names across modules.

### HTTP Controllers, Clients, Responses & Threading Pitfall
- Annotate controllers with `@RestController("/prefix")` (or composed stereotypes) and methods with `@GET`, `@POST`, `@PUT`, `@PATCH`, `@DELETE`, `@HEAD`, `@OPTIONS`, or `@PUSH`. Route paths support `${property:default}` placeholders and `@RequiresProperty` guards. See [GreetingController.java](../../../src/main/java/com/example/iridium/controller/GreetingController.java).
- `@HttpClient` interfaces support composed stereotypes, optional `value()`, `${property:default}` base URLs, and `@GET`/`@POST`/`@PUT`/`@PATCH`/`@DELETE`/`@HEAD`/`@OPTIONS` alongside `@RequestMapping`.
- Bind inputs with `@PathVariable`, `@RequestParam`, `@RequestHeader`,
  `@CookieValue`, and `@RequestBody`.
  - JSON object `@RequestBody` routes require `Content-Type: application/json`
    or `application/*+json` (returning `415 Unsupported Media Type` otherwise).
  - Boolean request parameters use strict parsing (`true`/`yes`/`on`/`1` and
    `false`/`no`/`off`/`0`; invalid literals return `400`).
- Return `Response<T>` (`Response.ok(...)`, `Response.created(uri).body(...)`,
  `Response.noContent().build()`, `Response.notFound()`,
  `Response.unsupportedMediaType()`, `Response.status(code)`).
  - Multi-value headers are supported via `BodyBuilder#addHeader`,
    `BodyBuilder#cookie` (and `header("Set-Cookie", ...)` appends),
    `Response#headerMap()`, `Response#headers(name)`, `Response#withHeader`,
    and `Response#withAddedHeader`. Header names/values reject CRLF, control
    characters, and non-Latin-1 code points.
- `Router` matches HTTP methods **case-sensitively**, percent-decodes and
  normalizes request paths before running middleware (rejecting malformed paths
  with `400`), rejects duplicate canonical routes at compile time and startup,
  defers request body reading until after middleware proceeds, and runs
  middleware around unmatched `404` responses (`Request#matchedRoute()` is empty
  on `404`).
- **Critical threading pitfall:** Handlers without a request body execute
  **inline on the Undertow IO thread** (body-reading handlers offload to virtual
  threads). Mark blocking bodyless handlers (or their controller class) with
  `@Blocking`, or set `iridium.server.offload-all=true`.

### Middleware
- Implement `io.iridium4j.web.middleware.MiddlewareHandler` and annotate with
  `@Middleware(priority = ...)` (`io.iridium4j.core.component.Middleware`,
  default priority `0`).
- Discovered as single shared `BeanPool` instances; runs in ascending priority
  order on every valid HTTP request (including `404` unmatched requests) with
  the decoded normalized path, before request bodies are read. Short-circuit by
  not calling `next.proceed()`.

### Configuration
- Lookup order: CLI args > env vars > system properties > classpath
  (`application.yml` / `application.yaml` / `application.properties`, base then
  profile). See [application.yml](../../../src/main/resources/application.yml).
- Bind via `@ConfigurationProperties("prefix")` records/classes (with `@Default`,
  `@Nullable`, `@Inject` when multiple constructors exist, and constructor
  invariants) — see
  [AppConfig.java](../../../src/main/java/com/example/iridium/config/AppConfig.java)
  — or `@Value` constructor DI. Avoid manual `Config.*` or `ConfigLookup`
  calls. Missing required keys fail startup.
- **Strict booleans & atomic list overrides:** Boolean config values strictly
  accept `true`/`yes`/`on`/`1` and `false`/`no`/`off`/`0` (unrecognized values
  fail instead of defaulting to `false`). Configuration lists resolve atomically
  from the highest-precedence source (an empty YAML `[]` or shorter list
  completely replaces lower-precedence lists rather than merging by index).
- Built-in server keys (`iridium.server.*`): `host` (`0.0.0.0`), `port` (`8080`),
  `offload-all` (`false`), `max-header-size` (`16384`), `max-headers` (`100`),
  `max-body-size` (`1048576`), `max-buffered-body-bytes` (`33554432`),
  `request-parse-timeout-ms` (`10000`), `read-timeout-ms` (`30000`),
  `write-timeout-ms` (`30000`), `idle-timeout-ms` (`60000`),
  `max-connections` (`1024`), `shutdown-timeout-ms` (`30000`),
  `exit-on-fatal-error` (`true`).
- Built-in WebSocket keys (when `iridium-ws` is enabled): `iridium.ws.host`
  (`0.0.0.0`), `iridium.ws.port` (`8081`), `iridium.ws.max-frame-size`
  (`65536`, clamped `>= 1024`), `iridium.ws.client.url` (optional default
  outbound target URL), `iridium.ws.allowed-origins` (optional list of permitted
  HTTP `Origin` values; empty or `"*"` permits all origins). Inspect upgrade
  metadata via `WebSocketHandshake` and intercept/reject upgrades pre-handshake
  with `@Component` `WebSocketHandshakeInterceptor` beans.
- Built-in Event keys: `iridium.event.queue-slots` (`4096`),
  `iridium.event.workers` (`0` -> CPU count),
  `iridium.event.shutdown-timeout-ms` (`5000`).

### Serialization
- Annotate DTOs/records with `@Serializable`
  ([GreetingResponse.java](../../../src/main/java/com/example/iridium/model/GreetingResponse.java)).
- JSON (Avaje) and XML (Jackson) mappers are wired by default and support
  generic `java.lang.reflect.Type` deserialization.

### Validation & HTML Escaping
- Annotate fields/record components with constraints (`@NotNull`, `@NotBlank`,
  `@NotEmpty`, `@Email`, `@Size`, `@Min`, `@Max`, `@Pattern`, `@Positive`, etc.
  — all composable via meta-annotations + `@AliasFor`), custom
  `@Constraint(validatedBy = ...)` implementing `ConstraintValidator<A, T>`,
  `@Sensitive`, and `@EscapeHtml`.
- **`@Sensitive`:** Marks fields, parameters, or record components so rejected
  values are redacted (`null`) in `ConstraintViolation` reports (sensitive field
  names are also redacted automatically, and JSON/XML violation serializers omit
  `invalidValue`).
- **`@Valid`:** Supported on controller parameters, fields, record components,
  and container type uses (`T[]`, `Iterable`, `Map`, `Optional`) for cascaded
  nested and container validation/escaping. Or call `Validation.validate(obj)`
  (returns `Result`) and `Validation.escape(obj)`.
- **`@EscapeHtml` (record-only):** Only valid on `String` components of Java
  `record` types — placing `@EscapeHtml` on a non-record class or non-`String`
  component fails compilation. Controller parameters referencing `@EscapeHtml`
  types must also be annotated `@Valid` for escaping to run.

### Events & Application Lifecycle
- Annotate event records/classes with `@Event` and handler methods with
  `@Subscribe(priority = ...)`.
- Publish via `EventBus.publish(...)` (shared bounded MPMC queue; returns
  `Result<Unit, ...>` — a full queue is an error value, not a thrown exception).
  Bounded shutdown waits up to `iridium.event.shutdown-timeout-ms` (`5000` ms).
- Hook startup/shutdown by subscribing to `StartupEvent` and `ShutdownEvent`
  (`io.iridium4j.event.*`, published synchronously by
  `EventBusLifecycle`), or implement
  `io.iridium4j.core.lifecycle.ApplicationLifecycle` (prefer `@Component`
  with constructor DI; `BeanPool` takes precedence over `@ServiceProvider`) to
  participate in startup, reload, keep-alive, and reverse-priority shutdown
  orchestrated by `io.iridium4j.Iridium`.

### OpenAPI
- **Annotation-first:** Annotate controllers with `@OpenApiTag`, `@OpenApi`,
  `@OpenApiOperation`, `@OpenApiParameter`, `@OpenApiResponse`,
  `@OpenApiRequestBody`.
- **Contract-first:** Configure `iridium { openApi { inputSpec.set(...); basePackage.set(...); openApiAnnotations.set(true) } }`
  and implement the generated `*Api` interfaces (auto-registered via
  `@Register(inherited = true)`). External `$ref` URLs are blocked by default —
  allow-list hosts via `allowedRemoteHosts.add(...)` and tune downloads with
  `downloadTimeoutSeconds.set(...)` (default `15`).
- Configure runtime docs via `iridium.openapi.enabled` (`true`) and
  `iridium.openapi.path` (`/api-docs`).

### Actuator
- Annotate a `HealthIndicatorHandler` implementation with `@HealthIndicator` to contribute custom health
  checks — see [AppHealthIndicator.java](../../../src/main/java/com/example/iridium/health/AppHealthIndicator.java).
- `/actuator/health` is enabled by default (executed on blocking worker threads);
  `/actuator/info` and `/actuator/metrics` are disabled (`404`) by default and
  require `iridium.actuator.info-enabled=true` / `iridium.actuator.metrics-enabled=true`.

### Error Handling (`Result<T, E>`)
- `Result<T, E>` (`Ok`, `Err`, `Unit`) is used across expected failures
  (`Config`, `EventBus`, `Validation`, `ObjectMapper`). Startup and
  programming errors throw.

## Testing & Conventions

- **Isolated application tests (`iridium-test`):** Mirror
  [GreetingTest.java](../../../src/test/java/com/example/iridium/GreetingTest.java):
  annotate test classes with `@ApplicationTest` and
  `@WebTest(WebEnvironment.RANDOM_PORT)`, inject `HttpTestClient` and beans via
  `@InjectBean`, and override config per class or method with
  `@TestProperty(key = "...", value = "...")`.
- **Fast in-process dispatch:** For unit tests without a socket, use
  `BeanPool.initialize()`, `Router.load()`, and
  `router.dispatch(new Request(method, path, headers, queryParams, cookies, body))`.
- **Avoid `@Internal` types:** Application packages outside `io.iridium4j.*`
  must not reference `@Internal` framework types (`InternalUsageProcessor` emits
  compiler warnings).
- **Code style (`.editorconfig`):** UTF-8, LF, 2-space indent for Java, max
  line length 160.

## Verification

1. `./gradlew test` — run unit and integration tests.
2. `./gradlew iridiumValidate` — check configuration, component slots, and bean graph.
3. `./gradlew iridiumInfo` — confirm resolved components, extensions, and processors.
4. `./gradlew shadowJar` — verify fat JAR builds with merged service files and no registrar collisions.
5. `./gradlew iridiumBeanGraph` — inspect `build/bean-graph.json` for unresolved
   dependencies after wiring changes.
