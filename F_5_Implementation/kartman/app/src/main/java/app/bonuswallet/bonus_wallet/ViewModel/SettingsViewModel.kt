package app.bonuswallet.bonus_wallet.ViewModel

import app.bonuswallet.bonus_wallet.Model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Coordinates persisted preferences and the backup workflow for the settings screen. */
class SettingsViewModel(private val wallet: WalletRepository,
    private val preferences: SettingsRepository) : ActionViewModel() {
    val settings = preferences.settings
    val walletState = wallet.state
    private val staged = MutableStateFlow<Int?>(null)
    val importCount = staged.asStateFlow()
    private var pending: PreparedBackup? = null
    private val mutableInput = MutableStateFlow("")
    val input = mutableInput.asStateFlow()
    // Large backups stay in the ViewModel rather than an Android saved-state Bundle.
    /** Stores the text currently entered in the restore dialog. */
    fun editInput(value: String) { mutableInput.value = value }

    /** Persists the selected light or dark appearance. */
    fun setDark(value: Boolean) = execute { preferences.update(dark = value) }
    /** Persists the selected language. */
    fun setLanguage(value: String) = execute { preferences.update(language = value) }
    /** Encodes the current wallet and sends the JSON to the selected output. */
    fun backupTo(message: String, deliver: suspend (String) -> Unit) = execute(message = message) {
        if (wallet.state.value.error != null) throw WalletException("storageBlocked")
        val cards = wallet.state.value.cards
        val json = withContext(Dispatchers.Default) { BackupCodec.encode(cards) }
        deliver(json)
    }
    /** Stages a restore from JSON entered in the settings screen. */
    fun prepare(raw: String) = prepareFrom { raw }

    /** Reads and validates backup input before exposing its card count for confirmation. */
    fun prepareFrom(read: suspend () -> String) = execute {
        pending = null
        staged.value = null
        val backup = withContext(Dispatchers.Default) { PreparedBackup.parse(read()) }
        pending = backup
        staged.value = backup.count
    }
    /** Discards a staged restore while no command is running. */
    fun cancelRestore() {
        if (!action.value.busy) clearRestore()
    }

    /** Clears the staged backup and hides the confirmation state. */
    private fun clearRestore() {
        pending = null
        staged.value = null
    }

    // The View requests confirmation before calling this destructive command.
    /** Commits the validated backup after confirmation and clears it after success. */
    fun restore() = execute(message = "restored") {
        wallet.restore(pending ?: throw WalletException("invalidBackup"))
        clearRestore()
    }
    /** Retries loading the wallet from storage. */
    fun reload() = execute { wallet.load() }
}
