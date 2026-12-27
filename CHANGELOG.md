# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Initial Iridium project template with OpenAPI, Actuator, and hot reloading configured.

### Changed

- **BREAKING:** Moved all packages and the Maven group from `cc.asylum` to `io.iridium4j` (`cc.asylum.iridium.*` → `io.iridium4j.*`, `cc.asylum.forgery.*` → `io.iridium4j.forgery.*`). Migration: replace `cc.asylum.iridium` with `io.iridium4j` and `cc.asylum` with `io.iridium4j` in imports, dependency coordinates and `META-INF/services` file names.

### Deprecated

### Removed

### Fixed

### Security

- Scoped `pluginManagement` `mavenLocal()` resolution in `settings.gradle.kts` to `io.iridium4j` and `iridium` groups (`INFO-02`).
- Updated `GreetingTest` and `README.md` to align with default-disabled `/actuator/info` and `/actuator/metrics` endpoints (`INFO-04`) and added an opt-in `@TestProperty` test verifying explicit enablement.
- Synced the bundled `.agents/skills/iridium-framework/` AI skill with hardened framework defaults, server/WebSocket/event/OpenAPI/Actuator configuration keys, validation/routing/response contracts, and Gradle DSL options.
