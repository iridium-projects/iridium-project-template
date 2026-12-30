# Iridium Annotations, APIs & Gradle DSL Reference

Quick lookup for building Iridium applications (framework version `27.0.0`).

## Annotations & Core APIs

| Area | Type / Annotation | Package |
| --- | --- | --- |
| Bootstrap | `Iridium`, `Main` | `io.iridium4j` |
| Lifecycle | `ApplicationLifecycle` | `io.iridium4j.core.lifecycle` |
| DI | `@Component`, `@Service`, `@Middleware`, `@Inject`, `@DefaultBean` | `io.iridium4j.core.component` |
| DI | `@Bean`, `BeanPool` | `io.iridium4j.core.bean` |
| Conditions | `@RequiresProperty`, `@RequiresProperties`, `@RequiresBean`, `@RequiresMissingBean`, `BeanConditions` | `io.iridium4j.core.condition` |
| AOP | `@InterceptorBinding`, `@Interceptor`, `MethodInterceptor`, `InvocationContext`, `InterceptedMethod` | `io.iridium4j.core.aop` |
| Cache | `@Cacheable`, `@CacheEvict`, `CacheBackend`, `InMemoryCacheBackend`, `CacheEntry` | `io.iridium4j.cache` |
| Meta-annotations | `@AliasFor`, `@Register` | `io.iridium4j.codegen` |
| Visibility | `@Spi`, `@Internal` | `io.iridium4j.core.annotation` |
| Results | `Result`, `Ok`, `Err`, `Unit` | `io.iridium4j.core.result` |
| Controllers | `@RestController`, `@Blocking` | `io.iridium4j.web.controller` |
| HTTP methods | `@GET`, `@POST`, `@PUT`, `@PATCH`, `@DELETE`, `@HEAD`, `@OPTIONS`, `@PUSH` | `io.iridium4j.web.controller.mapping` |
| Parameters | `@PathVariable`, `@RequestParam`, `@RequestHeader`, `@CookieValue`, `@RequestBody` | `io.iridium4j.web.controller.parameter` |
| Responses | `Response` | `io.iridium4j.web.response` |
| Middleware | `MiddlewareHandler`, `MiddlewareChain` | `io.iridium4j.web.middleware` |
| Router (tests) | `Router`, `Request` | `io.iridium4j.web.router` |
| HTTP client | `@HttpClient` | `io.iridium4j.web.http` |
| Config | `@ConfigurationProperties`, `@Default`, `@Value`, `Config` | `io.iridium4j.config` |
| Web server | `WebServerConfig` | `io.iridium4j.web.config` |
| Web server | `WebServer`, `WebServerLifecycle` | `io.iridium4j.web.webserver` |
| Serialization | `@Serializable`, `Serializers`, `ObjectMapper` | `io.iridium4j.serialization` |
| Validation | `@Valid`, `Validation`, `ConstraintViolation`, `ConstraintValidator` | `io.iridium4j.validation` |
| Constraints | `@NotNull`, `@Nullable`, `@NotBlank`, `@NotEmpty`, `@Email`, `@Size`, `@Min`, `@Max`, `@Digits`, `@Positive`, `@PositiveOrZero`, `@Negative`, `@NegativeOrZero`, `@Pattern`, `@Past`, `@Future`, `@AssertTrue`, `@AssertFalse`, `@EscapeHtml`, `@Sensitive`, `@Constraint` | `io.iridium4j.validation.annotation` |
| Events | `@Event`, `@Subscribe`, `EventBus`, `StartupEvent`, `ShutdownEvent` | `io.iridium4j.event` |
| WebSockets | `@WSController`, `WebSocket` | `io.iridium4j` |
| WebSockets | `WebSocketServer`, `WebSocketServerLifecycle` | `io.iridium4j.ws.server` |
| WebSockets | `WebSocketHandshake`, `WebSocketSession`, `WebSocketConnection` | `io.iridium4j.session` |
| WebSockets | `WebSocketHandshakeInterceptor`, `WebSocketHandshakeDecision`, `WebSocketHandler` | `io.iridium4j.ws.handler` |
| WebSockets | `WebSocketConfig` | `io.iridium4j.config` |
| WebSockets | `WebSocketTargetEndpoint`, `WebSocketEndpointResolver` | `io.iridium4j.ws.client` |
| OpenAPI | `@OpenApi`, `@OpenApiOperation`, `@OpenApiParameter`, `@OpenApiRequestBody`, `@OpenApiResponse`, `@OpenApiTag`, `@OpenApiTags` | `io.iridium4j.web.openapi.annotation` |
| Actuator | `@HealthIndicator`, `HealthIndicatorHandler`, `Health`, `HealthStatus` | `io.iridium4j.actuator.health` |
| Testing | `@ApplicationTest`, `@InjectBean`, `@MockBean`, `@SpyBean`, `@TestBean`, `TestLifecycle` | `io.iridium4j.test` |
| Testing | `@WebTest`, `WebEnvironment`, `HttpTestClient`, `HttpTestResponse` | `io.iridium4j.web.test` |
| Testing | `@TestProperty`, `@TestProperties` | `io.iridium4j.config.test` |

## `iridium { ... }` Gradle DSL

> Standalone applications **without** `iridium.settings` must declare
> `repositories { mavenCentral() }` (or `dependencyResolutionManagement.repositories`),
> because `io.iridium4j` does not mutate `project.repositories`.

| Block | Properties & Helpers | Defaults |
| --- | --- | --- |
| *(root)* | `version`, `platformVersion`, `mainClass` | `27.0.0`, platform version, `"io.iridium4j.Main"` |
| `components { }` | `useDefaults`, `disable(slots...)`, `use("group:artifact[:version]")` | `useDefaults = true` (dynamically wires required slots: Undertow, Avaje JSON, Jackson XML; WebSockets when `iridium-ws` is declared) |
| `extensions { }` | `useDefaults`, `defaults`, `disable(modules...)`, `enable("group:artifact[:version]")` | `useDefaults = true` |
| `dev { }` | `hotReload`, `restartOnSchemaChange`, `watchDirs`, `host`, `port`, `debug`, `debugHost`, `debugPort`, `jvmArgs`, `args` | `hotReload = true`, `restartOnSchemaChange = true`, `debug = false`, `debugHost = "127.0.0.1"`, `debugPort = 5005` |
| `packaging { }` | `fatJar` | `true` (disables `jar`, configures `shadowJar` with `DuplicatesStrategy.EXCLUDE`, `DuplicatesStrategy.INCLUDE` + `mergeServiceFiles()` on `META-INF/services/**`, excludes `META-INF/iridium/**`, and fails on duplicate registrars / `io.iridium4j.*` service providers) |
| `openApi { }` | `inputSpec`, `outputDir`, `basePackage`, `apiPackage`, `modelPackage`, `mode`, `grouping`, `interfaceSuffix`, `generateModels`, `validation`, `openApiAnnotations`, `blocking`, `allowedRemoteHosts`, `downloadTimeoutSeconds` | `outputDir = build/generated/sources/openapi/java/main`, `mode = "server"`, `grouping = "tag"`, `interfaceSuffix = "Api"`, `generateModels = true`, `validation = true`, `openApiAnnotations = false`, `blocking = false`, `allowedRemoteHosts = []`, `downloadTimeoutSeconds = 15` |
| `validation { }` | `enabled`, `failOnError`, `failOnWarning`, `checkConfig`, `checkComponents`, `checkBeans`, `includeEnvironment`, `profiles`, `ignoredConfigKeys`, `properties`, `reportFile` | `enabled = true`, `failOnError = true`, `failOnWarning = false`, `checkConfig = true`, `checkComponents = true`, `checkBeans = true`, `includeEnvironment = true` |
| `test { }` | `enabled`, `useJUnitPlatform`, `mirrorProcessors` | `enabled = true`, `useJUnitPlatform = true`, `mirrorProcessors = false` |

## Common Config Keys (`application.yml`)

| Key | Default | Purpose |
| --- | --- | --- |
| `iridium.server.host` | `0.0.0.0` | HTTP bind host |
| `iridium.server.port` | `8080` | HTTP bind port (`0` selects an ephemeral port) |
| `iridium.server.offload-all` | `false` | Offload all routes (including bodyless ones) off the IO thread |
| `iridium.server.max-header-size` | `16384` | Maximum total HTTP request header block size in bytes |
| `iridium.server.max-headers` | `100` | Maximum number of HTTP headers per request |
| `iridium.server.max-body-size` | `1048576` | Maximum allowed HTTP request body size in bytes |
| `iridium.server.max-buffered-body-bytes` | `33554432` | Maximum concurrent buffered request body bytes across in-flight requests |
| `iridium.server.request-parse-timeout-ms` | `10000` | Timeout in milliseconds for receiving HTTP request headers |
| `iridium.server.read-timeout-ms` | `30000` | Socket read timeout in milliseconds |
| `iridium.server.write-timeout-ms` | `30000` | Socket write timeout in milliseconds |
| `iridium.server.idle-timeout-ms` | `60000` | Keep-alive idle connection timeout in milliseconds |
| `iridium.server.max-connections` | `1024` | Maximum concurrent open HTTP connections |
| `iridium.server.shutdown-timeout-ms` | `30000` | Graceful HTTP server shutdown drain timeout in milliseconds |
| `iridium.server.exit-on-fatal-error` | `true` | Exit JVM on unrecoverable `Error`s thrown on server threads |
| `iridium.ws.host` | `0.0.0.0` | WebSocket bind host (and fallback client host) |
| `iridium.ws.port` | `8081` | WebSocket bind port (and fallback client port) |
| `iridium.ws.max-frame-size` | `65536` | Maximum aggregated WebSocket frame payload length (clamped `>= 1024`) |
| `iridium.ws.client.url` | *(unset)* | Optional default outbound WebSocket client target URL |
| `iridium.ws.allowed-origins` | *(empty — all)* | Optional list of permitted HTTP `Origin` values for WebSocket upgrades |
| `iridium.event.queue-slots` | `4096` | Shared MPMC event queue capacity (power of two, `>= 2`) |
| `iridium.event.workers` | `0` | Async event worker threads (`< 1` uses available CPU count) |
| `iridium.event.shutdown-timeout-ms` | `5000` | Maximum milliseconds `EventBus.stop()` waits for workers before interrupting |
| `iridium.openapi.enabled` | `true` | Toggle OpenAPI Swagger UI and JSON spec endpoint registration |
| `iridium.openapi.path` | `/api-docs` | Swagger UI / spec base path |
| `iridium.openapi.title` | *(app title)* | OpenAPI document title |
| `iridium.openapi.version` | *(app version)* | OpenAPI document version |
| `iridium.actuator.enabled` | `true` | Master switch for Actuator endpoint registration |
| `iridium.actuator.health-enabled` | `true` | Enable `/actuator/health` |
| `iridium.actuator.health-details` | `false` (`true` in template) | Include indicator details in `/actuator/health` |
| `iridium.actuator.info-enabled` | `false` | Enable `/actuator/info` (disabled by default) |
| `iridium.actuator.metrics-enabled` | `false` | Enable `/actuator/metrics` (disabled by default) |
