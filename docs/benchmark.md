# Benchmark details

<p align="center"><img src="../docs/images/ui/lang-en-active.png" alt="English (current)" width="122">
  <a href="benchmark.ja.md"><img src="../docs/images/ui/lang-ja.png" alt="日本語" width="122"></a></p>

<a href="../README.md"><img src="../docs/images/ui/back-en.png" alt="Back to README" width="224"></a>

| Item | Test conditions |
| --- | --- |
| Server | youyeetoo BY53 / Intel N150 / 12 GB installed RAM / Ubuntu Server 24.04 |
| Java | OpenJDK 25, `-Xms2G -Xmx4G` |
| Client | Xiaomi Pad 5 / Snapdragon 860 / 6 GB RAM / 120 Hz |
| Client OS | Android 17 (custom ROM: Project Infinity X 4.2) |
| Bedrock version | 1.26.66.1 |
| Graphics settings | Simple; 10-chunk render distance |
| FPS measurement | Built-in OS game mode FPS monitor (discrete readings) |
| Mods | Fabric API, Lithium, FerriteCore, Geyser, Floodgate, Carpet, PandaOcclusion, BlueMap, GEO |
| Game | Minecraft Java Edition 26.3, one Bedrock player |
| GEO | BEDROCK mode, automatic detection, no manual regions, limit 16, internal candidate pool 128 |
| Scenario | 2,756 zombies, cramming disabled; noon, position and view fixed in the earlier JFR test |
| MSPT | 180-second warmup followed by six readings at 10-second intervals |
| JFR | 60-second profile recording, server-thread execution samples |

## Final release JAR: enabled / disabled comparison (2026-12-05)

Tested v0.9.0-alpha built by GitHub Actions from commit `9f68a9e`. The tested release JAR has SHA-256 `cdafa4fab0f23f40d60f1d752c7de2deff3d957eef4c03abb105eddde1200e61`.

The same JAR was used throughout. GEO was toggled at runtime while the Bedrock player was disconnected, and the player then reconnected. Six readings per condition were taken at nominal 10-second intervals.

| Metric | A1: enabled | B: disabled | A2: re-enabled |
| --- | ---: | ---: | ---: |
| Mean FPS readings | 89.17 | 4.00 | 92.33 |
| Min–max FPS | 85–93 | 4–4 | 90–98 |
| Mean MSPT | 78.23 ms | 79.82 ms | 81.12 ms |
| Total zombies | 2,756 | 2,756 | 2,756 |
| Eligible / tracked | 2,747 / 16 | — | 2,747 / 16 |
| Gameplay | No observed stutter or perceived delay | Missing block rendering; camera movement possible; chest could not be opened | Normal gameplay restored |

| Reading | A1 FPS | B FPS | A2 FPS | A1 MSPT (ms) | B MSPT (ms) | A2 MSPT (ms) |
| ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 1 | 90 | 4 | 98 | 79.1 | 80.0 | 80.9 |
| 2 | 91 | 4 | 90 | 79.1 | 80.0 | 81.3 |
| 3 | 86 | 4 | 91 | 77.8 | 80.3 | 79.9 |
| 4 | 90 | 4 | 93 | 78.0 | 79.8 | 80.5 |
| 5 | 93 | 4 | 92 | 77.7 | 79.2 | 81.2 |
| 6 | 85 | 4 | 90 | 77.7 | 79.6 | 82.9 |

The mean of 12 enabled FPS readings was 90.75, compared with 4.00 when disabled (about 22.69 times as high). Mean MSPT was 79.68 ms enabled and 79.82 ms disabled; no clear difference was established. All conditions exceeded the 50 ms target.

FPS values are arithmetic means of discrete readings, not continuous frame averages. This was one A/B/A sequence on one device and environment; thermal and time effects were not isolated. The actual disabled tracking count was not measured. The individual contributions of rendering, networking and packet processing were not determined.

## Tracking replenishment test

The same release JAR was tested separately with ALL mode and one Carpet fake player.

| Metric | Before removal | After removal and replenishment |
| --- | ---: | ---: |
| Total zombies / Eligible | 80 / 80 | 76 / 76 |
| Limit / Selected / Visible | 16 / 16 / 16 | 16 / 16 / 16 |
| Inferred tracked IDs | 334–349 | 338–353 |

Four zombies (IDs 334–337) were removed by command. Statistics and remaining IDs were checked after a 15-second wait. The selection rules and statistics support the inference that four existing mobs became tracked. Per-entity tracking state, actual combat interactions and exact replenishment latency were not directly measured.

## Earlier version comparison and JFR measurements

These measurements were separate from the final release JAR A/B/A comparison.

| Metric | v0.8.0 | v0.9.0-alpha |
| --- | ---: | ---: |
| Mean MSPT | 78.72 ms | 79.33 ms |
| GEO-related execution samples | 28 / 5,630 (0.497%) | 26 / 5,640 (0.461%) |
| GEO-related sampled allocation weight | 1 MiB | 3 MiB |
| Observed FPS | 90 | 90 |
| Eligible / tracked in group | 2,747 / 16 | 2,747 / 16 |

v0.9.0-alpha MSPT readings: 79.4, 78.4, 78.6, 78.5, 82.5, 78.6 ms.

JFR metrics are sample-based, not direct CPU utilization or total allocated memory. FPS is observational; this earlier version comparison did not include a GEO-off control. Small differences between versions do not establish a performance regression or improvement.

`Visible` denotes server-side tracking. The player tracked 16 of 2,747 eligible mobs (about 0.58%), not necessarily all mobs that would be tracked with GEO disabled.
