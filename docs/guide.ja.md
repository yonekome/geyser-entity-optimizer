# 設定・コマンドガイド

<p align="center"><a href="guide.md"><img src="../docs/images/ui/lang-en.png" alt="English" width="122"></a>
  <img src="../docs/images/ui/lang-ja-active.png" alt="日本語（表示中）" width="122"></p>

<a href="../README.ja.md"><img src="../docs/images/ui/back-ja.png" alt="READMEに戻る" width="224"></a>

## コマンド

### プレイヤー向け

`/eo`（利用可能な場合の短縮名）または `/entityoptimizerself`（正式コマンド）を使用します。自動密集検出が有効な場合に、最適化対象のプレイヤーが利用できます。

| コマンド | 説明 |
| --- | --- |
| `/eo` | 自分の設定・状態を表示します。 |
| `/eo limit <count>` | 自分の自動追跡上限を変更します（標準の範囲は1～128、サーバー設定の上限に従う）。 |
| `/eo preset <name>` | 下表のプリセットを適用します。 |
| `/eo reset` | 個別設定を削除し、サーバーの標準値に戻します。 |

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
| `/entityoptimizer stats` | 直近の追跡数などを表示。 |
| `/entityoptimizer reload` | メイン設定を再読み込みします。不正・危険な変更は拒否されます。 |
| `/entityoptimizer enable` | 再起動まで最適化を有効にします。 |
| `/entityoptimizer disable` | 再起動まで最適化を無効にします。 |
| `/entityoptimizer limit <region> <count>` | 再起動まで手動リージョンの上限を変更します（1～4096、接続中の増加には追加制限あり）。 |

有効化・無効化には全プレイヤーの退出が必要です。対象モード・指定プレイヤー・リージョン構造の変更も、プレイヤーがいない状態で行ってください。接続中の手動リージョン上限の引き上げは、急激な追跡増加を防ぐため制限されています。有効化・無効化・リージョン上限変更のコマンドはメイン設定ファイルを書き換えません。

## 設定ファイル

サーバーの `config/` に2つのJSONファイルを使用します。設定が最初に参照されたとき、存在しないファイルは標準値で生成されます。必要に応じて状態確認コマンドを実行し、設定を初期化・確認してください。編集前のバックアップを推奨します。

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
| `enabled` | MOD全体のオン・オフ。 |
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
| `maxVisible` | 対象プレイヤー1人・密集グループ1つあたりの標準の追跡上限。 |
| `entityTypes` | 自動密集検出の対象モブID。 |
| `joinDiagnostics` | 接続時の追跡診断を有効にします。 |
| `maxPlayerVisible` | プレイヤーが設定できる最大上限（最大128）。 |
| `playerLimits` | UUIDごとの保存済み個別設定。通常はプレイヤーコマンドで操作します。 |

標準の追跡上限は解除しきい値より小さく、解除しきい値は開始しきい値より小さく設定してください。個別設定の最大上限は標準の追跡上限以上とします。自動密集検出の定期更新間隔は手動リージョンとは独立した10サーバーtickです。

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

## ソースからビルド

<a href="build.ja.md"><img src="../docs/images/ui/build-ja.png" alt="ソースからビルド" width="224"></a>

## 性能測定の詳細

<a href="benchmark.ja.md"><img src="../docs/images/ui/benchmark-ja.png" alt="測定条件・詳細データ" width="224"></a>
