package app.bonuswallet.bonus_wallet.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.bonuswallet.bonus_wallet.Model.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Filters the brand catalog using a search query retained in saved state. */
class BrandPickerViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val query = saved.getStateFlow("query", "")
    val brands = query.map { input ->
        val normalized = normalizedBrandName(input)
        storeBrands.filter { brand -> (brand.aliases + brand.name).any {
            normalizedBrandName(it).contains(normalized)
        } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), storeBrands)
    /** Updates the search query and triggers a new filtered result. */
    fun search(value: String) { saved["query"] = value }
}
