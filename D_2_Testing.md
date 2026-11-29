# Testing

Run commands from F_5_Implementation/kartman with the JDK and Android SDK configured.

    .\gradlew.bat :app:testDebugUnitTest :app:lintDebug
    .\gradlew.bat :app:compileDebugAndroidTestKotlin
    .\gradlew.bat :app:connectedDebugAndroidTest

WalletTest covers barcode formats, legacy Flutter backup compatibility, storage and write failures. ViewModelTest covers the editor, restore preparation and scanner state. BackupWorkflowTest covers confirmed writes and retrying export after failure. ScannerFrameTest covers selecting a usable code from a mixed frame.

AppTest covers creating, editing and deleting a card, activity recreation, opening the scanner, cancelling and confirming a JSON restore, and editing an imported card with ID new. It also checks the dark default and the selected light theme and Russian language after activity recreation. The debug package uses the .qa suffix.

Gradle reports are in app/build/reports/tests, app/build/reports/androidTests and app/build/reports/lint-results-debug.html. Build the release APK with tools/build-arm64.ps1.

Use a physical phone to check camera permission acceptance and refusal, multiple code formats, flashlight, background/foreground transitions, brightness restoration, checkout hardware and an in-place upgrade from a backed-up Flutter installation.

On 2026-11-29, all 30 JVM unit tests passed and the current Android instrumentation test compiled. The latest Android Lint report, dated 2026-11-28, lists zero errors and 21 warnings. The successful Compose emulator run on 2026-11-22 used the previous scenario. The current scenario still needs a device run.
