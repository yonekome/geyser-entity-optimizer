<div align="center">
  <img src="src/main/resources/assets/geyser_entity_optimizer/icon.png" alt="Geyser Entity Optimizer" width="96">
  <h1>Geyser Entity Optimizer</h1>
  <p>
    <img src="https://img.shields.io/badge/Loader-Fabric-A9D9EE" alt="Fabric">
    <img src="https://img.shields.io/badge/Minecraft-26.4%20%2B%2026.4.1-B6DCC9" alt="Minecraft 26.4 / 26.4.1">
    <img src="https://img.shields.io/badge/Version-0.9.1--alpha-D1C4EF" alt="0.9.1-alpha">
    <img src="https://img.shields.io/badge/License-MIT-F4D9AE" alt="MIT">
  </p>
  <p align="center"><img src="docs/images/ui/lang-en-active.png" alt="English (current)" width="122">
  <a href="README.ja.md"><img src="docs/images/ui/lang-ja.png" alt="日本語" width="122"></a></p>
</div>

GEO is a server-side Fabric mod that reduces client-side load around crowded mob farms. It was built for Bedrock players connecting through Geyser, but also supports Java players.

## How it works

![Measured example: 2,756 zombies on the server, with 16 tracked out of 2,747 eligible zombies in one dense group](docs/images/tracking-en.png)

GEO limits which mobs a player tracks, rather than removing or merging mobs. Mob AI and spawning are unchanged.

### What happens when you defeat a mob?

![With a limit of 16, defeating four tracked mobs leaves 12 temporarily; four existing mobs become tracked, restoring the count to 16](docs/images/replenish-en.png)

As mobs are defeated, other mobs already on the server become visible. GEO does not spawn replacements.

Illustrated with enough eligible mobs within tracking range. Updates may take time; the actual rendered count can differ from the server-side tracking count.

### Automatic density detection

![Default settings: normal tracking at 24 mobs, a limit of 16 when the group reaches 64, release at 31; once active, the limit stays on at 32–63 mobs](docs/images/density-en.png)

Zombies and skeletons are enabled by default. You can also set separate limits for manually defined regions.

### Who gets optimized?

![BEDROCK: Bedrock players (default); MANUAL: named players; BOTH: Bedrock and named players; ALL: all players](docs/images/target-modes-en.png)

## Performance

Tested on Minecraft 26.4.1 with increasing numbers of zombies and one Bedrock player.

**Up to 12x higher FPS.** GEO maintained 120 FPS with 2,000 zombies by limiting tracking to 16 entities.

| Zombies | GEO enabled | GEO disabled | Improvement |
| ---: | ---: | ---: | ---: |
| 500 | 120 FPS | 39.33 FPS | 3.05x |
| 1,000 | 120 FPS | 21.83 FPS | 5.50x |
| 2,000 | 120 FPS | 10.00 FPS | 12.00x |

### Test environment

- Intel N150 / 12 GB RAM / Ubuntu Server 24.04
- Minecraft Java Edition 26.4.1 / Java 25
- One Bedrock player via Geyser and Floodgate
- FPS cap: 120; tracking limit: 16

<a href="docs/benchmark.md"><img src="docs/images/ui/benchmark-en.png" alt="Benchmark details" width="224"></a>

## Installation

Minecraft 26.4 / 26.4.1 / Fabric Loader 0.20.1+ / Java 25+ / Fabric API

Install Geyser and Floodgate when targeting Bedrock players.

<a href="https://github.com/yonekome/geyser-entity-optimizer/releases"><img src="docs/images/ui/release-en.png" alt="Downloads" width="224"></a>

1. Stop the server and back up your world and configuration.
2. Get the compiled JAR from Releases and place it in the server's `mods/` folder. Remove older GEO JARs and do not install the sources JAR.
3. Start the server and run `entityoptimizer status` in the console.

No client mod is required. By default, GEO targets Bedrock players and automatically detects zombies and skeletons.

## Usage

Players can change their own automatic tracking limit per dense group. Personal settings persist across sessions.

![Preset limits: ultra 4, light 8, standard 16, balanced 32, visible 64, high 128](docs/images/presets-en.png)

For example, set the limit to eight mobs:

```text
/eo preset light
```

Use `/eo limit <count>` to set a custom limit or `/eo reset` to restore the server default, subject to the server cap. When an automatic limit is raised, GEO spreads out additional tracking to reduce sudden load.

Personal limits apply to automatic detection. Use <code>/entityoptimizerself</code> if another mod already provides the <code>/eo</code> alias.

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

MIT License · Copyright (c) 2026 yonekome<br>An independent project, not an official GeyserMC or Minecraft product.
