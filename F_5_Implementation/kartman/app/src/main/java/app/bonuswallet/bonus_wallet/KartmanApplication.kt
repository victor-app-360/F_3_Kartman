package app.bonuswallet.bonus_wallet

import android.app.Application
import app.bonuswallet.bonus_wallet.Model.*

// The composition root constructs shared Model services once for the process.
/** Owns the shared repositories for the lifetime of the application. */
class KartmanApplication : Application() {
    lateinit var wallet: WalletRepository
        private set
    lateinit var settings: SettingsRepository
        private set
    /** Creates the storage and repositories before any screen requests them. */
    override fun onCreate() {
        super.onCreate()
        val storage = PreferencesStorage(this)
        wallet = LocalWalletRepository(storage)
        settings = LocalSettingsRepository(storage)
    }
}
