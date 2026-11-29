# Architecture

Kartman uses MVVM with explicit constructor injection. The single Android module keeps the three layers visible for learning.

## Source layout

Paths are relative to `F_5_Implementation/kartman`.

    app/src/main/java/app/bonuswallet/bonus_wallet/
        Model/       Card data, barcode rules, repositories and native storage
        View/        Compose screens, navigation, theme, strings and camera preview
        ViewModel/   Observable screen state and user commands
        KartmanApplication.kt
        MainActivity.kt

## Kotlin file index

### Application startup

- [KartmanApplication.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/KartmanApplication.kt) — Creates shared repositories and their storage.
- [MainActivity.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/MainActivity.kt) — Configures the Android window and starts Compose.

### Model

- [BackupCodec.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/BackupCodec.kt) — Reads, validates and writes version-one JSON backups.
- [BarcodeScannerEngine.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/BarcodeScannerEngine.kt) — Maps ML Kit frame detections to app barcode formats.
- [Card.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/Card.kt) — Defines cards, settings and scan results, and validates and renders barcodes.
- [LegacyBarcodeEncoding.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/LegacyBarcodeEncoding.kt) — Encodes legacy UPC-E, ITF and Code 39 values.
- [LocalRepositories.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/LocalRepositories.kt) — Implements loading and saving cards and settings locally.
- [PreferencesStorage.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/PreferencesStorage.kt) — Reads and writes keyed text documents through DataStore.
- [Repositories.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/Repositories.kt) — Defines repository and storage contracts and observable wallet state.
- [StoreBrand.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/StoreBrand.kt) — Defines the brand catalog and finds brands by ID, name or alias.

### View

- [BrandPickerScreen.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/BrandPickerScreen.kt) — Displays searchable store choices and returns the selected brand.
- [Components.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/Components.kt) — Provides shared toolbar, dialog, card tile and barcode components.
- [DetailScreen.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/DetailScreen.kt) — Displays a card's code, brightness control and card actions.
- [EditScreen.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/EditScreen.kt) — Displays the form for adding or editing a card.
- [HomeScreen.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/HomeScreen.kt) — Displays the wallet, category filters and bottom tabs.
- [KartmanApp.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/KartmanApp.kt) — Applies the theme and language and connects navigation destinations to ViewModels.
- [ScannerScreen.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/ScannerScreen.kt) — Requests camera permission and binds the preview and frame analysis to the screen lifecycle.
- [SettingsScreen.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/SettingsScreen.kt) — Displays appearance controls and handles backup dialogs, file pickers and the clipboard.
- [Strings.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/Strings.kt) — Resolves English and Russian display text from translation keys.

### ViewModel

- [ActionViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/ActionViewModel.kt) — Runs asynchronous commands and exposes progress and feedback.
- [BrandPickerViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/BrandPickerViewModel.kt) — Stores the search query and filters the brand catalog.
- [DetailViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/DetailViewModel.kt) — Exposes wallet state for the selected card and handles brightness and deletion.
- [EditViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/EditViewModel.kt) — Retains the draft, applies brand and scan results, and saves the card.
- [HomeViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/HomeViewModel.kt) — Derives the visible cards and total count from wallet and filter state.
- [ScannerViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/ScannerViewModel.kt) — Chooses the first valid result in a frame and exposes torch and error state.
- [SettingsViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/SettingsViewModel.kt) — Coordinates theme and language updates and prepares, exports and restores backups.

### JVM tests

- [BackupWorkflowTest.kt](F_5_Implementation/kartman/app/src/test/java/app/bonuswallet/bonus_wallet/BackupWorkflowTest.kt) — Checks confirmed restoration and retrying export after a clipboard failure.
- [ScannerFrameTest.kt](F_5_Implementation/kartman/app/src/test/java/app/bonuswallet/bonus_wallet/ScannerFrameTest.kt) — Checks that mixed frames yield the first usable barcode.
- [ViewModelTest.kt](F_5_Implementation/kartman/app/src/test/java/app/bonuswallet/bonus_wallet/ViewModelTest.kt) — Checks editor, backup and scanner state transitions.
- [WalletTest.kt](F_5_Implementation/kartman/app/src/test/java/app/bonuswallet/bonus_wallet/WalletTest.kt) — Checks barcode formats, backup compatibility and repository persistence.

### Android test

- [AppTest.kt](F_5_Implementation/kartman/app/src/androidTest/java/app/bonuswallet/bonus_wallet/AppTest.kt) — Exercises card, backup and settings workflows in the Compose UI.

## Responsibilities

Model contains immutable card values, the store catalog, barcode validation, the version-one JSON codec, repository contracts and implementations. PreferencesStorage uses Android DataStore. BarcodeScannerEngine maps each frame's ML Kit results to BarcodeDetection candidates.

ViewModel exposes StateFlow and accepts commands. ActionViewModel centralizes loading, success and error state. HomeViewModel derives the filtered collection. EditViewModel owns the editable draft and validates before saving. DetailViewModel exposes the current wallet and selected brightness. SettingsViewModel coordinates preferences and backup preparation. ScannerViewModel validates the candidates and emits the first valid ScanResult. BrandPickerViewModel searches the catalog.

View collects flows with collectAsStateWithLifecycle. Compose renders state and sends events to its ViewModel. The View handles navigation, dialogs, the clipboard, Android's JSON document pickers, window brightness and the lifecycle-bound camera preview. The Settings screen uses Compose Material 3 components. Native adapters bridge Android APIs while card decisions stay in Model and ViewModel.

KartmanApplication constructs shared repositories. MainActivity starts Compose. The activity owns HomeViewModel. The wallet navigation entry owns SettingsViewModel. Other screen ViewModels are scoped to their own navigation entries. SavedStateHandle retains editor input across recreation. Large pasted backups stay in SettingsViewModel to avoid exceeding saved-state Bundle limits.

## Example save flow

EditScreen sends input to EditViewModel. Save constructs a LoyaltyCard and calls WalletRepository.save. LocalWalletRepository validates the card, acquires its mutex, derives a new collection and writes JSON. It publishes the new WalletState after persistence. The editor receives completion and navigates back.

## Backup restoration

SettingsViewModel reads pasted JSON or JSON supplied by the Android document picker and validates it on a background dispatcher. PreparedBackup holds the validated collection. The dialog shows the card count and asks for confirmation. Once confirmed, the repository persists that snapshot while the UI disables cancellation during the write.

## Consistency and compatibility

Wallet and settings writes are serialized. Failed writes preserve the published value. A failed card load blocks ordinary writes until validated recovery. JSON version 1, stable Russian category IDs and both DataStore keys match the previous Flutter app. Theme and language are separate from card backups.

English comments explain ownership and dependencies throughout the Kotlin source. F_3_Interface_Design is preserved.

## References

- [Compose state](https://developer.android.com/develop/ui/compose/state)
- [Compose compiler plugin](https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler)
- [CameraX analysis](https://developer.android.com/media/camera/camerax/analyze)
- [Bundled ML Kit barcode scanning](https://developers.google.com/ml-kit/vision/barcode-scanning/android)
