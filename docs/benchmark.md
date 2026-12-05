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
