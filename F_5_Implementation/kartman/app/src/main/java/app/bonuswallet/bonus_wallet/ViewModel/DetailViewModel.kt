package app.bonuswallet.bonus_wallet.ViewModel

import androidx.lifecycle.SavedStateHandle
import app.bonuswallet.bonus_wallet.Model.*

/** Exposes the selected card's wallet state and controls brightness and deletion actions. */
class DetailViewModel(private val wallet: WalletRepository,
    private val saved: SavedStateHandle) : ActionViewModel() {
    val id: String = checkNotNull(saved["id"])
    val walletState = wallet.state
    val brightness = saved.getStateFlow("brightness", 1f)
    init { execute { if (!wallet.state.value.loaded) wallet.load() } }
    /** Stores a brightness preference within the range supported by the screen. */
    fun setBrightness(value: Float) { saved["brightness"] = value.coerceIn(.1f, 1f) }
    /** Deletes the selected card and signals that the detail screen can close. */
    fun delete() = execute(finish = true) { wallet.remove(id) }
}
