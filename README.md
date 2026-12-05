<div align="center">
  <img src="src/main/resources/assets/geyser_entity_optimizer/icon.png" alt="Geyser Entity Optimizer" width="96">
  <h1>Geyser Entity Optimizer</h1>
  <p>
    <img src="https://img.shields.io/badge/Loader-Fabric-A9D9EE" alt="Fabric">
    <img src="https://img.shields.io/badge/Minecraft-26.3-B6DCC9" alt="Minecraft 26.3">
    <img src="https://img.shields.io/badge/Version-0.9.0--alpha-D1C4EF" alt="0.9.0-alpha">
    <img src="https://img.shields.io/badge/License-MIT-F4D9AE" alt="MIT">
  </p>
  <p align="center"><img src="docs/images/ui/lang-en-active.png" alt="English (current)" width="122">
  <a href="README.ja.md"><img src="docs/images/ui/lang-ja.png" alt="日本語" width="122"></a></p>
</div>

GEO is a server-side Fabric mod for dense mob farms. It reduces client-side load by limiting the mobs each player tracks. Built for Bedrock players connecting through Geyser, it can also target Java players.

## How it works

![Measured example: 2,756 zombies remain on the server; the player tracks 16 of 2,747 eligible zombies in the dense group](docs/images/tracking-en.png)

GEO limits tracking rather than deleting or merging mobs. Mob AI and spawning remain unchanged.

| Feature | What it does |
| --- | --- |
| Automatic detection | Limits tracking in dense groups and releases the limit as they disperse |
| Personal limits | Players can change and save their own tracking limits |
| Gradual expansion | Spreads additional tracking when an automatic limit is increased |
| Manual regions | Applies separate limits to designated areas |

## Performance

Measured with v0.9.0-alpha and one Bedrock player near a zombie farm.

![Observed client frame rate: 90 FPS; mean server MSPT: 79.33 ms; GEO-related JFR execution sample share: 0.461%](docs/images/ui/metrics-en.png)

### Test environment

| Server | Specification |
| --- | --- |
| CPU | Intel N150 (4 cores / 4 threads) |
| Memory | 12 GB (Java heap 2–4 GiB) |
| OS | Ubuntu Server 24.04 |
| Game | Java Edition 26.3 / Java 25 |

| Client | Specification |
| --- | --- |
| Device | Xiaomi Pad 5 |
| SoC / memory | Snapdragon 860 / 6 GB |
| OS | Android 17 (Project Infinity X 4.2) |
| Display | 120 Hz |
| Game | Bedrock Edition 1.26.66.1 |
| Graphics | Simple; 10-chunk render distance |
| FPS measurement | Built-in OS game mode FPS monitor |

<sub>Note: Connected through Geyser / Floodgate. 90 FPS is an observed reading, not an average. No controlled GEO-off comparison was performed. JFR sample share is not CPU utilization.</sub>

<a href="docs/benchmark.md"><img src="docs/images/ui/benchmark-en.png" alt="Benchmark details" width="224"></a>

## Installation

Minecraft 26.3 / Fabric Loader 0.20.1+ / Java 25+ / Fabric API (Command API v2)

Install Geyser and Floodgate when targeting Bedrock players.

<a href="https://github.com/yonekome/geyser-entity-optimizer/releases"><img src="docs/images/ui/release-en.png" alt="Downloads" width="224"></a>

1. Stop the server and back up your world and configuration.
2. Get the compiled JAR from Releases and place it in the server's `mods/` folder. Remove older GEO JARs and do not install the sources JAR.
3. Start the server and run `entityoptimizer status` in the console.

No client mod is required. By default, GEO targets Bedrock players and automatically detects zombies and skeletons.

## Usage

The default automatic limit is 16 mobs per dense group per targeted player. Enter `/eo preset light` in game to change your limit to 8.

| Preset | Limit |
| --- | ---: |
| `ultra` | 4 |
| `light` | 8 |
| `standard` | 16 |
| `balanced` | 32 |
| `visible` | 64 |
| `high` | 128 |

Use `/eo limit <count>` to set a custom limit or `/eo reset` to restore the server default, subject to the server cap.

<sub>Note: Use <code>/entityoptimizerself</code> if another mod already provides the <code>/eo</code> alias.</sub>

## Documentation

<p align="center">
  <a href="docs/guide.md"><img src="docs/images/ui/config-en.png" alt="Configuration &amp; commands" width="224"></a>
  <a href="docs/benchmark.md"><img src="docs/images/ui/benchmark-en.png" alt="Benchmark details" width="224"></a>
  <a href="docs/build.md"><img src="docs/images/ui/build-en.png" alt="Build from source" width="224"></a>
  <a href="CHANGELOG.md"><img src="docs/images/ui/changelog-en.png" alt="Changelog" width="224"></a>
  <a href="https://github.com/yonekome/geyser-entity-optimizer/issues"><img src="docs/images/ui/issues-en.png" alt="Issues &amp; feedback" width="224"></a>
  <a href="LICENSE"><img src="docs/images/ui/license-en.png" alt="License" width="224"></a>
</p>

## Limitations

GEO is alpha software. Test compatibility with other entity tracking mods before use.

Untracked mobs remain active on the server and may affect collisions and interactions. GEO targets client performance; it does not guarantee improved server TPS.

---

<sub>MIT License · Copyright (c) 2026 yonekome<br>An independent project, not an official GeyserMC or Minecraft product.</sub>
