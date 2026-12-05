# ソースからビルド

<p align="center"><a href="build.md"><img src="../docs/images/ui/lang-en.png" alt="English" width="122"></a>
  <img src="../docs/images/ui/lang-ja-active.png" alt="日本語（表示中）" width="122"></p>

<a href="../README.ja.md"><img src="../docs/images/ui/back-ja.png" alt="READMEに戻る" width="224"></a>

JDK 25と同梱のGradle Wrapperを使用します。リポジトリのルートで実行してください。

```bash
./gradlew clean build --dependency-verification strict
```

Windowsでは `./gradlew` の代わりに `gradlew.bat` を使用します。成果物は `build/libs/` に出力されます。サーバーに導入するのはソースコードJARではなく配布用JARです。

ビルドでは外部依存関係のロック・検証を使用し、Loomがローカル生成するMinecraft JARについては限定的な検証例外を設定しています。コンパイル時にバージョンを固定したFloodgate APIのスナップショットを使用します。インターネット接続が必要な場合があり、オフラインビルドや異なる環境での再現性は保証されません。同一環境でのJAR再現性を確認済みです。GitHub Actionsでもビルドと再現性試験が成功しています。
