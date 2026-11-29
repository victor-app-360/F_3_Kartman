package app.bonuswallet.bonus_wallet.Model

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject

/** Maintains the wallet's observable state and serializes writes to local storage. */
class LocalWalletRepository(private val storage: DocumentStorage) : WalletRepository {
    private val mutableState = MutableStateFlow(WalletState())
    override val state = mutableState.asStateFlow()
    private val mutex = Mutex()

    /** Reloads the wallet on the IO dispatcher while holding the repository lock. */
    override suspend fun load() = withContext(Dispatchers.IO) { mutex.withLock { read() } }

    /** Reads and validates the stored wallet or publishes a load error. */
    private suspend fun read() {
        try {
            val raw = storage.read("wallet.v1")
            mutableState.value = WalletState(raw?.let(BackupCodec::decode) ?: emptyList(), true)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            mutableState.value = mutableState.value.copy(loaded = true, error = "loadError")
        }
    }

    // Compute and persist the next collection under one lock to prevent lost updates.
    /** Writes an updated snapshot under the lock before publishing it to screens. */
    private suspend fun change(recovery: Boolean = false, transform: (List<LoyaltyCard>) -> List<LoyaltyCard>) {
        withContext(Dispatchers.IO) { mutex.withLock {
            if (!state.value.loaded) read()
            if (state.value.error != null && !recovery) throw WalletException("storageBlocked")
            val next = transform(state.value.cards).toList()
            if (next.size > 2000) throw WalletException("manyCards")
            storage.write("wallet.v1", BackupCodec.encode(next))
            // Publish only after successful persistence, preserving data on write failure.
            mutableState.value = WalletState(next, true)
        } }
    }

    /** Validates and adds or updates a card, rejecting duplicate store and number pairs. */
    override suspend fun save(card: LoyaltyCard) {
        card.validate()?.let { throw WalletException(it) }
        change { cards ->
            if (cards.any { it.id != card.id && it.number == card.number && it.name.equals(card.name, true) }) {
                throw WalletException("duplicateCard")
            }
            if (cards.any { it.id == card.id }) cards.map { if (it.id == card.id) card else it }
            else cards + card
        }
    }
    /** Persists a wallet snapshot with the given card removed. */
    override suspend fun remove(id: String) = change { cards -> cards.filterNot { it.id == id } }
    /** Commits a prepared backup and allows recovery after a load failure. */
    override suspend fun restore(backup: PreparedBackup) = change(recovery = true) { backup.cards }
}

/** Loads and persists the user's appearance and language choices. */
class LocalSettingsRepository(private val storage: DocumentStorage) : SettingsRepository {
    private val mutableSettings = MutableStateFlow(AppSettings())
    override val settings = mutableSettings.asStateFlow()
    private val mutex = Mutex()
    private var loaded = false

    /** Loads settings while excluding concurrent writes. */
    override suspend fun loadSettings() = mutex.withLock { read() }

    /** Reads saved preferences and applies defaults to unavailable settings. */
    private suspend fun read() {
        try {
            storage.read("kartman.settings.v1")?.let { raw ->
                val json = JSONObject(raw)
                mutableSettings.value = AppSettings(json.optBoolean("dark", AppSettings().dark),
                    if (json.optString("language") == "ru") "ru" else "en")
            }
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (_: Exception) { mutableSettings.value = AppSettings() }
        loaded = true
    }

    /** Persists changed preferences before publishing them to the UI. */
    override suspend fun update(dark: Boolean?, language: String?) = mutex.withLock {
        if (!loaded) read()
        if (language != null && language !in listOf("en", "ru")) throw WalletException("invalidLanguage")
        val next = settings.value.copy(dark = dark ?: settings.value.dark,
            language = language ?: settings.value.language)
        storage.write("kartman.settings.v1", JSONObject()
            .put("dark", next.dark).put("language", next.language).toString())
        mutableSettings.value = next
    }
}
