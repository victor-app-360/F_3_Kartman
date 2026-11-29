# Архитектура

Kartman использует MVVM и явную передачу зависимостей через конструкторы. Один Android-модуль сохраняет наглядность трёх блоков для изучения.

## Расположение исходников

Пути указаны относительно `F_5_Implementation/kartman`.

    app/src/main/java/app/bonuswallet/bonus_wallet/
        Model/       Данные карт, правила штрихкодов, репозитории и локальное хранилище
        View/        Экраны Compose, навигация, тема, переводы и предпросмотр камеры
        ViewModel/   Наблюдаемое состояние экранов и пользовательские действия
        KartmanApplication.kt
        MainActivity.kt

## Файлы Kotlin

### Запуск приложения

- [KartmanApplication.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/KartmanApplication.kt) — Создаёт общие репозитории и их хранилище.
- [MainActivity.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/MainActivity.kt) — Настраивает окно Android и запускает Compose.

### Model

- [BackupCodec.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/BackupCodec.kt) — Читает, проверяет и записывает резервные копии JSON версии 1.
- [BarcodeScannerEngine.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/BarcodeScannerEngine.kt) — Преобразует результаты ML Kit по каждому кадру в форматы приложения.
- [Card.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/Card.kt) — Описывает карты, настройки и результаты сканирования, проверяет и строит штрихкоды.
- [LegacyBarcodeEncoding.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/LegacyBarcodeEncoding.kt) — Кодирует старые значения UPC-E, ITF и Code 39.
- [LocalRepositories.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/LocalRepositories.kt) — Реализует чтение и запись карт и настроек в локальном хранилище.
- [PreferencesStorage.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/PreferencesStorage.kt) — Читает и записывает текстовые документы по ключу через DataStore.
- [Repositories.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/Repositories.kt) — Описывает контракты репозиториев и хранилища, а также наблюдаемое состояние кошелька.
- [StoreBrand.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/Model/StoreBrand.kt) — Содержит каталог брендов и ищет их по ID, названию или псевдониму.

### View

- [BrandPickerScreen.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/BrandPickerScreen.kt) — Показывает список магазинов с поиском и возвращает выбранный бренд.
- [Components.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/Components.kt) — Содержит общие компоненты панели, диалогов, плиток карт и штрихкодов.
- [DetailScreen.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/DetailScreen.kt) — Показывает код карты, управление яркостью и действия с картой.
- [EditScreen.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/EditScreen.kt) — Показывает форму добавления и редактирования карты.
- [HomeScreen.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/HomeScreen.kt) — Показывает кошелёк, фильтры по категориям и нижние вкладки.
- [KartmanApp.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/KartmanApp.kt) — Применяет тему и язык и связывает маршруты с ViewModel.
- [ScannerScreen.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/ScannerScreen.kt) — Запрашивает доступ к камере и привязывает предпросмотр и анализ кадров к жизненному циклу экрана.
- [SettingsScreen.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/SettingsScreen.kt) — Показывает настройки оформления и управляет диалогами копирования, выбором файлов и буфером обмена.
- [Strings.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/View/Strings.kt) — Возвращает английский или русский текст по ключу перевода.

### ViewModel

- [ActionViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/ActionViewModel.kt) — Запускает асинхронные команды и сообщает об их выполнении и результате.
- [BrandPickerViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/BrandPickerViewModel.kt) — Хранит поисковый запрос и фильтрует каталог брендов.
- [DetailViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/DetailViewModel.kt) — Предоставляет состояние кошелька для выбранной карты и обрабатывает яркость и удаление.
- [EditViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/EditViewModel.kt) — Хранит черновик, подставляет бренд и результат сканирования, сохраняет карту.
- [HomeViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/HomeViewModel.kt) — Вычисляет видимые карты и их общее количество по состоянию кошелька и фильтра.
- [ScannerViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/ScannerViewModel.kt) — Выбирает первый валидный код в кадре и передаёт состояние фонарика и ошибки.
- [SettingsViewModel.kt](F_5_Implementation/kartman/app/src/main/java/app/bonuswallet/bonus_wallet/ViewModel/SettingsViewModel.kt) — Координирует смену темы и языка, подготовку, экспорт и восстановление копий.

### Модульные тесты JVM

- [BackupWorkflowTest.kt](F_5_Implementation/kartman/app/src/test/java/app/bonuswallet/bonus_wallet/BackupWorkflowTest.kt) — Проверяет подтверждённое восстановление и повторный экспорт после ошибки буфера обмена.
- [ScannerFrameTest.kt](F_5_Implementation/kartman/app/src/test/java/app/bonuswallet/bonus_wallet/ScannerFrameTest.kt) — Проверяет выбор первого пригодного штрихкода из нескольких результатов кадра.
- [ViewModelTest.kt](F_5_Implementation/kartman/app/src/test/java/app/bonuswallet/bonus_wallet/ViewModelTest.kt) — Проверяет переходы состояния редактора, восстановления и сканера.
- [WalletTest.kt](F_5_Implementation/kartman/app/src/test/java/app/bonuswallet/bonus_wallet/WalletTest.kt) — Проверяет форматы штрихкодов, совместимость копий и сохранение данных.

### Тест Android

- [AppTest.kt](F_5_Implementation/kartman/app/src/androidTest/java/app/bonuswallet/bonus_wallet/AppTest.kt) — Проверяет сценарии работы с картами, копиями и настройками в интерфейсе Compose.

## Обязанности

Model содержит неизменяемые карты, каталог магазинов, правила штрихкодов, JSON-кодек версии 1, контракты и реализации репозиториев. PreferencesStorage использует Android DataStore. BarcodeScannerEngine преобразует распознанные за кадр коды ML Kit в список BarcodeDetection.

ViewModel предоставляет StateFlow и команды. ActionViewModel обрабатывает состояния загрузки, результата и ошибки. HomeViewModel вычисляет отфильтрованные карты. EditViewModel хранит черновик и проверяет данные перед сохранением. DetailViewModel предоставляет состояние кошелька и выбранную яркость. SettingsViewModel управляет настройками и подготовкой копии. ScannerViewModel проверяет кандидатов из кадра и возвращает первый корректный ScanResult. BrandPickerViewModel выполняет поиск по каталогу.

View собирает потоки через collectAsStateWithLifecycle. Compose показывает состояние и передаёт действия ViewModel. Навигация, диалоги, буфер обмена, системный выбор файла JSON, яркость окна и предпросмотр камеры относятся к View. Экран настроек использует компоненты Compose Material 3. Решения о данных карт принимаются в Model и ViewModel.

KartmanApplication создаёт общие репозитории. MainActivity запускает Compose. HomeViewModel принадлежит Activity. SettingsViewModel принадлежит записи кошелька, остальные ViewModel создаются в своих записях навигации. SavedStateHandle восстанавливает ввод редактора при пересоздании. Большие вставленные копии остаются в SettingsViewModel, чтобы не переполнить Bundle сохранённого состояния.

## Пример сохранения

EditScreen передаёт ввод в EditViewModel. Команда сохранения создаёт LoyaltyCard и вызывает WalletRepository.save. LocalWalletRepository проверяет карту, захватывает mutex, вычисляет новую коллекцию и записывает JSON. После успешной записи публикуется WalletState. Редактор получает признак завершения и возвращается назад.

## Восстановление копии

SettingsViewModel читает JSON из поля ввода или через системный выбор файла и проверяет его в фоновом потоке. После проверки PreparedBackup хранит готовый снимок коллекции. Диалог показывает число карт и просит подтвердить замену. При подтверждении репозиторий записывает готовый снимок, а экран блокирует отмену на время записи.

## Целостность и совместимость

Записи карт и настроек сериализованы. Ошибка записи сохраняет опубликованное состояние. Ошибка чтения карт блокирует обычные изменения до восстановления из проверенной копии. JSON версии 1, русские идентификаторы категорий и ключи DataStore совместимы с Flutter-версией. Язык и тема хранятся отдельно от копий карт.

Комментарии в Kotlin написаны на английском и поясняют связи и владение ресурсами. Папка F_3_Interface_Design сохраняется.

## Источники

- [Состояние Compose](https://developer.android.com/develop/ui/compose/state)
- [Компилятор Compose](https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler)
- [Анализ кадров CameraX](https://developer.android.com/media/camera/camerax/analyze)
- [Распознавание ML Kit](https://developers.google.com/ml-kit/vision/barcode-scanning/android)
