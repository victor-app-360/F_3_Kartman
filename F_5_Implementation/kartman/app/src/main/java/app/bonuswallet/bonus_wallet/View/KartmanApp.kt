package app.bonuswallet.bonus_wallet.View

import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import app.bonuswallet.bonus_wallet.KartmanApplication
import app.bonuswallet.bonus_wallet.Model.ScanResult
import app.bonuswallet.bonus_wallet.ViewModel.*

// Navigation entries own their ViewModels and provide restorable SavedStateHandles.
/** Obtains a ViewModel scoped to the current owner with access to saved Android state. */
@Composable
inline fun <reified T : ViewModel> screenModel(crossinline create: (SavedStateHandle) -> T): T =
    viewModel(factory = viewModelFactory { initializer { create(createSavedStateHandle()) } })

/** Applies the persisted theme and language and connects the app's navigation destinations. */
@Composable
fun KartmanApp(application: KartmanApplication) {
    val home: HomeViewModel = screenModel { HomeViewModel(application.wallet, application.settings, it) }
    val settings by home.settings.collectAsStateWithLifecycle()
    val colors = if (settings.dark) darkColorScheme(primary = Color(0xff8db4ff),
        background = Color(0xff111522), surface = Color(0xff171d2b))
    else lightColorScheme(primary = Color(0xff0964ff), background = Color(0xfff6f8ff),
        surface = Color(0xfff6f8ff), onSurface = Color(0xff111a42), surfaceContainer = Color(0xffeaf0fc))
    val view = LocalView.current
    SideEffect {
        val window = (view.context as Activity).window
        val controller = WindowCompat.getInsetsController(window, view)
        if (controller.isAppearanceLightStatusBars != !settings.dark) {
            controller.isAppearanceLightStatusBars = !settings.dark
        }
        if (controller.isAppearanceLightNavigationBars != !settings.dark) {
            controller.isAppearanceLightNavigationBars = !settings.dark
        }
    }
    CompositionLocalProvider(LocalStrings provides Strings(settings.language)) {
        MaterialTheme(colorScheme = colors) {
            val nav = rememberNavController()
            NavHost(navController = nav, startDestination = "wallet") {
                composable("wallet") {
                    val preferences: SettingsViewModel = screenModel {
                        SettingsViewModel(application.wallet, application.settings)
                    }
                    HomeScreen(home, preferences, add = { nav.navigate("edit") },
                        open = { nav.navigate("detail/" + android.net.Uri.encode(it)) })
                }
                // Creation has its own route, so any saved ID can be edited.
                composable("edit") { EditorDestination(application, nav, it) }
                composable("edit/{id}") { EditorDestination(application, nav, it) }
                composable("detail/{id}") {
                    val detail: DetailViewModel = screenModel { DetailViewModel(application.wallet, it) }
                    DetailScreen(detail, back = { nav.popBackStack() },
                        edit = { nav.navigate("edit/" + android.net.Uri.encode(detail.id)) })
                }
                composable("brands") {
                    val picker: BrandPickerViewModel = screenModel { BrandPickerViewModel(it) }
                    BrandPickerScreen(picker, back = { nav.popBackStack() }) {
                        nav.previousBackStackEntry?.savedStateHandle?.set("brand", it)
                        nav.popBackStack()
                    }
                }
                composable("scanner") {
                    val scanner: ScannerViewModel = viewModel()
                    ScannerScreen(scanner, back = { nav.popBackStack() }) {
                        nav.previousBackStackEntry?.savedStateHandle?.set("scan", it)
                        nav.popBackStack()
                    }
                }
            }
        }
    }
}

/** Shares editor setup between creation and editing, including results from the brand picker and scanner. */
@Composable
private fun EditorDestination(application: KartmanApplication, nav: NavHostController, entry: NavBackStackEntry) {
    val editor: EditViewModel = screenModel { EditViewModel(application.wallet, it) }
    val scan by entry.savedStateHandle.getStateFlow<ScanResult?>("scan", null).collectAsStateWithLifecycle()
    val brand by entry.savedStateHandle.getStateFlow<String?>("brand", null).collectAsStateWithLifecycle()
    LaunchedEffect(scan) {
        scan?.let {
            editor.scan(it)
            entry.savedStateHandle["scan"] = null
        }
    }
    LaunchedEffect(brand) {
        brand?.let {
            editor.selectBrand(it.takeUnless { it == "custom" })
            entry.savedStateHandle["brand"] = null
        }
    }
    EditScreen(editor, back = { nav.popBackStack() },
        scan = { nav.navigate("scanner") }, brands = { nav.navigate("brands") })
}
