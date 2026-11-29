package app.bonuswallet.bonus_wallet.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.bonuswallet.bonus_wallet.Model.WalletException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Describes whether an operation is running and how the UI should report its outcome. */
data class ActionState(val busy: Boolean = false, val error: String? = null,
    val message: String? = null, val finished: Boolean = false)

// Shared command handling exposes state without requiring a Context or a composable.
/** Centralizes command execution and feedback for screens that modify data. */
abstract class ActionViewModel : ViewModel() {
    protected val actionState = MutableStateFlow(ActionState())
    val action = actionState.asStateFlow()

    /** Launches a command once and publishes its busy, success, or failure state. */
    protected fun execute(message: String? = null, finish: Boolean = false, block: suspend () -> Unit) {
        if (actionState.value.busy) return
        actionState.value = ActionState(busy = true)
        viewModelScope.launch {
            try {
                block()
                actionState.value = ActionState(message = message, finished = finish)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (failure: Exception) {
                actionState.value = ActionState(error = (failure as? WalletException)?.key ?: "actionError")
            }
        }
    }
    /** Clears the feedback message after the screen has displayed it. */
    fun clearFeedback() {
        actionState.value = actionState.value.copy(error = null, message = null)
    }
}
