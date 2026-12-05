# Building from source

<p align="center"><img src="../docs/images/ui/lang-en-active.png" alt="English (current)" width="122">
  <a href="build.ja.md"><img src="../docs/images/ui/lang-ja.png" alt="日本語" width="122"></a></p>

<a href="../README.md"><img src="../docs/images/ui/back-en.png" alt="Back to README" width="224"></a>

Use JDK 25 and the included Gradle Wrapper. From the repository root:

```bash
./gradlew clean build --dependency-verification strict
```

On Windows, use `gradlew.bat` in place of `./gradlew`. Build outputs are written to `build/libs/`; install the main JAR, not the sources JAR.

The build uses dependency locking and verification for external dependencies, with a limited exception for a locally generated Loom Minecraft JAR. A pinned Floodgate API snapshot is used at compile time. Internet access may be required; offline builds and reproducibility across different machines are not guaranteed. Same-environment JAR reproducibility has been confirmed. The GitHub Actions build and reproducibility check also passed.
