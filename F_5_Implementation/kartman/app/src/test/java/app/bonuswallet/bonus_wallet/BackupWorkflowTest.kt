package app.bonuswallet.bonus_wallet

import androidx.lifecycle.viewModelScope
import app.bonuswallet.bonus_wallet.Model.BackupCodec
import app.bonuswallet.bonus_wallet.Model.LocalSettingsRepository
import app.bonuswallet.bonus_wallet.Model.LocalWalletRepository
import app.bonuswallet.bonus_wallet.Model.PreparedBackup
import app.bonuswallet.bonus_wallet.Model.WalletException
import app.bonuswallet.bonus_wallet.Model.WalletRepository
import app.bonuswallet.bonus_wallet.ViewModel.SettingsViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Exercises backup preparation, confirmation, and export error recovery. */
@OptIn(ExperimentalCoroutinesApi::class)
class BackupWorkflowTest {
    /** Restores the normal Main dispatcher after the test. */
    @Before fun useTestDispatcher() { Dispatchers.setMain(StandardTestDispatcher()) }
    @After fun resetDispatcher() { Dispatchers.resetMain() }

    /** Checks that confirmation holds the prepared snapshot while the write is in progress. */
    @Test fun confirmationKeepsItsSnapshotUntilWriteCompletes() = runTest {
        val storage = MemoryStorage()
        val wallet = LocalWalletRepository(storage)
        val started = CompletableDeferred<Unit>()
        val proceed = CompletableDeferred<Unit>()
        val slowWallet = object : WalletRepository by wallet {
            /** Pauses restoration so the test can inspect the state before the write finishes. */
            override suspend fun restore(backup: PreparedBackup) {
                started.complete(Unit)
                proceed.await()
                wallet.restore(backup)
            }
        }
        val vm = SettingsViewModel(slowWallet, LocalSettingsRepository(storage))
        vm.prepareFrom { flutterBackup }
        vm.action.first { !it.busy }
        assertEquals(1, vm.importCount.value)

        vm.restore()
        started.await()
        vm.cancelRestore()
        assertTrue(vm.action.value.busy)
        assertEquals(1, vm.importCount.value)
        assertTrue(wallet.state.value.cards.isEmpty())

        proceed.complete(Unit)
        vm.action.first { !it.busy }
        assertNull(vm.importCount.value)
        assertEquals("flutter-card", wallet.state.value.cards.single().id)
        vm.viewModelScope.cancel()
    }

    /** Checks that an export failure leaves the backup available for a file export retry. */
    @Test fun failedClipboardWriteCanBeRetriedAsFile() = runTest {
        val storage = MemoryStorage()
        val wallet = LocalWalletRepository(storage)
        wallet.restore(flutterBackup)
        val vm = SettingsViewModel(wallet, LocalSettingsRepository(storage))

        vm.backupTo("backupCopied") { throw WalletException("backupClipboardLarge") }
        vm.action.first { !it.busy }
        assertEquals("backupClipboardLarge", vm.action.value.error)

        var written: String? = null
        vm.backupTo("backupSaved") { written = it }
        vm.action.first { !it.busy }
        assertEquals("backupSaved", vm.action.value.message)
        assertEquals(wallet.state.value.cards, BackupCodec.decode(checkNotNull(written)))
        vm.viewModelScope.cancel()
    }
}
