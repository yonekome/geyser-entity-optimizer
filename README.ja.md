<div align="center">
  <img src="src/main/resources/assets/geyser_entity_optimizer/icon.png" alt="Geyser Entity Optimizer" width="96">
  <h1>Geyser Entity Optimizer</h1>
  <p>
    <img src="https://img.shields.io/badge/Loader-Fabric-A9D9EE" alt="Fabric">
    <img src="https://img.shields.io/badge/Minecraft-26.3-B6DCC9" alt="Minecraft 26.3">
    <img src="https://img.shields.io/badge/Version-0.9.0--alpha-D1C4EF" alt="0.9.0-alpha">
    <img src="https://img.shields.io/badge/License-MIT-F4D9AE" alt="MIT">
  </p>
  <p><a href="README.md">English</a> · 日本語</p>
</div>

GEOは、大量のモブが集まる場所での動作を軽くする、サーバー専用のFabric MODです。Geyser経由で接続する統合版を主な対象とし、プレイヤーごとに追跡するモブの数を制限します。Java版にも対応しています。

## 仕組み

![サーバー上のゾンビ2,756体のうち、密集グループの2,747体から16体をプレイヤーの追跡対象にする模式図](docs/images/tracking-ja.png)

モブ自体は削除・統合しません。AIやスポーンの仕組みも変更しないため、サーバー側のモブ演算は残ります。

| 主な機能 | 内容 |
| --- | --- |
| 自動検出 | モブが密集すると追跡数を制限。密集が解消すると解除 |
| 個別設定 | プレイヤーごとに追跡上限を変更・保存 |
| 段階的な復元 | 自動制御の上限を引き上げた際、追加追跡を分散 |
| 手動リージョン | 指定した範囲だけ個別に制御 |

## 性能測定

統合版プレイヤー1人でゾンビトラップ付近に接続し、v0.9.0-alphaを測定した結果です。

| 測定項目 | 結果 |
| --- | ---: |
| ゾンビ総数 | 2,756体 |
| 密集グループの対象数 → 追跡数 | 2,747 → 16体 |
| 対象グループに占める追跡割合 | 0.58% |
| クライアントFPS（観測値） | **90 FPS** |
| サーバー平均MSPT | 79.33 ms |
| GEO関連のJFR実行サンプル比率 | 0.461% |

### 測定環境

| | サーバー | クライアント |
| --- | --- | --- |
| 機器・CPU | Intel N150（4コア / 4スレッド） | Xiaomi Pad 5 / Snapdragon 860 |
| メモリ | 12 GB（Javaヒープ 2～4 GiB） | 6 GB |
| OS | Ubuntu Server 24.04 | Android 17（Project Infinity X 4.2） |
| ディスプレイ | — | 120 Hz |
| ゲーム | Java版 26.3 / Java 25 | 統合版 1.26.66.1 |
| 描画設定 | — | シンプル・描画距離10チャンク |
| FPS測定 | — | OSのゲームモード内蔵FPSモニター |

接続はGeyser / Floodgate経由。90 FPSはモニターで確認した値で、平均FPSではありません。GEOを無効にした場合との比較は未実施です。JFRの比率は実際のCPU使用率とは異なります。

[測定条件・詳細データ](docs/guide.ja.md#性能測定の詳細)

## 導入方法

**Minecraft 26.3 / Fabric Loader 0.20.1以上 / Java 25以上 / Fabric API（Command API v2）**

統合版を対象にする場合はGeyserとFloodgateも導入してください。

1. サーバーを停止し、ワールド・設定をバックアップする。
2. [Releases](https://github.com/yonekome/geyser-entity-optimizer/releases) から配布用JARを入手する（公開後）。
3. サーバーの `mods/` にJARを配置して起動する。旧版や `-sources.jar` は入れない。
4. コンソールで `entityoptimizer status` を実行し、動作を確認する。

クライアント側へのMOD導入は不要です。標準設定では統合版プレイヤーのみを対象とし、ゾンビとスケルトンを検出します。

## 使い方

自動検出の標準上限は、プレイヤー1人・密集グループ1つにつき16体です。
ゲーム内で `/eo preset light` と入力すると8体に変更できます。

| プリセット | ultra | light | standard | balanced | visible | high |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| 上限 | 4 | 8 | 16 | 32 | 64 | 128 |

`/eo limit <数>` で任意の上限、`/eo reset` でサーバーの既定値に戻せます（サーバー設定の上限内）。

[設定・コマンドの詳細](docs/guide.ja.md) · [変更履歴](CHANGELOG.md)

## 利用上の注意

- 現在はアルファ版です。他の追跡制御MODとの併用は事前に検証してください。
- 見えないモブもサーバー上で活動するため、接触や操作に影響する場合があります。
- 主な目的はクライアントの軽量化です。TPSの改善を目的としたMODではありません。

## 開発・フィードバック

[不具合報告・改善提案](https://github.com/yonekome/geyser-entity-optimizer/issues) · [ソースからビルドする方法](docs/guide.ja.md#ソースからビルド)

[MIT License](LICENSE) — Copyright (c) 2026 yonekome

GeyserMC・Minecraftとは独立した個人開発のMODです。
