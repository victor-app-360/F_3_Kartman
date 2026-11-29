package app.bonuswallet.bonus_wallet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.bonuswallet.bonus_wallet.View.KartmanApp

/** Hosts the Compose UI in a single Android activity. */
class MainActivity : ComponentActivity() {
    /** Configures the window and attaches the Kartman composable tree. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { KartmanApp(application as KartmanApplication) }
    }
}
