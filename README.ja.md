<div align="center">
  <img src="src/main/resources/assets/geyser_entity_optimizer/icon.png" alt="Geyser Entity Optimizer アイコン" width="112" height="112">
  <h1>Geyser Entity Optimizer</h1>
  <p>モブはそのまま。追跡負荷だけを軽く。</p>
  <p>
    <img src="https://img.shields.io/badge/Loader-Fabric-A9D9EE" alt="Fabric">
    <img src="https://img.shields.io/badge/Minecraft-26.3-B6DCC9" alt="Minecraft 26.3">
    <img src="https://img.shields.io/badge/Version-0.9.0--alpha-D1C4EF" alt="0.9.0-alpha">
    <img src="https://img.shields.io/badge/License-MIT-F4D9AE" alt="MIT">
  </p>
  <p><a href="README.md">English</a> · 日本語</p>
</div>

## 概要

Geyser Entity Optimizer（GEO）は、Geyserを通じて接続する統合版プレイヤーへの不要なエンティティ追跡を削減するための、軽量なサーバー専用Fabric MODです。対象モードを変更することでJava版プレイヤーにも適用できます。

大量のモブが密集したトラップでは、クライアント側の描画負荷が大きくなることがあります。GEOはモブの削除や統合を行う代わりに、密集グループ内で対象プレイヤーごとに追跡するモブの数を制限します。追跡対象外のモブもサーバー上に存在し続けます。モブのAIやスポーン、トラップの仕組みを意図的に変更するものではありません。

**GEOは主にクライアント側の軽量化を目的としたMODであり、サーバー側のモブの演算処理やTPSの改善を目的とするものではありません。**

## 特徴

- 対応モブの密集状態を自動検出し、開始・解除のしきい値を別々に設定可能。
- プレイヤーごとの追跡上限、プリセット、設定の永続化。
- 自動密集検出の上限拡張中に追加追跡を段階的に実行（制御対象の処理で1人あたり10サーバーtickに最大16件の追跡開始）。
- 任意の手動リージョン設定。手動リージョンは自動検出より優先。
- 統合版限定・指定プレイヤー・両者・全プレイヤーの対象モード。
- サーバー側のみの導入で動作し、クライアントへのMOD導入は不要。
- 設定ファイルが存在しない場合は既定値を生成。既存ファイルは初期生成処理で上書きしません。

## 性能測定

v0.9.0-alphaをGeyser・Floodgate導入済みFabricサーバーで測定した一例です。ゾンビ2,756体が存在する環境で、自動密集検出を有効、手動リージョンを未設定とし、統合版プレイヤーがトラップ付近に接続した状態で測定しました。

| 測定項目 | 実測結果 |
| --- | ---: |
| ゾンビ総数 | 2,756 |
| 検出グループ内の対象ゾンビ数 | 2,747 |
| 同グループ内で検証プレイヤーが追跡したゾンビ数 | 16 |
| 対象個体数に対する追跡数の削減率 | 99.4% |
| 統合版クライアントの観測FPS | 100 FPS |
| 平均MSPT（`tick query` 6回の平均） | 79.33 ms |
| JFRのサーバースレッド上のGEO関連実行サンプル（60秒） | 26 / 5,640（0.461%） |
| GEO関連の割当サンプル重量（60秒） | 3 MiB |

FPSは観測値であり、MOD未導入時との統制された比較や性能保証ではありません。JFRのサンプル比率は実際のCPU使用率ではなく、割当サンプル重量も実際の総メモリ使用量ではありません。この高密度試験ではサーバー側のモブ演算負荷は依然として高く、TPSの向上は保証されません。

## 導入方法

### 動作要件

| 項目 | 要件 |
| --- | --- |
| Minecraft Java版サーバー | 26.3 |
| Fabric Loader | 0.20.1以上 |
| Java | 25以上（Java 25で検証） |
| Fabric API | Command API v2が必要。対応するFabric APIの導入を推奨（0.166.2+26.3で検証） |
| Geyser・Floodgate | 標準の統合版対象設定で使用。Java版のみのモードでは不要 |

1. Fabricサーバーを停止します。
2. リリース公開後は配布ページから `geyser-entity-optimizer-0.9.0-alpha.jar` を入手するか、後述の方法でソースからビルドします。`-sources.jar` は導入しません。
3. 配布用JARをサーバーの `mods/` に配置します。旧版のGEO JARは重複読み込みを防ぐため、同フォルダから取り除きます。
4. サーバーを起動し、コンソールで `entityoptimizer status` を実行します。MODが有効であること、統合版を対象とする場合はFloodgateが認識されていることを確認します。
5. プレイヤーが接続した状態で、定期更新後に `entityoptimizer status` と `entityoptimizer stats` を確認します。

標準の対象モードは `BEDROCK` です。Floodgateがない場合は統合版判定がfalseになるため、Java版のみで利用する場合は必要に応じて `MANUAL` または `ALL` を選択してください。

## コマンド

### プレイヤー向け

`/eo`（利用可能な場合の短縮名）または `/entityoptimizerself`（正式コマンド）を使用します。自動密集検出が有効な場合に、最適化対象のプレイヤーが利用できます。

| コマンド | 説明 |
| --- | --- |
| `/eo` | 自分の設定・状態を表示します。 |
| `/eo limit <count>` | 自分の自動追跡上限を変更します（標準の範囲は1～128、サーバー設定の上限に従う）。 |
| `/eo preset <name>` | 下表のプリセットを適用します。 |
| `/eo reset` | 個別設定を削除し、サーバーの既定値に戻します。 |

| プリセット | 上限 |
| --- | ---: |
| `ultra` | 4 |
| `light` | 8 |
| `standard` | 16 |
| `balanced` | 32 |
| `visible` | 64 |
| `high` | 128 |

プリセットもサーバー設定の上限を超えることはできません。個別設定はUUID単位で保存され、変更には接続単位で1秒間のクールダウンが適用されます。個別設定は自動密集検出に適用され、手動リージョンの上限には影響しません。

### 管理者向け

管理者コマンド権限が必要です。サーバーコンソールから実行する場合は先頭の `/` を省略します。

| コマンド | 説明 |
| --- | --- |
| `/entityoptimizer status` | 設定・Floodgate認識・対象プレイヤー・追跡拡張状態を表示します。 |
| `/entityoptimizer stats` | 最新の定期追跡統計を表示します。 |
| `/entityoptimizer reload` | メイン設定を再読み込みします。不正・危険な変更は拒否されます。 |
| `/entityoptimizer enable` | 現在のサーバー稼働中のみ最適化を有効にします。 |
| `/entityoptimizer disable` | 現在のサーバー稼働中のみ最適化を無効にします。 |
| `/entityoptimizer limit <region> <count>` | 現在の稼働中のみ手動リージョンの上限を変更します（1～4096、接続中の増加には追加制限あり）。 |

有効化・無効化には全プレイヤーの退出が必要です。対象モード・指定プレイヤー・リージョン構造の変更も、プレイヤーがいない状態で行ってください。接続中の手動リージョン上限の引き上げは、急激な追跡増加を防ぐため制限されています。有効化・無効化・リージョン上限変更のコマンドはメイン設定ファイルを書き換えません。

## 設定ファイル

サーバーの `config/` に2つのJSONファイルを使用します。設定が最初に参照されたとき、存在しないファイルは既定値で生成されます。必要に応じて状態確認コマンドを実行し、設定を初期化・確認してください。編集前のバックアップを推奨します。

### メイン設定 — `entityoptimizer.json`

```json
{
  "enabled": true,
  "targetMode": "BEDROCK",
  "players": [],
  "refreshIntervalTicks": 10,
  "regions": []
}
```

| 設定項目 | 説明 |
| --- | --- |
| `enabled` | 最適化全体の有効・無効。 |
| `targetMode` | 対象プレイヤーの選択モード（下表）。 |
| `players` | 指定プレイヤーの正確なスコアボード名。 |
| `refreshIntervalTicks` | 手動リージョンの更新間隔（1～200サーバーtick）。 |
| `regions` | 任意の手動リージョン。自動検出のみの場合は空配列のままにします。 |

| モード | 対象プレイヤー |
| --- | --- |
| `BEDROCK` | Floodgateで識別されたプレイヤー。 |
| `MANUAL` | `players` に指定されたプレイヤー。 |
| `BOTH` | Floodgateで識別されたプレイヤーと `players` に指定されたプレイヤー。 |
| `ALL` | 接続しているすべてのプレイヤー。 |

このファイルの変更は `/entityoptimizer reload` で反映できます。接続中の危険な変更は拒否されます。起動時に設定が不正な場合は、ファイルを勝手に置き換えず、最適化が無効な状態にフォールバックします。

### 自動密集検出設定 — `entityoptimizer-auto.json`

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

| 設定項目 | 説明 |
| --- | --- |
| `enabled` | 自動密集検出の有効・無効。メイン設定も有効である必要があります。 |
| `activationThreshold` | 最適化を開始するグループ内の個体数。 |
| `releaseThreshold` | 有効なグループの個体数がこの値を下回ると最適化を解除します。 |
| `maxVisible` | 対象プレイヤー1人・密集グループ1つあたりの既定追跡上限。 |
| `entityTypes` | 自動密集検出の対象モブID。 |
| `joinDiagnostics` | 接続時の追跡診断を有効にします。 |
| `maxPlayerVisible` | プレイヤーが設定できる最大上限（最大128）。 |
| `playerLimits` | UUIDごとの保存済み個別設定。通常はプレイヤーコマンドで操作します。 |

既定追跡上限は解除しきい値より小さく、解除しきい値は開始しきい値より小さく設定してください。個別設定の最大上限は既定追跡上限以上とします。自動密集検出の定期更新間隔は手動リージョンとは独立した10サーバーtickです。

**自動密集検出設定を手動で編集した場合は、サーバーを再起動してください。** `/entityoptimizer reload` はメイン設定のみを読み込みます。プレイヤーごとの設定はプレイ中にコマンドで変更できます。

自動密集検出に対応するモブID：

- `minecraft:zombie`、`minecraft:skeleton`（標準で有効）
- `minecraft:spider`、`minecraft:cave_spider`、`minecraft:husk`、`minecraft:stray`、`minecraft:drowned`

### 任意の手動リージョン

メイン設定の `regions` 配列にリージョンオブジェクトを追加します。例：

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

座標は例なので、実際のトラップの範囲に置き換えてください。最小座標は範囲に含まれ、最大座標は含まれません。手動リージョンに該当する個体は、自動密集検出より手動リージョンが優先されます。有効なリージョン同士は重ならないように設定し、リージョン構造の変更は全プレイヤーが退出した状態で行ってください。

## 互換性と制限事項

- アルファ版です。導入・更新前にワールドと設定をバックアップし、利用するMOD構成で事前に検証してください。
- 開発環境ではMinecraft 26.3、Fabric、Geyser・Floodgate、Lithium、PandaOcclusionとの組み合わせで検証しています。他のバージョンや追跡関連MODすべてとの互換性は保証されません。
- GEOはエンティティ追跡を制限するもので、サーバー上のモブ数を制限するものではありません。非表示のモブもプレイヤーやワールドに作用する場合があり、追跡対象外のモブとのクライアント側の操作に影響する可能性があります。通常のプレイ領域では適切な上限を設定してください。
- 自動密集検出は対応モブに限定されます。騎乗中のモブや他のエンティティを乗せているモブは最適化対象外です。
- 追跡状態は定期的に調整されるため、一時的な上限超過や復元の遅れが生じる場合があります。拡張時の流量制御は、全パケットや全エンティティのスポーン数を制限するものではありません。
- 統計は定期更新値です。`Visible` はサーバー側の追跡数を表し、クライアント画面上の実際の描画数とは限りません。
- 本プロジェクトは独立した開発物であり、GeyserMCやMinecraftの公式製品ではありません。

## ソースコードからビルド

JDK 25と同梱のGradle Wrapperを使用します。リポジトリのルートで実行してください。

```bash
./gradlew clean build --dependency-verification strict
```

Windowsでは `./gradlew` の代わりに `gradlew.bat` を使用します。成果物は `build/libs/` に出力されます。サーバーに導入するのはソースコードJARではなく配布用JARです。

ビルドでは外部依存関係のロック・検証を使用し、Loomがローカル生成するMinecraft JARについては限定的な検証例外を設定しています。コンパイル時にバージョンを固定したFloodgate APIのスナップショットを使用します。インターネット接続が必要な場合があり、オフラインビルドや異なる環境での再現性は保証されません。開発中、最終メタデータ・アイコン反映前の同一環境でのJAR再現性は確認済みです。

## フィードバック・開発への参加

不具合報告、互換性の報告、改善提案やコードへの貢献を歓迎します。不具合報告の際は、Minecraft・Fabric・GEO・関連MODのバージョン、設定内容（個人情報などは除く）、再現手順、関連ログを添えてください。

## ライセンス

[MIT License](LICENSE) のもとで公開します。Copyright (c) 2026 yonekome.
