package app.bonuswallet.bonus_wallet.View

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.bonuswallet.bonus_wallet.Model.*
import app.bonuswallet.bonus_wallet.ViewModel.EditViewModel

/** Displays the card draft and sends form edits, scans, and save requests to the editor workflow. */
@Composable
fun EditScreen(vm: EditViewModel, back: () -> Unit, scan: () -> Unit, brands: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val action by vm.action.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    val host = remember { SnackbarHostState() }
    ActionFeedback(vm, host)
    LaunchedEffect(action.finished) { if (action.finished) back() }
    val enabled = state.ready && !action.busy
    val brand = findBrand(state.name, state.brandId)
    Scaffold(topBar = { PageBar(strings.text(if (vm.id == null) "add" else "edit"), back) },
        snackbarHost = { SnackbarHost(host) }) { padding ->
        Column(Modifier.padding(padding).imePadding().fillMaxSize().verticalScroll(rememberScrollState())
            .padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(strings.text("scanIntro"))
            FilledTonalButton(onClick = scan, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.QrCodeScanner, null)
                Spacer(Modifier.width(8.dp)); Text(strings.text("scan"))
            }
            OutlinedButton(onClick = brands, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Text(brand?.name ?: strings.text("brand"))
            }
            OutlinedTextField(value = state.name, onValueChange = { value -> vm.update { it.copy(name = value) } },
                enabled = enabled, label = { Text(strings.text("name")) }, singleLine = true,
                supportingText = { Text("${state.name.length}/60") }, modifier = Modifier.fillMaxWidth())
            ChoiceField(strings.text("category"), state.category, categories, enabled,
                display = { strings.text(it) }, choose = { value -> vm.update { it.copy(category = value) } })
            ChoiceField(strings.text("type"), state.type, CodeType.entries, enabled,
                display = { it.label }, choose = { value -> vm.update { it.copy(type = value) } })
            OutlinedTextField(value = state.number, onValueChange = { value -> vm.update { it.copy(number = value) } },
                enabled = enabled, label = { Text(strings.text("number")) },
                supportingText = { Text(strings.text("leadingZeros")) }, modifier = Modifier.fillMaxWidth())
            if (brand != null) Text(strings.text("branded"), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else {
                Text(strings.text("color"))
                // Two rows keep every color reachable on narrow screens.
                cardColors.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { color ->
                            Box(Modifier.size(46.dp).background(Color(color), RoundedCornerShape(14.dp))
                                .border(if (state.color == color) 3.dp else 0.dp, MaterialTheme.colorScheme.primary,
                                    RoundedCornerShape(14.dp))
                                .semantics { contentDescription = strings.text("color") + " " + (cardColors.indexOf(color) + 1) }
                                .clickable(enabled = enabled) { vm.update { it.copy(color = color) } },
                                contentAlignment = Alignment.Center) {
                                if (state.color == color) Icon(Icons.Default.Check, null, tint = Color.Black)
                            }
                        }
                    }
                }
            }
            OutlinedTextField(value = state.note, onValueChange = { value -> vm.update { it.copy(note = value) } },
                enabled = enabled, label = { Text(strings.text("note")) }, minLines = 2, maxLines = 4,
                supportingText = { Text("${state.note.length}/1000") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = vm::save, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Text(strings.text(if (action.busy) "saving" else "save"))
            }
        }
    }
}
