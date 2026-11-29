package app.bonuswallet.bonus_wallet

import app.bonuswallet.bonus_wallet.Model.CodeType
import app.bonuswallet.bonus_wallet.Model.ScanResult
import app.bonuswallet.bonus_wallet.Model.mapBarcodeDetection
import app.bonuswallet.bonus_wallet.ViewModel.ScannerViewModel
import com.google.mlkit.vision.barcode.common.Barcode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Checks how the scanner handles frames with multiple or unsupported detections. */
class ScannerFrameTest {
    /** Verifies that unsupported or invalid detections do not hide a usable QR code later in the frame. */
    @Test fun choosesFirstValidCodeFromMixedFrame() {
        val scanner = ScannerViewModel()
        scanner.acceptFrame(listOfNotNull(
            mapBarcodeDetection("", Barcode.FORMAT_QR_CODE),
            mapBarcodeDetection("ignored", Barcode.FORMAT_CODE_93),
            mapBarcodeDetection("123", Barcode.FORMAT_EAN_13),
            mapBarcodeDetection("00123", Barcode.FORMAT_QR_CODE),
            mapBarcodeDetection("later", Barcode.FORMAT_CODE_128)
        ))
        assertEquals(ScanResult("00123", CodeType.QR), scanner.state.value.result)
        assertNull(scanner.state.value.error)
    }

    /** Verifies that a frame containing only unsupported codes produces feedback. */
    @Test fun reportsUnsupportedFormatWhenFrameHasNoValidCode() {
        val scanner = ScannerViewModel()
        scanner.acceptFrame(listOfNotNull(mapBarcodeDetection("ignored", Barcode.FORMAT_CODE_93)))
        assertNull(scanner.state.value.result)
        assertEquals("unsupported", scanner.state.value.error)
    }
}
