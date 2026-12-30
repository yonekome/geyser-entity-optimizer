# Changelog

## [0.9.1-alpha] - 2026-12-30

### Compatibility and improvements

- Shared JAR for Minecraft 26.4 and 26.4.1.
- Updated command arguments and permission APIs.
- Preserved existing tracking logic and player settings.

### Validated

- Startup and tracking control on both Minecraft versions.
- Settings persistence, hysteresis and tracking expansion limits.
- Geyser and Floodgate integration on Minecraft 26.4.1.
- Benchmarks with 500, 1,000 and 2,000 zombies.
- Up to 12x higher FPS.

## [0.9.0-alpha] - 2026-12-05

### Added
- Automatic generation of default configuration files.
- Auto-detection status and visibility limits in admin status.
- Gradle build system with Gradle Wrapper.
- Dependency locking and SHA-256 verification.
- English and Japanese documentation.
- Project icon and MIT license.

### Improved
- Skip manual region scans when no regions or pending
  region exits exist.
- Skip unnecessary region cache lookups.
- Reproducible JAR packaging.
- Preserve existing configuration files on startup.

### Validated
- Automatic and manual entity tracking limits.
- Runtime visibility limit changes.
- Region entry and exit behavior.
- Bedrock player detection through Floodgate.
- Tracking expansion rate limits.
- Performance with 2,756 zombies.

### Known limitations
- Offline builds are not currently supported reliably.
- Cross-environment build reproducibility is unverified.
- Compatibility with all entity tracking mods is not guaranteed.
- Hidden mobs continue to be simulated by the server.
