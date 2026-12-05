# 性能測定の詳細

<p align="center"><a href="benchmark.md"><img src="../docs/images/ui/lang-en.png" alt="English" width="122"></a>
  <img src="../docs/images/ui/lang-ja-active.png" alt="日本語（表示中）" width="122"></p>

<a href="../README.ja.md"><img src="../docs/images/ui/back-ja.png" alt="READMEに戻る" width="224"></a>

| 項目 | 条件 |
| --- | --- |
| サーバー | youyeetoo BY53 / Intel N150 / 搭載メモリ12 GB / Ubuntu Server 24.04 |
| Java | OpenJDK 25、`-Xms2G -Xmx4G` |
| クライアント | Xiaomi Pad 5 / Snapdragon 860 / RAM 6 GB / 120 Hz |
| クライアントOS | Android 17（カスタムROM：Project Infinity X 4.2） |
| 統合版バージョン | 1.26.66.1 |
| 描画設定 | シンプル・描画距離10チャンク |
| FPS取得方法 | OSのゲームモード内蔵FPSモニター（観測値、平均値ではない） |
| MOD構成 | Fabric API、Lithium、FerriteCore、Geyser、Floodgate、Carpet、PandaOcclusion、BlueMap、GEO |
| ゲーム | Minecraft Java版 26.3、統合版プレイヤー1人 |
| GEO | BEDROCK、自動検出、手動リージョンなし、上限16、内部候補プール128 |
| 条件 | ゾンビ総数2,756、正午固定、詰め込み制限0、プレイヤー位置・視点固定 |
| MSPT | 180秒のウォームアップ後、10秒間隔で6回測定 |
| JFR | `profile` 設定で60秒記録、サーバースレッドの実行サンプルを集計 |

| 指標 | v0.8.0 | v0.9.0-alpha |
| --- | ---: | ---: |
| 平均MSPT | 78.72 ms | 79.33 ms |
| GEO関連実行サンプル | 28 / 5,630 (0.497%) | 26 / 5,640 (0.461%) |
| GEO関連割当サンプル重量 | 1 MiB | 3 MiB |
| 観測FPS | 90 | 90 |
| 密集グループ対象数 / 追跡数 | 2,747 / 16 | 2,747 / 16 |

v0.9.0-alphaのMSPT測定値：79.4、78.4、78.6、78.5、82.5、78.6 ms。

JFRはサンプリングに基づく指標で、CPU使用率や実際の総メモリ割当量ではありません。FPSの観測値は性能保証ではなく、GEO無効時の対照測定もありません。バージョン間の小さな差から性能向上・悪化を断定することはできません。

`Visible` はサーバー側の追跡数です。対象2,747体のうち16体を追跡したため、追跡割合は約0.58%です。全ゾンビがGEOなしで追跡されるという意味ではありません。
