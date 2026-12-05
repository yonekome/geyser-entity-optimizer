<div align="center">
  <img src="src/main/resources/assets/geyser_entity_optimizer/icon.png" alt="Geyser Entity Optimizer" width="96">
  <h1>Geyser Entity Optimizer</h1>
  <p>
    <img src="https://img.shields.io/badge/Loader-Fabric-A9D9EE" alt="Fabric">
    <img src="https://img.shields.io/badge/Minecraft-26.3-B6DCC9" alt="Minecraft 26.3">
    <img src="https://img.shields.io/badge/Version-0.9.0--alpha-D1C4EF" alt="0.9.0-alpha">
    <img src="https://img.shields.io/badge/License-MIT-F4D9AE" alt="MIT">
  </p>
  <p align="center"><a href="README.md"><img src="docs/images/ui/lang-en.png" alt="English" width="122"></a>
  <img src="docs/images/ui/lang-ja-active.png" alt="日本語（表示中）" width="122"></p>
</div>

GEOは、モブが密集するトラップなどでクライアントの負荷を抑えるサーバー専用のFabric MODです。Geyser経由の統合版向けに開発しましたが、Java版にも使えます。

## 仕組み

![実測例：サーバー上のゾンビ2,756体のうち、密集グループ2,747体から16体を追跡対象にする](docs/images/tracking-ja.png)

モブを削除・統合せず、プレイヤーに送る追跡対象を絞ります。モブのAIやスポーン処理は変更しません。

| 機能 | 内容 |
| --- | --- |
| 自動検出 | モブが密集すると追跡数を制限し、密集が解消すると解除 |
| 個別設定 | プレイヤーごとに上限を変更・保存 |
| 段階的な復元 | 自動制御の上限を引き上げる際、追加追跡を分散 |
| 手動リージョン | 指定した範囲だけ別の上限を適用 |

## 性能測定

v0.9.0-alphaで、統合版プレイヤー1人がゾンビトラップ付近に接続した際の実測値です。

![クライアント90 FPS（観測値）、サーバー平均79.33 ms、GEO関連JFR実行サンプル比率0.461%](docs/images/ui/metrics-ja.png)

### 測定環境

| サーバー | 仕様 |
| --- | --- |
| CPU | Intel N150（4コア / 4スレッド） |
| メモリ | 12 GB（Javaヒープ 2～4 GiB） |
| OS | Ubuntu Server 24.04 |
| ゲーム | Java版 26.3 / Java 25 |

| クライアント | 仕様 |
| --- | --- |
| 端末 | Xiaomi Pad 5 |
| SoC・メモリ | Snapdragon 860 / 6 GB |
| OS | Android 17（Project Infinity X 4.2） |
| ディスプレイ | 120 Hz |
| ゲーム | 統合版 1.26.66.1 |
| 描画設定 | シンプル・描画距離10チャンク |
| FPS測定 | OSのゲームモード内蔵FPSモニター |

<sub>※ Geyser / Floodgate経由で接続。90 FPSはモニターの観測値で、平均値ではありません。GEO無効時との比較は未実施です。JFRの比率は実際のCPU使用率ではありません。</sub>

<a href="docs/benchmark.ja.md"><img src="docs/images/ui/benchmark-ja.png" alt="測定条件・詳細データ" width="224"></a>

## 導入方法

Minecraft 26.3 / Fabric Loader 0.20.1以上 / Java 25以上 / Fabric API（Command API v2）

統合版を対象にする場合はGeyserとFloodgateも必要です。

<a href="https://github.com/yonekome/geyser-entity-optimizer/releases"><img src="docs/images/ui/release-ja.png" alt="ダウンロード" width="224"></a>

1. サーバーを停止し、ワールドと設定をバックアップします。
2. Releasesから配布用JARを入手し、サーバーの `mods/` に配置します。旧版や `-sources.jar` は入れないでください。
3. サーバーを起動し、コンソールで `entityoptimizer status` を実行します。

クライアント側にMODを入れる必要はありません。初期設定では統合版プレイヤーを対象とし、ゾンビとスケルトンを自動検出します。

## 使い方

標準では、密集グループごとに16体まで追跡します。ゲーム内で `/eo preset light` と入力すると、自分の上限を8体に変更できます。

| プリセット | 上限 |
| --- | ---: |
| `ultra` | 4 |
| `light` | 8 |
| `standard` | 16 |
| `balanced` | 32 |
| `visible` | 64 |
| `high` | 128 |

`/eo limit <数>` で任意の上限に変更し、`/eo reset` で標準値に戻せます。設定できる範囲はサーバー側の上限に従います。

<sub>※ <code>/eo</code> が他のMODで使われている場合は <code>/entityoptimizerself</code> を使用してください。</sub>

## ドキュメント

<p align="center">
  <a href="docs/guide.ja.md"><img src="docs/images/ui/config-ja.png" alt="設定・コマンド" width="224"></a>
  <a href="docs/benchmark.ja.md"><img src="docs/images/ui/benchmark-ja.png" alt="測定条件・詳細データ" width="224"></a>
  <a href="docs/build.ja.md"><img src="docs/images/ui/build-ja.png" alt="ソースからビルド" width="224"></a>
  <a href="CHANGELOG.ja.md"><img src="docs/images/ui/changelog-ja.png" alt="変更履歴" width="224"></a>
  <a href="https://github.com/yonekome/geyser-entity-optimizer/issues"><img src="docs/images/ui/issues-ja.png" alt="不具合報告・改善提案" width="224"></a>
  <a href="LICENSE"><img src="docs/images/ui/license-ja.png" alt="ライセンス" width="224"></a>
</p>

## 利用上の注意

現在はアルファ版です。他の追跡制御MODとの併用は、事前に動作を確認してください。

追跡対象外のモブもサーバー上では活動を続けるため、接触や操作に影響する場合があります。GEOはクライアントの軽量化を目的としており、サーバーのTPS改善を保証するものではありません。

---

<sub>MIT License · Copyright (c) 2026 yonekome<br>GeyserMC・Minecraftとは独立した個人開発のMODです。</sub>
