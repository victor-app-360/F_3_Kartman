package app.bonuswallet.bonus_wallet.Model

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

// Flutter SharedPreferencesAsync used this exact DataStore name and unprefixed keys.
private val Context.kartmanStore by preferencesDataStore(name = "FlutterSharedPreferences")

/** Stores the wallet and settings documents in Android DataStore under their existing keys. */
class PreferencesStorage(context: Context) : DocumentStorage {
    private val store = context.applicationContext.kartmanStore
    /** Reads the current string value at the requested key. */
    override suspend fun read(key: String): String? = store.data.first()[stringPreferencesKey(key)]
    /** Writes a string value in a DataStore transaction. */
    override suspend fun write(key: String, value: String) {
        store.edit { it[stringPreferencesKey(key)] = value }
    }
}
