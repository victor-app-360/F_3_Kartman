package app.bonuswallet.bonus_wallet

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import app.bonuswallet.bonus_wallet.Model.*
import app.bonuswallet.bonus_wallet.ViewModel.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Assert.*
import org.junit.Test

/** Checks state transitions and commands in the screen ViewModels. */
@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {
    /** Restores the normal Main dispatcher after the test. */
    @Before fun mainDispatcher() { Dispatchers.setMain(StandardTestDispatcher()) }
    @After fun resetDispatcher() { Dispatchers.resetMain() }

    /** Checks that saving a new card persists the draft and signals completion. */
    @Test fun editorSavesDraftAndSignalsCompletion() = runTest {
        val wallet = LocalWalletRepository(MemoryStorage())
        val handle = SavedStateHandle()
        val vm = EditViewModel(wallet, handle)
        vm.action.first { !it.busy }
        vm.update { it.copy(name = "A store", number = "00123") }
        vm.save()
        vm.action.first { !it.busy }
        assertTrue(vm.action.value.finished)
        assertEquals("00123", wallet.state.value.cards.single().number)
        assertEquals("A store", handle.get<EditState>("draft")?.name)
        vm.viewModelScope.cancel()
    }
    /** Checks that invalid input shows an error and keeps the editor open. */
    @Test fun validationFailureKeepsEditorOpen() = runTest {
        val vm = EditViewModel(LocalWalletRepository(MemoryStorage()), SavedStateHandle())
        vm.action.first { !it.busy }
        vm.save()
        vm.action.first { !it.busy }
        assertFalse(vm.action.value.finished)
        assertEquals("requiredName", vm.action.value.error)
        vm.viewModelScope.cancel()
    }
    /** Checks that an imported card with ID new can be edited without creating a duplicate. */
    @Test fun importedCardWithNewAsIdCanBeEdited() = runTest {
        val wallet = LocalWalletRepository(MemoryStorage())
        wallet.restore(flutterBackup.replace("flutter-card", "new"))
        val vm = EditViewModel(wallet, SavedStateHandle(mapOf("id" to "new")))
        vm.action.first { !it.busy }
        assertEquals("Пятёрочка", vm.state.value.name)
        vm.update { it.copy(note = "Updated") }
        vm.save()
        vm.action.first { !it.busy }
        val card = wallet.state.value.cards.single()
        assertEquals("new", card.id)
        assertEquals("Updated", card.note)
        vm.viewModelScope.cancel()
    }
    /** Checks that a restored ViewModel retains the previously saved draft. */
    @Test fun existingDraftSurvivesViewModelRecreation() = runTest {
        val wallet = LocalWalletRepository(MemoryStorage())
        val draft = EditState(name = "Unsaved draft", number = "00123", ready = true)
        val vm = EditViewModel(wallet, SavedStateHandle(mapOf("draft" to draft)))
        vm.action.first { !it.busy }
        assertEquals(draft, vm.state.value)
        vm.viewModelScope.cancel()
    }
    /** Checks that invalid input leaves cards untouched and that validated input can be restored. */
    @Test fun restoreNeedsPreparationAndPreservesCardsOnInvalidInput() = runTest {
        val storage = MemoryStorage()
        val wallet = LocalWalletRepository(storage)
        val vm = SettingsViewModel(wallet, LocalSettingsRepository(storage))
        vm.prepare("broken")
        vm.action.first { !it.busy }
        assertNull(vm.importCount.value)
        vm.prepare(flutterBackup)
        vm.action.first { !it.busy }
        assertEquals(1, vm.importCount.value)
        assertTrue(wallet.state.value.cards.isEmpty())
        vm.restore()
        vm.action.first { !it.busy }
        assertEquals("flutter-card", wallet.state.value.cards.single().id)
        assertNull(vm.importCount.value)
        vm.viewModelScope.cancel()
    }
    /** Checks that only the first accepted scan result is retained. */
    @Test fun scannerAcceptsOnlyFirstValidResult() {
        val vm = ScannerViewModel()
        vm.accept(ScanResult("bad", CodeType.EAN13))
        assertNull(vm.state.value.result)
        vm.accept(ScanResult("00123", CodeType.CODE128))
        vm.accept(ScanResult("different", CodeType.QR))
        assertEquals("00123", vm.state.value.result?.value)
    }

}
