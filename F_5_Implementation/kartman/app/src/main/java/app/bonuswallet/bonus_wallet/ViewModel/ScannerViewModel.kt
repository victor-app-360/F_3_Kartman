package app.bonuswallet.bonus_wallet.ViewModel

import androidx.lifecycle.ViewModel
import app.bonuswallet.bonus_wallet.Model.BarcodeDetection
import app.bonuswallet.bonus_wallet.Model.ScanResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Holds the accepted scan result, feedback key, and requested torch state. */
data class ScannerState(val result: ScanResult? = null, val error: String? = null, val torch: Boolean = false)

// The View binds the native camera to its lifecycle; this class validates results.
/** Validates camera detections and exposes the first usable result to the screen. */
class ScannerViewModel : ViewModel() {
    private val mutableState = MutableStateFlow(ScannerState())
    val state = mutableState.asStateFlow()

    /** Runs the frame validation path for one already typed scan result. */
    fun accept(result: ScanResult) = acceptFrame(listOf(BarcodeDetection(result.value, result.type)))

    /** Checks candidates in order and accepts the first valid code in the frame. */
    fun acceptFrame(detections: List<BarcodeDetection>) {
        if (state.value.result != null) return
        var firstError: String? = null
        for ((value, type) in detections) {
            val error = if (type == null) "unsupported" else type.validate(value)
            if (error == null && type != null) {
                mutableState.value = state.value.copy(result = ScanResult(value, type), error = null)
                return
            }
            if (firstError == null) firstError = error
        }
        if (firstError != null) failed(firstError)
    }

    /** Publishes a scanning error for the screen to display. */
    fun failed(key: String) { mutableState.value = state.value.copy(error = key) }
    /** Flips the requested state of the camera torch. */
    fun toggleTorch() { mutableState.value = state.value.copy(torch = !state.value.torch) }
}
