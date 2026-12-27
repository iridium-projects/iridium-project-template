# Iridium Annotations, APIs & Gradle DSL Reference

Quick lookup for building Iridium applications (framework version `27.0.0`).

## Annotations & Core APIs

| Area | Type / Annotation | Package |
| --- | --- | --- |
| Bootstrap | `Iridium`, `Main` | `io.iridium4j` |
| Lifecycle | `ApplicationLifecycle` | `io.iridium4j.core.lifecycle` |
| DI | `@Component`, `@Service`, `@Middleware`, `@Inject` | `io.iridium4j.core.component` |
| DI | `@Bean`, `BeanPool` | `io.iridium4j.core.bean` |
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
| Validation | `@Valid`, `Validation`, `ConstraintViolation` | `io.iridium4j.validation` |
| Constraints | `@NotNull`, `@Nullable`, `@NotBlank`, `@NotEmpty`, `@Email`, `@Size`, `@Min`, `@Max`, `@Digits`, `@Positive`, `@PositiveOrZero`, `@Negative`, `@NegativeOrZero`, `@Pattern`, `@Past`, `@Future`, `@AssertTrue`, `@AssertFalse`, `@EscapeHtml`, `@Constraint` | `io.iridium4j.validation.annotation` |
| Events | `@Event`, `@Subscribe`, `EventBus`, `StartupEvent`, `ShutdownEvent` | `io.iridium4j.event` |
| WebSockets | `@WSController`, `WebSocket` | `io.iridium4j` |
| WebSockets | `WebSocketServer`, `WebSocketServerLifecycle` | `io.iridium4j.ws.server` |
| WebSockets | `WebSocketConfig` | `io.iridium4j.config` |
| WebSockets | `WebSocketTargetEndpoint`, `WebSocketEndpointResolver` | `io.iridium4j.ws.client` |
| OpenAPI | `@OpenApi`, `@OpenApiOperation`, `@OpenApiParameter`, `@OpenApiRequestBody`, `@OpenApiResponse`, `@OpenApiTag`, `@OpenApiTags` | `io.iridium4j.web.openapi.annotation` |
| Actuator | `@HealthIndicator`, `HealthIndicatorHandler`, `Health`, `HealthStatus` | `io.iridium4j.actuator.health` |

## `iridium { ... }` Gradle DSL

| Block | Properties & Helpers | Defaults |
| --- | --- | --- |
| *(root)* | `version`, `platformVersion`, `mainClass` | `27.0.0`, platform version, `"io.iridium4j.Main"` |
| `components { }` | `useDefaults`, `disable(slots...)`, `use("group:artifact[:version]")` | `useDefaults = true` (dynamically wires required slots: Undertow, Avaje JSON, Jackson XML; WebSockets when `iridium-ws` is declared) |
| `extensions { }` | `useDefaults`, `defaults`, `disable(modules...)`, `enable("group:artifact[:version]")` | `useDefaults = true` |
| `dev { }` | `hotReload`, `restartOnSchemaChange`, `watchDirs`, `host`, `port`, `debug`, `debugPort`, `jvmArgs`, `args` | `hotReload = true`, `restartOnSchemaChange = true`, `debug = false`, `debugPort = 5005` |
| `packaging { }` | `fatJar` | `true` (disables `jar`, configures `shadowJar` with `mergeServiceFiles()`) |
| `openApi { }` | `inputSpec`, `outputDir`, `basePackage`, `apiPackage`, `modelPackage`, `mode`, `grouping`, `interfaceSuffix`, `generateModels`, `validation`, `openApiAnnotations`, `blocking` | `outputDir = build/generated/sources/openapi/java/main`, `mode = "server"`, `grouping = "tag"`, `interfaceSuffix = "Api"`, `generateModels = true`, `validation = true`, `openApiAnnotations = false`, `blocking = false` |

## Common Config Keys (`application.yml`)

| Key | Default | Purpose |
| --- | --- | --- |
| `iridium.server.host` | `0.0.0.0` | HTTP bind host |
| `iridium.server.port` | `8080` | HTTP bind port |
| `iridium.server.offload-all` | `false` | Offload all routes (including bodyless ones) off the IO thread |
| `iridium.ws.host` | `0.0.0.0` | WebSocket bind host (and fallback client host) |
| `iridium.ws.port` | `8081` | WebSocket bind port (and fallback client port) |
| `iridium.ws.max-frame-size` | `65536` | Maximum aggregated WebSocket frame payload length (clamped `>= 1024`) |
| `iridium.ws.client.url` | *(unset)* | Optional default outbound WebSocket client target URL |
| `iridium.openapi.path` | `/api-docs` | Swagger UI / spec base path |
| `iridium.openapi.title` | *(app title)* | OpenAPI document title |
| `iridium.openapi.version` | *(app version)* | OpenAPI document version |
| `iridium.actuator.health-details` | `false` (`true` in template) | Include indicator details in `/actuator/health` |
