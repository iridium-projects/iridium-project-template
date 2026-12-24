# Iridium Annotations, APIs & Gradle DSL Reference

Quick lookup for building Iridium applications (framework version `27.0.0`).

## Annotations & Core APIs

| Area | Type / Annotation | Package |
| --- | --- | --- |
| Bootstrap | `Iridium`, `Main` | `cc.asylum.iridium` |
| Lifecycle | `ApplicationLifecycle` | `cc.asylum.iridium.core.lifecycle` |
| DI | `@Component` | `cc.asylum.iridium.core.component` |
| DI | `@Bean`, `BeanPool` | `cc.asylum.iridium.core.bean` |
| Results | `Result`, `Ok`, `Err`, `Unit` | `cc.asylum.iridium.core.result` |
| Controllers | `@RestController`, `@Blocking` | `cc.asylum.iridium.web.controller` |
| HTTP methods | `@GET`, `@POST`, `@PUT`, `@PATCH`, `@DELETE`, `@HEAD`, `@OPTIONS`, `@PUSH` | `cc.asylum.iridium.web.controller.mapping` |
| Parameters | `@PathVariable`, `@RequestParam`, `@RequestHeader`, `@CookieValue`, `@RequestBody` | `cc.asylum.iridium.web.controller.parameter` |
| Responses | `Response` | `cc.asylum.iridium.web.response` |
| Middleware | `Middleware`, `MiddlewareChain` | `cc.asylum.iridium.web.middleware` |
| Router (tests) | `Router`, `Request` | `cc.asylum.iridium.web.router` |
| HTTP client | `@HttpClient` | `cc.asylum.iridium.web.http` |
| Config | `@ConfigurationProperties`, `@Default`, `@Value`, `Config` | `cc.asylum.iridium.config` |
| Web server | `WebServerConfig` | `cc.asylum.iridium.web.config` |
| Web server | `WebServer`, `WebServerLifecycle` | `cc.asylum.iridium.web.webserver` |
| Serialization | `@Serializable`, `Serializers`, `ObjectMapper` | `cc.asylum.iridium.serialization` |
| Validation | `@Valid`, `Validation`, `ConstraintViolation` | `cc.asylum.iridium.validation` |
| Constraints | `@NotNull`, `@Nullable`, `@NotBlank`, `@NotEmpty`, `@Email`, `@Size`, `@Min`, `@Max`, `@Digits`, `@Positive`, `@PositiveOrZero`, `@Negative`, `@NegativeOrZero`, `@Pattern`, `@Past`, `@Future`, `@AssertTrue`, `@AssertFalse`, `@EscapeHtml`, `@Constraint` | `cc.asylum.iridium.validation.annotation` |
| Events | `@Event`, `@Subscribe`, `EventBus`, `StartupEvent`, `ShutdownEvent` | `cc.asylum.iridium.event` |
| WebSockets | `@WSController`, `WebSocket` | `cc.asylum.iridium` |
| WebSockets | `WebSocketServer`, `WebSocketServerLifecycle` | `cc.asylum.iridium.ws.server` |
| WebSockets | `WebSocketConfig` | `cc.asylum.iridium.config` |
| WebSockets | `WebSocketTargetEndpoint`, `WebSocketEndpointResolver` | `cc.asylum.iridium.ws.client` |
| OpenAPI | `@OpenApi`, `@OpenApiOperation`, `@OpenApiParameter`, `@OpenApiRequestBody`, `@OpenApiResponse`, `@OpenApiTag`, `@OpenApiTags` | `cc.asylum.iridium.web.openapi.annotation` |
| Actuator | `HealthIndicator`, `Health`, `HealthStatus` | `cc.asylum.iridium.actuator.health` |

## `iridium { ... }` Gradle DSL

| Block | Properties & Helpers | Defaults |
| --- | --- | --- |
| *(root)* | `version`, `platformVersion`, `mainClass` | `27.0.0`, platform version, `"cc.asylum.iridium.Main"` |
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
