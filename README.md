<div align="center">
  <img src="src/main/resources/assets/geyser_entity_optimizer/icon.png" alt="Geyser Entity Optimizer icon" width="112" height="112">
  <h1>Geyser Entity Optimizer</h1>
  <p>Keep the mobs. Reduce the tracking load.</p>
  <p>
    <img src="https://img.shields.io/badge/Loader-Fabric-A9D9EE" alt="Fabric">
    <img src="https://img.shields.io/badge/Minecraft-26.3-B6DCC9" alt="Minecraft 26.3">
    <img src="https://img.shields.io/badge/Version-0.9.0--alpha-D1C4EF" alt="0.9.0-alpha">
    <img src="https://img.shields.io/badge/License-MIT-F4D9AE" alt="MIT">
  </p>
  <p>English · <a href="README.ja.md">日本語</a></p>
</div>

## Overview

Geyser Entity Optimizer (GEO) is a lightweight, server-side Fabric mod designed to reduce unnecessary entity tracking for Bedrock players connecting through Geyser. It also supports Java players through configurable target modes.

Dense mob farms can cause severe client-side rendering load. Instead of deleting or merging mobs, GEO limits how many eligible mobs in a dense group are tracked by each targeted player. The remaining mobs still exist on the server. The mod does not intentionally change mob AI, spawning, or farm mechanics.

**GEO primarily targets client-side performance, not server-side mob simulation or TPS.**

## Features

- Automatic detection of dense groups of supported mob types, with separate activation and release thresholds.
- Per-player tracking limits, configurable presets, and persistent player preferences.
- Gradual increases in tracking during active auto-detection expansions (up to 16 new pairings per 10 server ticks per player in the controlled path).
- Optional manually defined regions, which take priority over automatic detection.
- Bedrock-only, named-player, combined, and all-player target modes.
- Server-side installation only; no client-side mod is required.
- Default configuration files generated when missing; existing files are not overwritten during default creation.

## Performance

Example measurement using v0.9.0-alpha on a Fabric server with Geyser and Floodgate. The server contained 2,756 zombies, with automatic detection enabled and no manual regions. Measurements were taken while a Bedrock player was connected near the farm.

| Metric | Observed result |
| --- | ---: |
| Total zombies | 2,756 |
| Eligible zombies in the detected group | 2,747 |
| Zombies tracked by the tested player in that group | 16 |
| Reduction in tracked count relative to eligible group size | 99.4% |
| Observed Bedrock client frame rate | 100 FPS |
| Mean MSPT (six `tick query` readings) | 79.33 ms |
| GEO-related server-thread JFR execution samples (60 s) | 26 / 5,640 (0.461%) |
| GEO-related sampled allocation weight (60 s) | 3 MiB |

The FPS value is an observation, not a guaranteed result or a controlled comparison with an unmodified server. The JFR sample share is not a direct CPU utilization measurement, and sampled allocation weight is not total memory usage. Server-side simulation remained expensive in this deliberately dense test; GEO does not promise higher TPS.

## Installation

### Requirements

| Component | Requirement |
| --- | --- |
| Minecraft Java server | 26.3 |
| Fabric Loader | 0.20.1 or later |
| Java | 25 or later (tested with Java 25) |
| Fabric API | Required command API v2; installing the matching Fabric API is recommended (tested with 0.166.2+26.3) |
| Geyser and Floodgate | For the default Bedrock-targeting setup; not required for Java-only modes |

1. Stop the Fabric server.
2. Obtain the compiled `geyser-entity-optimizer-0.9.0-alpha.jar` from a project release when available, or build it from source below. Do not install the `-sources.jar`.
3. Place the compiled JAR in the server's `mods/` directory. Remove older GEO JARs from that directory to avoid duplicate mod IDs.
4. Start the server and run `entityoptimizer status` in the server console. Check that the mod is enabled and, for Bedrock use, that Floodgate is detected.
5. Connect a player and check `entityoptimizer status` and `entityoptimizer stats` after a periodic update.

The default mode is `BEDROCK`. If Floodgate is absent, Bedrock identification returns false; use `MANUAL` or `ALL` for Java-only use as appropriate.

## Commands

### Player commands

Use `/eo` (short alias when available) or `/entityoptimizerself` (full command). These commands are available to targeted players when automatic detection is enabled.

| Command | Description |
| --- | --- |
| `/eo` | Show personal settings/status. |
| `/eo limit <count>` | Set your automatic tracking limit (1–128 by default, subject to the server cap). |
| `/eo preset <name>` | Apply a preset from the table below. |
| `/eo reset` | Remove your saved override and return to the server default. |

| Preset | Limit |
| --- | ---: |
| `ultra` | 4 |
| `light` | 8 |
| `standard` | 16 |
| `balanced` | 32 |
| `visible` | 64 |
| `high` | 128 |

Presets cannot exceed the configured player cap. Setting changes are saved by UUID and rate-limited (one second between changed settings per connection). Personal limits apply to automatic detection, not manually configured regions.

### Administrator commands

These commands require administrator command permission. Omit the leading slash in the server console.

| Command | Description |
| --- | --- |
| `/entityoptimizer status` | Show configuration, Floodgate detection, target players and expansion status. |
| `/entityoptimizer stats` | Show the latest periodic tracking statistics. |
| `/entityoptimizer reload` | Reload the main configuration; invalid or unsafe changes are rejected. |
| `/entityoptimizer enable` | Enable optimization for the current server session. |
| `/entityoptimizer disable` | Disable optimization for the current server session. |
| `/entityoptimizer limit <region> <count>` | Change a manual region's limit for the current session (1–4096, with stricter online increase restrictions). |

Enable/disable requires all players to disconnect. Changing target modes, target names, or region structure also requires an empty server. Online manual-region increases are restricted to avoid sudden tracking bursts. The enable/disable and region-limit commands do not write the main configuration file.

## Configuration

GEO uses two JSON files in the server's `config/` directory. Default files are generated when the configuration is first accessed if they are missing. Run the status command if needed to initialize and inspect them. Back up configurations before editing.

### Main configuration — `entityoptimizer.json`

```json
{
  "enabled": true,
  "targetMode": "BEDROCK",
  "players": [],
  "refreshIntervalTicks": 10,
  "regions": []
}
```

| Field | Description |
| --- | --- |
| `enabled` | Master optimization switch. |
| `targetMode` | Target selection mode (see below). |
| `players` | Exact scoreboard names for named-player targeting. |
| `refreshIntervalTicks` | Manual-region refresh interval in server ticks (1–200). |
| `regions` | Optional manual tracking regions. Leave empty to use automatic detection only. |

| Mode | Target players |
| --- | --- |
| `BEDROCK` | Players identified by Floodgate. |
| `MANUAL` | Players named in `players`. |
| `BOTH` | Floodgate players and players named in `players`. |
| `ALL` | All connected players. |

Use `/entityoptimizer reload` to apply changes to this file. Unsafe changes while players are connected are rejected. Startup with invalid configuration falls back to disabled optimization rather than silently replacing the file.

### Automatic detection — `entityoptimizer-auto.json`

```json
{
  "enabled": true,
  "activationThreshold": 64,
  "releaseThreshold": 32,
  "maxVisible": 16,
  "entityTypes": [
    "minecraft:zombie",
    "minecraft:skeleton"
  ],
  "joinDiagnostics": false,
  "maxPlayerVisible": 128,
  "playerLimits": {}
}
```

| Field | Description |
| --- | --- |
| `enabled` | Enable automatic detection. The master switch must also be enabled. |
| `activationThreshold` | Group population needed to activate optimization. |
| `releaseThreshold` | Population below which an active group is released. |
| `maxVisible` | Default tracking limit per dense group per targeted player. |
| `entityTypes` | Mob IDs eligible for automatic detection. |
| `joinDiagnostics` | Enable optional join-time tracking diagnostics. |
| `maxPlayerVisible` | Maximum personal tracking limit (up to 128). |
| `playerLimits` | Saved UUID-to-limit overrides, normally managed through player commands. |

Keep the default limit below the release threshold and the release threshold below the activation threshold. The player cap must be at least the default limit. Automatic detection refreshes every 10 server ticks independently of the manual-region interval.

**Restart the server after manually editing the automatic configuration.** `/entityoptimizer reload` reloads only the main configuration. Player commands are the supported way to change personal limits during play.

Supported automatic-detection mob IDs:

- `minecraft:zombie`, `minecraft:skeleton` (enabled by default)
- `minecraft:spider`, `minecraft:cave_spider`, `minecraft:husk`, `minecraft:stray`, `minecraft:drowned`

### Optional manual regions

Add a region object to the `regions` array in the main configuration. For example:

```json
{
  "name": "ExampleFarm",
  "enabled": true,
  "dimension": "minecraft:overworld",
  "entityTypes": ["minecraft:zombie"],
  "maxVisible": 8,
  "minX": 8,
  "maxX": 12,
  "minY": 100,
  "maxY": 105,
  "minZ": 7,
  "maxZ": 11
}
```

Coordinates are illustrative; replace them with your farm's bounds. Minimum bounds are inclusive and maximum bounds are exclusive. A matching manual region takes precedence over automatic detection. Configure non-overlapping active regions and disconnect all players before changing region structure.

## Compatibility and limitations

- Alpha software: back up your world and configurations before installing or upgrading. Test with your modpack first.
- Tested on Minecraft 26.3 with Fabric, Geyser/Floodgate, Lithium and PandaOcclusion in the development environment. Compatibility with every version or combination of tracking-related mods is not guaranteed.
- GEO limits entity tracking, not server-side mob counts. Hidden mobs may still interact with the player and world, and client-side interactions with untracked mobs can be affected. Use appropriate limits in gameplay areas.
- Automatic detection is limited to the supported mob types. Riding mobs and mobs carrying passengers are excluded from the tracking optimization.
- Tracking changes are periodically reconciled; temporary overshoot or delayed restoration can occur. The expansion budget is not a universal packet or entity-spawn rate limit.
- Statistics are periodic, not instantaneous. `Visible` represents server-side tracking, not necessarily entities rendered on the client screen.
- This is an independent project and is not an official GeyserMC or Minecraft product.

## Building from source

Use JDK 25 and the included Gradle Wrapper. From the repository root:

```bash
./gradlew clean build --dependency-verification strict
```

On Windows, use `gradlew.bat` in place of `./gradlew`. Build outputs are written to `build/libs/`; install the main JAR, not the sources JAR.

The build uses dependency locking and verification for external dependencies, with a limited exception for a locally generated Loom Minecraft JAR. A pinned Floodgate API snapshot is used at compile time. Internet access may be required; offline builds and reproducibility across different machines are not guaranteed. Same-environment JAR reproducibility was confirmed during development before the final metadata/icon changes.

## Feedback and contributions

Bug reports, compatibility reports, and contributions are welcome. When reporting a problem, include Minecraft, Fabric, GEO and relevant mod versions, your configuration (remove any private information), reproduction steps, and relevant logs.

## License

Released under the [MIT License](LICENSE). Copyright (c) 2026 yonekome.
