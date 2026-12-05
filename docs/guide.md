# GEO configuration and command reference

[Back to README](../README.md) · [日本語](guide.ja.md)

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

The build uses dependency locking and verification for external dependencies, with a limited exception for a locally generated Loom Minecraft JAR. A pinned Floodgate API snapshot is used at compile time. Internet access may be required; offline builds and reproducibility across different machines are not guaranteed. Same-environment JAR reproducibility has been confirmed. The GitHub Actions build and reproducibility check also passed.

## Benchmark details

| Item | Test conditions |
| --- | --- |
| Server | Intel N150 / 12 GB installed RAM / Ubuntu Server 24.04 |
| Java | OpenJDK 25, `-Xms2G -Xmx4G` |
| Client | Xiaomi Pad 5 / Snapdragon 860 / 6 GB RAM / 120 Hz |
| Client OS | Android 17 (custom ROM: Project Infinity X 4.2) |
| Bedrock version | 1.26.66.1 |
| Graphics settings | Simple; 10-chunk render distance |
| FPS measurement | Built-in OS game mode FPS monitor (observed reading, not an average) |
| Mods | Fabric API, Lithium, FerriteCore, Geyser, Floodgate, Carpet, PandaOcclusion, BlueMap, GEO |
| Game | Minecraft Java Edition 26.3, one Bedrock player |
| GEO | BEDROCK mode, automatic detection, no manual regions, limit 16, internal candidate pool 128 |
| Scenario | 2,756 zombies, fixed noon, cramming disabled, fixed player position and view |
| MSPT | 180-second warmup followed by six readings at 10-second intervals |
| JFR | 60-second profile recording, server-thread execution samples |

| Metric | v0.8.0 | v0.9.0-alpha |
| --- | ---: | ---: |
| Mean MSPT | 78.72 ms | 79.33 ms |
| GEO-related execution samples | 28 / 5,630 (0.497%) | 26 / 5,640 (0.461%) |
| GEO-related sampled allocation weight | 1 MiB | 3 MiB |
| Observed FPS | 90 | 90 |
| Eligible / tracked in group | 2,747 / 16 | 2,747 / 16 |

v0.9.0-alpha MSPT readings: 79.4, 78.4, 78.6, 78.5, 82.5, 78.6 ms.

JFR metrics are sample-based, not direct CPU utilization or total allocated memory. FPS is observational; no controlled GEO-off measurement is available. Small differences between versions do not establish a performance regression or improvement.

`Visible` denotes server-side tracking. The player tracked 16 of 2,747 eligible mobs (about 0.58%), not necessarily all mobs that would be tracked with GEO disabled.
