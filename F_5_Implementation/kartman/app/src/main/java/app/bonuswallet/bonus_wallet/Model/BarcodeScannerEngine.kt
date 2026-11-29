package app.bonuswallet.bonus_wallet.Model

import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

/** Represents a nonempty detection, with a missing type for unsupported formats. */
data class BarcodeDetection(val value: String, val type: CodeType?)

/** Converts an ML Kit detection into the scanner's format model. */
internal fun mapBarcodeDetection(value: String?, format: Int): BarcodeDetection? {
    if (value.isNullOrEmpty()) return null
    val type = when (format) {
        Barcode.FORMAT_CODE_128 -> CodeType.CODE128
        Barcode.FORMAT_EAN_13 -> CodeType.EAN13
        Barcode.FORMAT_EAN_8 -> CodeType.EAN8
        Barcode.FORMAT_QR_CODE -> CodeType.QR
        Barcode.FORMAT_CODE_39 -> CodeType.CODE39
        Barcode.FORMAT_UPC_A -> CodeType.UPCA
        Barcode.FORMAT_UPC_E -> CodeType.UPCE
        Barcode.FORMAT_ITF -> CodeType.ITF
        Barcode.FORMAT_CODABAR -> CodeType.CODABAR
        Barcode.FORMAT_PDF417 -> CodeType.PDF417
        Barcode.FORMAT_DATA_MATRIX -> CodeType.DATA_MATRIX
        Barcode.FORMAT_AZTEC -> CodeType.AZTEC
        else -> null
    }
    return BarcodeDetection(value, type)
}

// The bundled ML Kit model works offline and maps native formats into Model values.
/** Wraps the ML Kit barcode client for the camera screen. */
class BarcodeScannerEngine {
    private val client = BarcodeScanning.getClient()
    /** Processes one frame asynchronously and signals when the image can be released. */
    fun process(image: InputImage, frame: (List<BarcodeDetection>) -> Unit, failed: (String) -> Unit,
        completed: () -> Unit) {
        client.process(image).addOnSuccessListener { codes ->
            frame(codes.mapNotNull { mapBarcodeDetection(it.rawValue, it.format) })
        }.addOnFailureListener { failed("cameraError") }.addOnCompleteListener { completed() }
    }
    /** Releases the underlying barcode scanning client. */
    fun close() { client.close() }
}
