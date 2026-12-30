# Codizy

Android coding workspace maintained by [adiilok](https://github.com/adiilok). Includes a local Linux terminal, project editor, Git integration, AI agent selection and browser previews. Phone navigation adapts to cover displays, tablet windows and separating hinges.

[Download the signed Android APK](https://github.com/adiilok/codizy/releases/latest/download/Codizy.apk) · [Releases](https://github.com/adiilok/codizy/releases) · [Privacy](PRIVACY.md)

## Setup

Requires ARM64 Android 9 or later. Install the APK, select an agent and toolchains, then review the downloads. The online installer gets the Linux core and browser engine from the Codizy release. Optional runtimes are listed in `dist/runtime-bundles/manifest.json`. Additional tools and providers may contact their own services. Supply your own AI credentials; none are included. Android package `com.codeair.mhe.adaptive` is retained for upgrade compatibility. App updates use `codizy-update.json` and verify the Android signer.

## Build

Use JDK 17 and Android SDK 36 with ANDROID_HOME configured. Run `./gradlew -Pmh.buildNative=false :app:testOnlineDebugUnitTest :app:assembleOnlineRelease`. The release APK requires signing before installation. The repository includes prebuilt ARM64 native helpers and third-party source directories. To rebuild native code install the NDK and CMake and use `-Pmh.buildNative=true`.

## Attribution

Codizy is an independent derivative of [sunmughan/conzyx](https://github.com/sunmughan/conzyx/tree/1da03e2ed1fa98a25e02957c4129a845b08f4133). The original MIT notices are preserved in [LICENSE](LICENSE). The runtime archives and native helpers originate from [the upstream 3.5.42 release](https://github.com/sunmughan/conzyx/releases/tag/v3.5.42); the browser engine is [Blood Browser 0.1.12](https://github.com/context-dot-dev/blood-browser/releases/tag/v0.1.12). Third-party components retain their own licenses. See `third_party` and `app/src/main/assets/licenses`.
