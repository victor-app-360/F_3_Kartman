package app.bonuswallet.bonus_wallet.Model

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import java.io.Serializable

// Stored category IDs and colors retain compatibility with Flutter JSON backups.
val categories = listOf("Продукты", "Кофе", "Аптеки", "Спорт", "Дом", "Другое")
val cardColors = listOf(0xffd9f3b2, 0xff88552f, 0xfff03e46, 0xffe4f2ff,
    0xff0964ff, 0xffffd852, 0xffdbceff, 0xffd0f3ea)

/** Connects each supported barcode format to its stored name and encoder. */
enum class CodeType(val wireName: String, val label: String, val format: BarcodeFormat) {
    CODE128("code128", "Code 128", BarcodeFormat.CODE_128),
    EAN13("ean13", "EAN-13", BarcodeFormat.EAN_13),
    EAN8("ean8", "EAN-8", BarcodeFormat.EAN_8),
    QR("qr", "QR", BarcodeFormat.QR_CODE),
    CODE39("code39", "Code 39", BarcodeFormat.CODE_39),
    UPCA("upca", "UPC-A", BarcodeFormat.UPC_A),
    UPCE("upce", "UPC-E", BarcodeFormat.UPC_E),
    ITF("itf", "ITF", BarcodeFormat.ITF),
    CODABAR("codabar", "Codabar", BarcodeFormat.CODABAR),
    PDF417("pdf417", "PDF417", BarcodeFormat.PDF_417),
    DATA_MATRIX("dataMatrix", "Data Matrix", BarcodeFormat.DATA_MATRIX),
    AZTEC("aztec", "Aztec", BarcodeFormat.AZTEC);

    val square get() = this in listOf(QR, DATA_MATRIX, AZTEC)

    // Validation and rendering share an encoder, so accepted codes can be displayed.
    /** Renders a code as a matrix of modules, adapting legacy formats when necessary. */
    fun encode(value: String, width: Int = 960, height: Int = 360): BitMatrix {
        val renderValue = if (this == UPCE) upceForEncoding(value) else value
        val writer = longCodeWriter(this, renderValue) ?: MultiFormatWriter()
        val hints = mapOf(EncodeHintType.MARGIN to 12, EncodeHintType.CHARACTER_SET to "UTF-8")
        return writer.encode(renderValue, format, width, height, hints)
    }

    /** Checks the value against the format and returns a localized error key on failure. */
    fun validate(value: String): String? {
        if (value.isBlank()) return "requiredCode"
        if (value.length > 2000) return "longCode"
        val length = when (this) { EAN13 -> 13; EAN8 -> 8; UPCA -> 12; else -> null }
        if (length != null && (value.length != length || value.any { it !in '0'..'9' })) {
            return "codeLength"
        }
        if (length != null && mod10CheckDigit(value.dropLast(1)) != value.last()) {
            return "checksum"
        }
        if (this == UPCE && (value.length !in upceLengths || value.any { it !in '0'..'9' })) {
            return "codeLength"
        }
        if (this == CODE128 && value.any { it.code > 127 }) return "asciiCode"
        return try {
            // Linear validation only needs one row of modules, even for very long codes.
            when (this) {
                QR, PDF417, DATA_MATRIX, AZTEC -> encode(value)
                else -> encode(value, width = 0, height = 1)
            }
            null
        } catch (_: Exception) {
            "invalidCode"
        }
    }
}

// Numbers remain strings to preserve leading zeroes and non-numeric QR contents.
/** Represents a saved loyalty card, including the original barcode text and presentation settings. */
data class LoyaltyCard(
    val id: String, val name: String, val number: String,
    val category: String = categories.first(), val color: Long = cardColors.first(),
    val codeType: CodeType = CodeType.CODE128, val note: String = "",
    val brandId: String? = null
) : Serializable {
    /** Checks that the card can be stored and that its barcode can be rendered. */
    fun validate(): String? = when {
        id.isBlank() -> "invalidCard"
        name.isBlank() -> "requiredName"
        name.length > 60 -> "longName"
        category !in categories || color !in cardColors -> "invalidCard"
        note.length > 1000 -> "longNote"
        else -> codeType.validate(number)
    }
}

/** Stores the selected theme and language, with dark mode and English as defaults. */
data class AppSettings(val dark: Boolean = true, val language: String = "en")
/** Carries the decoded value and barcode format back to the editor. */
data class ScanResult(val value: String, val type: CodeType) : Serializable

// Errors carry stable keys. The View chooses their English or Russian wording.
/** Reports an operation failure using a key the UI can translate. */
class WalletException(val key: String) : Exception(key)
