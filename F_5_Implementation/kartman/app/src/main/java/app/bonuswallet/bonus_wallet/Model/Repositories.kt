package app.bonuswallet.bonus_wallet.Model

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/** Describes the current cards and the result of loading the wallet. */
data class WalletState(val cards: List<LoyaltyCard> = emptyList(),
    val loaded: Boolean = false, val error: String? = null)

// ViewModels depend on contracts; only application composition selects storage.
/** Defines the operations required by screens that read or change the wallet. */
interface WalletRepository {
    val state: StateFlow<WalletState>
    /** Loads the saved wallet into observable state. */
    suspend fun load()
    /** Adds a new card or updates an existing one. */
    suspend fun save(card: LoyaltyCard)
    /** Removes the card with the specified ID. */
    suspend fun remove(id: String)
    /** Replaces the wallet contents with a previously validated backup. */
    suspend fun restore(backup: PreparedBackup)
    /** Parses a JSON backup off the main thread before restoring it. */
    suspend fun restore(raw: String) = restore(withContext(Dispatchers.Default) { PreparedBackup.parse(raw) })
}

/** Provides observable settings and operations that persist changes. */
interface SettingsRepository {
    val settings: StateFlow<AppSettings>
    /** Reads the stored appearance and language preferences. */
    suspend fun loadSettings()
    /** Persists the supplied settings and retains fields omitted by the caller. */
    suspend fun update(dark: Boolean? = null, language: String? = null)
}

/** Abstracts the storage of keyed text documents. */
interface DocumentStorage {
    /** Reads a stored document, returning null when the key is absent. */
    suspend fun read(key: String): String?
    /** Replaces the document stored under the supplied key. */
    suspend fun write(key: String, value: String)
}
