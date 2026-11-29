# Kartman

[English](README.md)

Kartman 1.0.0 — нативный Android-кошелёк бонусных карт на Kotlin и Jetpack Compose с архитектурой MVVM.

## Возможности

- Плитки в виде пластиковых карт, открывающие штрихкод по нажатию.
- Ручной ввод, сканирование камерой, редактирование, удаление, заметки и копирование номера.
- Каталог магазинов, фирменные логотипы и свои названия карт.
- Фильтры «Продукты» и «Кафе». Повторное нажатие снимает фильтр.
- Сохраняемые светлая/тёмная тема и английский/русский язык. При первом запуске включена тёмная тема и выбран английский.
- Локальные карты и резервные копии JSON с подтверждением восстановления.
- Code 128, EAN-13, EAN-8, QR, Code 39, UPC-A, UPC-E, ITF, Codabar, PDF417, Data Matrix и Aztec.
- Распознавание через встроенную модель ML Kit работает без загрузки модели при запуске.

## Запуск и сборка

Откройте F_5_Implementation/kartman в Android Studio. Установите Android SDK 36 и JDK 17 или 21. Gradle Wrapper скачает Gradle 8.14, Android Gradle Plugin 8.11.1 и зависимости проекта.

Из корня репозитория в PowerShell выполните

    cd F_5_Implementation/kartman
    .\gradlew.bat :app:assembleDebug
    .\gradlew.bat :app:installDebug

Android 7.0 (API 24) — минимальная поддерживаемая версия. Debug устанавливается с идентификатором app.bonuswallet.bonus_wallet.qa. Release использует исходный app.bonuswallet.bonus_wallet и versionCode 2009.

Для ARM64 выполните

    .\tools\build-arm64.ps1

APK появится в releases/kartman-1.0.0-arm64-v8a.apk. Скрипт определяет пути относительно своего расположения. Для запуска Gradle задайте JAVA_HOME на установленный JDK. SDK задаётся в local.properties через sdk.dir или переменной ANDROID_HOME.

Release подписывается локальным debug-ключом, как и предыдущая сборка проекта. Для публикации настройте собственный ключ. Обновление установленного приложения требует той же подписи.

## Данные

DataStore FlutterSharedPreferences хранит JSON под прежними ключами wallet.v1 и kartman.settings.v1. Формат резервных копий version 1 совместим с Flutter-версией. Обновление с сохранением данных требует установки поверх приложения с тем же идентификатором и подписью. Перед обновлением сохраните резервную копию.

В настройках сохраните резервную копию JSON в файл или скопируйте небольшую копию в буфер обмена. Для восстановления откройте JSON-файл или вставьте текст. Kartman проверит документ и попросит подтвердить замену коллекции. Карты публикуются в интерфейсе после успешного сохранения.

Приложение хранит данные локально. Баллы и акции магазинов не загружаются. Динамические коды могут истекать.

## Документация

- [Архитектура](D_1_Architecture.ru.md)
- [Тестирование](D_2_Testing.ru.md)

F_3_Interface_Design содержит сохранённые примеры дизайна. Сохраняйте эту папку. Исходник иконки находится в F_5_Implementation/kartman/assets/app-icon. Ресурсы Android находятся в app/src/main/res относительно приложения.

## Макеты экранов

Редактируемые SVG показывают английский интерфейс в тёмной теме по умолчанию. В макете «Карты» использованы демонстрационные данные. Текст, формы и иконки можно редактировать как векторные элементы.

- [Карты](F_3_Interface_Design/kartman-cards.svg)
- [Настройки](F_3_Interface_Design/kartman-settings.svg)

## Источники изображений

| Значок | Источник |
|---|---|
| 5ka | [5ka.ru](https://5ka.ru/favicon.png) |
| magnit | [magnit.ru](https://magnit.ru/apple-touch-icon.png) |
| rendezvous | [Rendez-Vous](https://static.rendez-vous.ru/images/favicon/apple-touch-icon.png) |
| lenta | [lenta.com](https://lenta.com/favicon.ico) |
| letual | [letu.ru](https://www.letu.ru/assets/manifest/apple-touch-icon.png) |
| detmir | [detmir.st](https://go.detmir.st/img/production_2339bb1878755d/2b26a9d949e6d3ea44da296178521269.png) |
| hoff | [hoff.ru](https://hoff.ru/favicon.ico) |
