# Configuration and command reference

<p align="center"><img src="../docs/images/ui/lang-en-active.png" alt="English (current)" width="122">
  <a href="guide.ja.md"><img src="../docs/images/ui/lang-ja.png" alt="日本語" width="122"></a></p>

<a href="../README.md"><img src="../docs/images/ui/back-en.png" alt="Back to README" width="224"></a>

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

<a href="build.md"><img src="../docs/images/ui/build-en.png" alt="Build from source" width="224"></a>

## Benchmark details

<a href="benchmark.md"><img src="../docs/images/ui/benchmark-en.png" alt="Benchmark details" width="224"></a>
