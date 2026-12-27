# iridium-project-template

A starter project template for building applications with **Iridium** ("Hardwired Java"). Clone this repository to bootstrap a new service with OpenAPI, Actuator, hot reloading, and a Keep a Changelog file already configured.

## What's Included

- **Iridium Gradle Plugin (`io.iridium4j`)** — compile-time dependency injection, routing, configuration, serialization, and fat-JAR packaging (`shadowJar`)
- **Actuator (`io.iridium4j:iridium-actuator`)** — `/actuator/health` enabled by default (plus opt-in `/actuator/info` and `/actuator/metrics`) and an example custom `HealthIndicatorHandler`
- **OpenAPI & Swagger UI (`io.iridium4j:iridium-openapi`)** — interactive docs at `/api-docs` and spec at `/api-docs/openapi.json`
- **Hot Reloading (`iridiumDev`)** — automatic `iridium-hot-reloading` Java agent wiring with class and resource watching
- **Keep a Changelog** — `CHANGELOG.md` following [Keep a Changelog 1.1.0](https://keepachangelog.com/en/1.1.0/)
- **`.gitignore`**, **`.editorconfig`**, **`.gitattributes`**, and **Gradle 9 Wrapper**
- **JUnit 5** starter test suite

## Requirements

- Java 25
- Gradle 9 (wrapper included)

## Getting Started

1. Clone this template and replace the git history with a fresh repository:

   ```bash
   git clone <template-repo-url> my-service
   cd my-service
   rm -rf .git
   git init
   ```

2. Customize the project identifiers:
   - Update `rootProject.name` in `settings.gradle.kts`
   - Update `group` and `version` in `build.gradle.kts`
   - Rename the `com.example.iridium` package under `src/main/java` and `src/test/java`
   - Update `iridium.openapi.title` and `iridium.openapi.version` in `src/main/resources/application.yml`
   - Update `CHANGELOG.md` and `README.md`

## Running with Hot Reloading

Start the application in development mode with the hot-reloading Java agent attached:

```bash
./gradlew iridiumDev
```

While `iridiumDev` is running, recompile classes in another terminal (or via your IDE's build action) to reload changes without restarting the server:

```bash
./gradlew classes
```

Hot reloading behavior can be customized in the `iridium.dev` block of `build.gradle.kts` (`hotReload`, `restartOnSchemaChange`, `port`, `debug`, etc.).

## Other Common Commands

```bash
# Run without the hot-reloading agent
./gradlew run

# Run tests
./gradlew test

# Build a runnable fat JAR
./gradlew shadowJar
java -jar build/libs/iridium-project-template-0.1.0.jar

# Inspect resolved Iridium components, extensions, and annotation processors
./gradlew iridiumInfo
```

## Endpoints

| Endpoint | Description |
|---|---|
| `GET /api/hello?name=Iridium` | Example JSON greeting endpoint |
| `GET /api-docs` | Interactive Swagger UI |
| `GET /api-docs/openapi.json` | Generated OpenAPI JSON specification |
| `GET /actuator/health` | Aggregate health status and custom indicator details |
| `GET /actuator/info` | Application, runtime, and OS information (disabled by default; enable via `iridium.actuator.info-enabled=true`) |
| `GET /actuator/metrics` | JVM memory, thread, class, and GC metrics snapshot (disabled by default; enable via `iridium.actuator.metrics-enabled=true`) |
