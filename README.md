# Kartman

[Русский](README.ru.md)

Kartman 1.0.0 is a native Android loyalty-card wallet written in Kotlin and Jetpack Compose with MVVM.

## Features

- Compact plastic-style tiles that open the saved barcode when tapped.
- Manual entry, camera scanning, editing, deletion, notes and number copying.
- A store catalog, bundled logos and custom store names.
- Optional Groceries and Cafes filters. Tap the selected chip again to show all cards.
- Persistent light/dark themes and English/Russian languages, with dark theme and English on first launch.
- Local cards and versioned JSON backups with confirmation before restoration.
- Code 128, EAN-13, EAN-8, QR, Code 39, UPC-A, UPC-E, ITF, Codabar, PDF417, Data Matrix and Aztec.
- Bundled ML Kit recognition without a runtime model download.

## Run and build

Open F_5_Implementation/kartman in Android Studio. Install Android SDK 36 and JDK 17 or 21. The wrapper downloads Gradle 8.14, Android Gradle Plugin 8.11.1 and project dependencies.

From the repository root in PowerShell run

    cd F_5_Implementation/kartman
    .\gradlew.bat :app:assembleDebug
    .\gradlew.bat :app:installDebug

Android 7.0 (API 24) is the minimum supported version. Debug uses app.bonuswallet.bonus_wallet.qa. Release retains app.bonuswallet.bonus_wallet with versionCode 2009.

Build the ARM64 APK with

    .\tools\build-arm64.ps1

The script resolves paths relative to itself and copies the APK to releases/kartman-1.0.0-arm64-v8a.apk. Set JAVA_HOME to your JDK. Set sdk.dir in local.properties or provide ANDROID_HOME.

Release uses the local debug signing key, matching the previous project configuration. Configure your own key for store publication. Updating an installed app requires the same signing certificate.

## Data

The FlutterSharedPreferences DataStore retains the wallet.v1 and kartman.settings.v1 keys. Version-one JSON backups remain compatible with the Flutter app. In-place upgrades require the same application ID and signing certificate. Export a backup before upgrading.

In Settings, save a JSON backup to a file or copy a small backup to the clipboard. To restore, open a JSON file or paste the text. Kartman validates the document and asks for confirmation before replacing the collection. The repository publishes changes after successful persistence.

Data stays on the device. Store points and offers are not downloaded. Dynamic codes may expire.

## Documentation

- [Architecture](D_1_Architecture.md)
- [Testing](D_2_Testing.md)

Preserve F_3_Interface_Design because it contains saved design references. Launcher artwork is in F_5_Implementation/kartman/assets/app-icon. Android resources are in app/src/main/res relative to the application.

## Screen mockups

The editable SVG mockups show the English interface in the default dark theme. The Cards mockup uses sample data. Text, shapes and icons remain editable.

- [Cards](F_3_Interface_Design/kartman-cards.svg)
- [Settings](F_3_Interface_Design/kartman-settings.svg)

## Asset sources

| Asset | Source |
|---|---|
| 5ka | [5ka.ru](https://5ka.ru/favicon.png) |
| magnit | [magnit.ru](https://magnit.ru/apple-touch-icon.png) |
| rendezvous | [Rendez-Vous](https://static.rendez-vous.ru/images/favicon/apple-touch-icon.png) |
| lenta | [lenta.com](https://lenta.com/favicon.ico) |
| letual | [letu.ru](https://www.letu.ru/assets/manifest/apple-touch-icon.png) |
| detmir | [detmir.st](https://go.detmir.st/img/production_2339bb1878755d/2b26a9d949e6d3ea44da296178521269.png) |
| hoff | [hoff.ru](https://hoff.ru/favicon.ico) |
