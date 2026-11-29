package app.bonuswallet.bonus_wallet.View

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.bonuswallet.bonus_wallet.ViewModel.DetailViewModel
import kotlinx.coroutines.launch

/** Shows the selected card's code and provides actions for copying, editing, and deleting it. */
@Composable
fun DetailScreen(vm: DetailViewModel, back: () -> Unit, edit: () -> Unit) {
    val wallet by vm.walletState.collectAsStateWithLifecycle()
    val action by vm.action.collectAsStateWithLifecycle()
    val brightness by vm.brightness.collectAsStateWithLifecycle()
    val card = wallet.cards.firstOrNull { it.id == vm.id }
    val strings = LocalStrings.current
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }
    val host = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    ActionFeedback(vm, host)
    LaunchedEffect(action.finished) { if (action.finished) back() }
    if (card != null) CodeBrightness(brightness)
    Scaffold(topBar = {
        PageBar(card?.name ?: strings.text("cardMissing"), back) {
            IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, strings.text("edit")) }
            DropdownMenu(menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text(strings.text("edit")) }, onClick = { menu = false; edit() })
                DropdownMenuItem(text = { Text(strings.text("deleteCard")) },
                    onClick = { menu = false; deleting = true }, enabled = !action.busy)
            }
        }
    }, snackbarHost = { SnackbarHost(host) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)) {
            if (card == null) Text(strings.text(wallet.error ?: "cardMissing"))
            else {
                CodePanel(card)
                Text(strings.text("checkout"))
                Text(strings.text("brightness"))
                Slider(value = brightness, onValueChange = vm::setBrightness, valueRange = .1f..1f)
                FilledTonalButton(onClick = {
                    (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
                        .setPrimaryClip(ClipData.newPlainText("Kartman", card.number))
                    scope.launch { host.showSnackbar(strings.text("copied")) }
                }, modifier = Modifier.fillMaxWidth()) { Text(strings.text("copy")) }
                if (card.note.isNotBlank()) Text(card.note)
            }
        }
    }
    if (deleting && card != null) ConfirmDialog(strings.text("deleteTitle", card.name),
        strings.text("deleteBody"), strings.text("delete"), cancel = { deleting = false },
        accept = { deleting = false; vm.delete() })
}

// Window brightness is a View adapter. Lifecycle disposal restores the prior value.
/** Applies the selected window brightness while the detail screen is active and restores the prior value on exit. */
@Composable
private fun CodeBrightness(value: Float) {
    val activity = LocalContext.current as Activity
    val owner = LocalLifecycleOwner.current
    val latest by rememberUpdatedState(value)
    DisposableEffect(activity, owner) {
        val window = activity.window
        val original = window.attributes.screenBrightness
        /** Updates the window only when the requested brightness differs from its current value. */
        fun set(value: Float) {
            if (window.attributes.screenBrightness != value) {
                window.attributes = window.attributes.apply { screenBrightness = value }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> set(latest)
                Lifecycle.Event.ON_PAUSE -> set(original)
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) set(latest)
        onDispose { owner.lifecycle.removeObserver(observer); set(original) }
    }
    SideEffect {
        if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) &&
            activity.window.attributes.screenBrightness != value) {
            activity.window.attributes = activity.window.attributes.apply { screenBrightness = value }
        }
    }
}
