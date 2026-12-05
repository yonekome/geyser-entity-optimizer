<div align="center">
  <img src="src/main/resources/assets/geyser_entity_optimizer/icon.png" alt="Geyser Entity Optimizer" width="96">
  <h1>Geyser Entity Optimizer</h1>
  <p>
    <img src="https://img.shields.io/badge/Loader-Fabric-A9D9EE" alt="Fabric">
    <img src="https://img.shields.io/badge/Minecraft-26.3-B6DCC9" alt="Minecraft 26.3">
    <img src="https://img.shields.io/badge/Version-0.9.0--alpha-D1C4EF" alt="0.9.0-alpha">
    <img src="https://img.shields.io/badge/License-MIT-F4D9AE" alt="MIT">
  </p>
  <p>English · <a href="README.ja.md">日本語</a></p>
</div>

GEO is a server-side Fabric mod for dense mob farms. It limits how many mobs a player tracks, reducing client-side load without deleting mobs. Designed for Bedrock players connecting through Geyser, it can also target Java players.

## How it works

![Measured example: 2,756 zombies remain on the server, and the player tracks 16 of 2,747 eligible zombies in the dense group](docs/images/tracking-en.png)

Mob AI and spawning are left unchanged; the server still simulates the mobs.

| Feature | What it does |
| --- | --- |
| Automatic detection | Limits tracking in dense groups and releases the limit as groups disperse |
| Personal limits | Each player can change and save their own limit |
| Gradual expansion | Spreads additional tracking when automatic limits are increased |
| Manual regions | Applies separate limits to designated areas |

## Performance

Measured with v0.9.0-alpha and one Bedrock player near a zombie farm.

| Metric | Result |
| --- | ---: |
| Total zombies | 2,756 |
| Eligible group size → tracked | 2,747 → 16 |
| Tracked share of eligible group | 0.58% |
| Observed client frame rate | **90 FPS** |
| Mean server MSPT | 79.33 ms |
| GEO-related JFR execution sample share | 0.461% |

### Test environment

| | Server | Client |
| --- | --- | --- |
| Hardware / CPU | Intel N150 (4 cores / 4 threads) | Xiaomi Pad 5 / Snapdragon 860 |
| Memory | 12 GB (Java heap 2–4 GiB) | 6 GB |
| OS | Ubuntu Server 24.04 | Android 17 (Project Infinity X 4.2) |
| Display | — | 120 Hz |
| Game | Java Edition 26.3 / Java 25 | Bedrock Edition 1.26.66.1 |
| Graphics settings | — | Simple; 10-chunk render distance |
| FPS measurement | — | Built-in OS game mode FPS monitor |

Connection: Geyser / Floodgate. The 90 FPS reading is an observed value, not a measured average. No controlled comparison with GEO disabled was performed. JFR sample share is not CPU utilization.

[Full benchmark notes](docs/guide.md#benchmark-details)

## Installation

**Minecraft 26.3 / Fabric Loader 0.20.1+ / Java 25+ / Fabric API (Command API v2)**

Install Geyser and Floodgate as well when targeting Bedrock players.

1. Stop the server and back up the world and configuration.
2. Get the compiled JAR from [Releases](https://github.com/yonekome/geyser-entity-optimizer/releases) when available.
3. Place it in the server's `mods/` directory and start the server. Remove older GEO JARs; do not install the sources JAR.
4. Run `entityoptimizer status` in the console to check the setup.

No client mod is required. By default, GEO targets Bedrock players and detects zombies and skeletons.

## Usage

The default automatic tracking limit is 16 mobs per dense group per targeted player. For example, `/eo preset light` changes your limit to 8.

| Preset | ultra | light | standard | balanced | visible | high |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Limit | 4 | 8 | 16 | 32 | 64 | 128 |

Use `/eo limit <count>` for a custom limit or `/eo reset` to restore the server default, subject to the server cap.

[Configuration and command reference](docs/guide.md) · [Changelog](CHANGELOG.md)

## Limitations

- Alpha software. Test compatibility with other tracking mods before use.
- Untracked mobs remain active on the server and may affect collisions and interactions.
- GEO targets client performance rather than improving server TPS.

## Development and feedback

[Report bugs or suggest improvements](https://github.com/yonekome/geyser-entity-optimizer/issues) · [Build from source](docs/guide.md#building-from-source)

[MIT License](LICENSE) — Copyright (c) 2026 yonekome

An independent project, not an official GeyserMC or Minecraft product.
