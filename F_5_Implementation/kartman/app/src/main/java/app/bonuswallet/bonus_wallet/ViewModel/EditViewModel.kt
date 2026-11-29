package app.bonuswallet.bonus_wallet.ViewModel

import androidx.lifecycle.SavedStateHandle
import app.bonuswallet.bonus_wallet.Model.*
import java.io.Serializable
import java.util.UUID

/** Holds the editable values for a new or existing card. */
data class EditState(val name: String = "", val number: String = "", val note: String = "",
    val category: String = categories.first(), val color: Long = cardColors.first(),
    val type: CodeType = CodeType.CODE128, val brandId: String? = null,
    val ready: Boolean = false) : Serializable

/** Restores the draft and coordinates card editing and persistence. */
class EditViewModel(private val wallet: WalletRepository,
    private val saved: SavedStateHandle) : ActionViewModel() {
    val id: String? = saved["id"]
    private val hadDraft = saved.contains("draft")
    // SavedStateHandle restores unfinished input across rotation and process recreation.
    val state = saved.getStateFlow("draft", EditState(ready = id == null))

    init {
        execute {
            if (!wallet.state.value.loaded) wallet.load()
            if (!hadDraft && id != null) {
                val card = wallet.state.value.cards.firstOrNull { it.id == id }
                    ?: throw WalletException("cardMissing")
                saved["draft"] = EditState(card.name, card.number, card.note, card.category,
                    card.color, card.codeType, card.brandId, true)
            }
        }
    }

    /** Applies a change to the draft and saves the updated state for recreation. */
    fun update(transform: (EditState) -> EditState) { saved["draft"] = transform(state.value) }
    /** Updates the draft with the chosen brand and its suggested fields. */
    fun selectBrand(id: String?) {
        val brand = storeBrands.firstOrNull { it.id == id }
        update { it.copy(brandId = brand?.id, name = brand?.name ?: "",
            category = brand?.category ?: it.category) }
    }
    /** Copies the scanned barcode value and format into the draft. */
    fun scan(result: ScanResult) = update { it.copy(number = result.value, type = result.type) }

    /** Builds and saves a card using the current draft and preserves the existing card ID when editing. */
    fun save() = execute(finish = true) {
        val draft = state.value
        if (!draft.ready) throw WalletException("cardMissing")
        if (id != null && wallet.state.value.cards.none { it.id == id }) throw WalletException("cardMissing")
        wallet.save(LoyaltyCard(id ?: UUID.randomUUID().toString(), draft.name.trim(), draft.number,
            draft.category, draft.color, draft.type, draft.note.trim(),
            draft.brandId ?: findBrand(draft.name)?.id))
    }
}
