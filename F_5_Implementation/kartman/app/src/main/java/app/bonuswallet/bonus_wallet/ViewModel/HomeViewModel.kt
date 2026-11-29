package app.bonuswallet.bonus_wallet.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import app.bonuswallet.bonus_wallet.Model.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Describes the cards and category filter shown by the wallet screen. */
data class HomeState(val cards: List<LoyaltyCard> = emptyList(), val total: Int = 0,
    val category: String? = null, val loaded: Boolean = false, val error: String? = null)

/** Combines wallet contents and the selected category into the home screen state. */
class HomeViewModel(private val wallet: WalletRepository,
    settingsRepository: SettingsRepository, private val saved: SavedStateHandle) : ActionViewModel() {
    val settings = settingsRepository.settings
    private val category = saved.getStateFlow<String?>("category", null)
    val state = combine(wallet.state, category) { walletState, selected ->
        HomeState(walletState.cards.filter { selected == null || it.category == selected },
            walletState.cards.size, selected, walletState.loaded, walletState.error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeState())

    init { execute { settingsRepository.loadSettings(); wallet.load() } }

    // Tapping the active chip restores the full collection, including other categories.
    /** Selects a category or clears the filter if the same category is tapped again. */
    fun selectCategory(value: String) { saved["category"] = if (category.value == value) null else value }
    /** Retries loading the wallet from storage. */
    fun reload() = execute { wallet.load() }
}
