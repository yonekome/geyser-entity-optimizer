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

GEOは、モブが密集するトラップなどでプレイ中の重さを抑える、サーバー専用のFabric MODです。Geyser経由の統合版向けに開発しましたが、Java版でも使えます。

## 仕組み

![実測例：ゾンビ2,756体がサーバーに存在し、密集グループ2,747体のうち16体を追跡](docs/images/tracking-ja.png)

GEOはモブを削除・統合せず、プレイヤーに送る情報を絞ってクライアントの負荷を抑えます。AIやスポーン処理は変更しません。

### 倒すとどうなる？

![上限16体の例：16体を追跡中、4体倒して一時的に12体になり、残っているモブから4体が新たに追跡されて16体に戻る](docs/images/replenish-ja.png)

倒すと、まだサーバーにいるモブが順次見えるようになります。新しくモブをスポーンさせるわけではありません。

<sub>※ 十分な対象モブが残り、追跡範囲内にいる場合の例です。補充には更新処理による遅れがあり、実際の描画数と追跡数は異なる場合があります。</sub>

### 密集した場所を自動で検出

![初期設定：24体では通常追跡、64体で上限16体の制限が始まり、31体になると解除。制限中は32～63体でも継続](docs/images/density-ja.png)

初期設定ではゾンビとスケルトンが対象です。指定した範囲だけ別の上限を適用することもできます。

### 対象プレイヤー

![BEDROCK：統合版（初期設定）、MANUAL：指定プレイヤー、BOTH：統合版と指定プレイヤー、ALL：全プレイヤー](docs/images/target-modes-ja.png)

## 性能測定

v0.9.0-alphaで、ゾンビ2,756体がいる環境に統合版プレイヤー1人が接続し、GEOの有効・無効・再有効を比較しました。

![GEO有効時90.75 FPS、無効時4.00 FPS、有効時は無効時の約22.69倍（観測値の平均）](docs/images/ui/metrics-ja.png)

### 測定環境

| サーバー | 仕様 |
| --- | --- |
| 機種 | youyeetoo BY53 |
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

無効時はブロックの表示不良やチェストを開けない状態が発生し、再有効化後は正常に戻りました。

<sub>※ Geyser / Floodgate経由で接続。有効時は12回、無効時は6回のFPS観測値の平均です。単一端末・単一環境での結果であり、他の環境での性能向上を保証するものではありません。</sub>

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

密集グループごとの自分の追跡上限を、ゲーム内から変更できます。設定は保存されるため、次回接続時も引き継がれます。

![プリセット別の上限：ultra 4体、light 8体、standard 16体、balanced 32体、visible 64体、high 128体](docs/images/presets-ja.png)

例えば、8体に変更する場合：

```text
/eo preset light
```

`/eo limit <数>` で任意の上限に変更し、`/eo reset` で標準値に戻せます。設定できる範囲はサーバー側の上限に従います。上限を増やすときは追加追跡を段階的に行い、急な負荷増加を抑えます。

<sub>※ 個別設定は自動密集検出に適用されます。<code>/eo</code> が他のMODで使われている場合は <code>/entityoptimizerself</code> を使用してください。</sub>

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
