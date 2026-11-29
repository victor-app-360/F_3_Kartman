package app.bonuswallet.bonus_wallet.View

import androidx.compose.runtime.compositionLocalOf
import java.util.Locale

// Translation belongs to the View; persisted category IDs never depend on language.
/** Resolves user-facing labels in the selected language. */
class Strings(val language: String = "en") {
    /** Looks up a translation and substitutes any supplied format arguments. */
    fun text(key: String, vararg args: Any): String {
        val entry = labels[key]
        val value = if (language == "ru") entry?.second else entry?.first
        return if (args.isEmpty()) value ?: key else String.format(Locale.ROOT, value ?: key, *args)
    }
}
val LocalStrings = compositionLocalOf { Strings() }

private val labels = mapOf(
    "cards" to ("Cards" to "Карты"), "settings" to ("Settings" to "Настройки"),
    "intro" to ("Your loyalty card wallet. No sign-up, ads or internet required." to "Ваш кошелёк бонусных карт. Без регистрации, рекламы и обязательного интернета."),
    "Продукты" to ("Groceries" to "Продукты"), "Кофе" to ("Cafes" to "Кафе"),
    "Аптеки" to ("Pharmacies" to "Аптеки"), "Спорт" to ("Sports" to "Спорт"),
    "Дом" to ("Home" to "Дом"), "Другое" to ("Other" to "Другое"),
    "add" to ("Add card" to "Добавить карту"), "edit" to ("Edit card" to "Изменить карту"),
    "delete" to ("Delete" to "Удалить"), "deleteCard" to ("Delete card" to "Удалить карту"),
    "deleteTitle" to ("Delete “%s”?" to "Удалить «%s»?"),
    "deleteBody" to ("This card will be removed from this device." to "Карта будет удалена с этого устройства."),
    "cancel" to ("Cancel" to "Отмена"), "close" to ("Close" to "Закрыть"),
    "back" to ("Back" to "Назад"), "save" to ("Save card" to "Сохранить карту"),
    "saving" to ("Saving…" to "Сохраняем…"), "name" to ("Store name" to "Название магазина"),
    "number" to ("Number / code content" to "Номер / содержимое кода"),
    "leadingZeros" to ("Keep all digits, including leading zeros." to "Сохраните все цифры, включая начальные нули."),
    "category" to ("Category" to "Категория"), "type" to ("Code type" to "Тип кода"),
    "note" to ("Note" to "Заметка"), "color" to ("Card colour" to "Цвет карты"),
    "brand" to ("Choose a store" to "Выберите магазин"), "custom" to ("Other store" to "Другой магазин"),
    "brandSearch" to ("Search stores" to "Поиск магазина"),
    "branded" to ("Using this store’s brand design" to "Используется фирменное оформление магазина"),
    "scan" to ("Scan barcode" to "Сканировать штрихкод"),
    "scanHint" to ("Point the camera at the card’s barcode or QR code" to "Наведите камеру на штрихкод или QR-код карты"),
    "scanIntro" to ("Scan the code, then enter the store name." to "Сканируем код, название магазина вы укажете сами."),
    "manual" to ("Enter manually" to "Ввести вручную"), "torch" to ("Flashlight" to "Фонарик"),
    "cameraError" to ("Camera unavailable. Allow camera access in Android settings, or enter the card manually." to "Камера недоступна. Разрешите доступ в настройках Android или введите карту вручную."),
    "permission" to ("Allow camera access" to "Разрешить доступ к камере"),
    "unsupported" to ("This code format is not supported. Try manual entry." to "Этот формат не поддерживается. Попробуйте ручной ввод."),
    "torchError" to ("Flashlight unavailable" to "Фонарик недоступен"),
    "empty" to ("No cards here yet" to "Карт пока нет"),
    "emptyHint" to ("Add a card by scanning its code or entering the number." to "Добавьте карту: отсканируйте код или введите номер вручную."),
    "filterHint" to ("Tap the selected category again to see all cards." to "Нажмите выбранную категорию ещё раз, чтобы увидеть все карты."),
    "checkout" to ("Show this code at checkout" to "Покажите штрихкод на кассе"),
    "brightness" to ("Screen brightness" to "Яркость экрана"),
    "copy" to ("Copy number" to "Скопировать номер"), "copied" to ("Number copied" to "Номер скопирован"),
    "dark" to ("Dark theme" to "Тёмная тема"), "language" to ("Language" to "Язык"),
    "backup" to ("Create backup" to "Создать резервную копию"),
    "backupHint" to ("Save or copy your cards as JSON" to "Сохранить или скопировать данные в формате JSON"),
    "backupBody" to ("The JSON contains your card numbers. Save it to a file, or copy it to the clipboard." to "JSON содержит номера карт. Сохраните его в файл или скопируйте в буфер обмена."),
    "copyJson" to ("Copy JSON" to "Скопировать JSON"),
    "backupCopied" to ("JSON copied. Save it in a separate file." to "JSON скопирован. Сохраните его в отдельном файле."),
    "backupFile" to ("Save JSON file" to "Сохранить JSON в файл"),
    "openBackupFile" to ("Open JSON file" to "Открыть JSON-файл"),
    "backupSaved" to ("Backup saved" to "Резервная копия сохранена"),
    "backupFileError" to ("Could not access the backup file." to "Не удалось открыть файл резервной копии."),
    "backupClipboardLarge" to ("This backup is too large to copy. Save it to a file." to "Копия слишком большая для буфера обмена. Сохраните её в файл."),
    "clipboardError" to ("Could not copy the backup. Save it to a file." to "Не удалось скопировать резервную копию. Сохраните её в файл."),
    "restore" to ("Restore from backup" to "Восстановить из копии"),
    "restoreHint" to ("Open a JSON file or paste JSON" to "Открыть JSON-файл или вставить JSON"),
    "validate" to ("Validate and continue" to "Проверить и продолжить"),
    "restoreTitle" to ("Restore cards?" to "Восстановить карты?"),
    "restoreBody" to ("Cards in backup: %d. Your current collection (%d) will be replaced. Back it up first if needed." to "В копии: %d. Текущая коллекция (%d) будет заменена. При необходимости сначала сохраните её резервную копию."),
    "confirmRestore" to ("Restore" to "Восстановить"), "restored" to ("Cards restored" to "Карты восстановлены"),
    "retry" to ("Retry loading" to "Повторить загрузку"),
    "privacyTitle" to ("Data and privacy" to "Данные и приватность"),
    "privacy" to ("Cards are stored locally. The camera only reads codes. No card numbers are sent to a server. Uninstalling or clearing app data may delete the collection. Save backups separately. This storage is not an encrypted vault. Store points and offers are not downloaded. Dynamic codes may expire." to "Карты хранятся локально. Камера используется для распознавания кодов. Номера карт не отправляются на сервер. Удаление приложения или очистка данных может удалить коллекцию. Сохраняйте резервные копии отдельно. Хранилище не является зашифрованным сейфом. Баллы и акции не загружаются. Срок действия динамических кодов может истечь."),
    "version" to ("Version 1.0.0 · Kartman" to "Версия 1.0.0 · Kartman"),
    "requiredName" to ("Enter a store name" to "Укажите название магазина"),
    "longName" to ("Maximum 60 characters" to "Максимум 60 символов"),
    "requiredCode" to ("Enter the card number or code content" to "Введите номер или содержимое кода"),
    "longCode" to ("Maximum 2000 characters" to "Максимум 2000 символов"),
    "longNote" to ("The note is too long (maximum 1000 characters)" to "Заметка слишком длинная (максимум 1000 символов)"),
    "codeLength" to ("Check the number of digits for the selected code format, including the check digit." to "Проверьте количество цифр для выбранного формата, включая контрольную цифру."),
    "checksum" to ("Invalid check digit" to "Неверная контрольная цифра"),
    "asciiCode" to ("Code 128 supports ASCII only. Choose QR for other text." to "Code 128 поддерживает только ASCII. Для другого текста выберите QR."),
    "invalidCode" to ("This code cannot be encoded in the selected format." to "Код не подходит для выбранного формата."),
    "invalidCard" to ("Invalid card in backup" to "Некорректная карта в резервной копии"),
    "invalidBackup" to ("Could not read the backup. Check that the JSON is complete." to "Не удалось прочитать копию. Проверьте, что JSON скопирован полностью."),
    "largeBackup" to ("The backup is too large" to "Копия слишком большая"),
    "manyCards" to ("Maximum 2000 cards" to "Максимум 2000 карт"),
    "backupVersion" to ("Unknown backup version" to "Неизвестная версия копии"),
    "duplicateIds" to ("Duplicate card IDs" to "Повторяющиеся идентификаторы карт"),
    "duplicateCard" to ("This store card has already been added" to "Такая карта магазина уже добавлена"),
    "loadError" to ("Could not load your cards. Saved data has been preserved. Retry or restore a backup." to "Не удалось прочитать карты. Данные сохранены. Повторите загрузку или восстановите резервную копию."),
    "storageBlocked" to ("Restore your card storage in Settings first" to "Сначала восстановите хранилище в настройках"),
    "actionError" to ("Could not complete the action. Check free space and try again." to "Не удалось выполнить действие. Проверьте свободное место и попробуйте ещё раз."),
    "cardMissing" to ("Card not found" to "Карта не найдена"),
    "invalidLanguage" to ("Unsupported language" to "Неподдерживаемый язык")
)
