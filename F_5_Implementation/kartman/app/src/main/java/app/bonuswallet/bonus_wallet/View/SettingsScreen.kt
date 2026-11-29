package app.bonuswallet.bonus_wallet.View

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.bonuswallet.bonus_wallet.Model.BackupCodec
import app.bonuswallet.bonus_wallet.Model.WalletException
import app.bonuswallet.bonus_wallet.ViewModel.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Leave space for Android's IPC overhead and other clipboard transactions.
private const val CLIPBOARD_LIMIT = 200_000

/** Displays theme, language, and backup controls and connects them to the ViewModel. */
@Composable
fun SettingsScreen(vm: SettingsViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val wallet by vm.walletState.collectAsStateWithLifecycle()
    val action by vm.action.collectAsStateWithLifecycle()
    val count by vm.importCount.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    val context = LocalContext.current.applicationContext
    val host = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var backup by rememberSaveable { mutableStateOf(false) }
    var importing by rememberSaveable { mutableStateOf(false) }
    val raw by vm.input.collectAsStateWithLifecycle()
    ActionFeedback(vm, host)
    val saveFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.backupTo("backupSaved") { json ->
            withContext(Dispatchers.IO) {
                val stream = context.contentResolver.openOutputStream(uri, "wt")
                    ?: throw WalletException("backupFileError")
                stream.bufferedWriter(Charsets.UTF_8).use { it.write(json) }
            }
        }
    }
    val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            importing = true
            vm.prepareFrom {
                withContext(Dispatchers.IO) {
                    val stream = context.contentResolver.openInputStream(uri)
                        ?: throw WalletException("backupFileError")
                    stream.bufferedReader(Charsets.UTF_8).use { reader ->
                        val text = StringBuilder()
                        val buffer = CharArray(8192)
                        while (true) {
                            val length = reader.read(buffer)
                            if (length < 0) break
                            if (text.length + length > BackupCodec.MAX_CHARS) throw WalletException("largeBackup")
                            text.append(buffer, 0, length)
                        }
                        text.toString().removePrefix("\uFEFF")
                    }
                }
            }
        }
    }
    /** Opens the requested Android file picker and reports when no picker can handle the request. */
    fun launchPicker(launch: () -> Unit) {
        try {
            launch()
        } catch (_: android.content.ActivityNotFoundException) {
            scope.launch { host.showSnackbar(strings.text("backupFileError")) }
        }
    }
    Scaffold(snackbarHost = { SnackbarHost(host) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
            Text(strings.text("settings"), style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 28.dp, bottom = 24.dp))
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = { Text(strings.text("dark")) },
                leadingContent = { Icon(Icons.Outlined.DarkMode, contentDescription = null) },
                trailingContent = {
                    Switch(checked = settings.dark, onCheckedChange = vm::setDark, enabled = !action.busy,
                        modifier = Modifier.semantics { contentDescription = strings.text("dark") })
                }
            )
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                headlineContent = { Text(strings.text("language")) },
                leadingContent = { Icon(Icons.Outlined.Language, contentDescription = null) },
                trailingContent = {
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { expanded = true }, enabled = !action.busy) {
                            Text(if (settings.language == "ru") "Русский" else "English")
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            DropdownMenuItem(text = { Text("English") }, onClick = {
                                expanded = false
                                vm.setLanguage("en")
                            })
                            DropdownMenuItem(text = { Text("Русский") }, onClick = {
                                expanded = false
                                vm.setLanguage("ru")
                            })
                        }
                    }
                }
            )
            HorizontalDivider(Modifier.padding(vertical = 12.dp))
            SettingsAction(strings.text("backup"), strings.text("backupHint"), Icons.Outlined.ContentCopy,
                enabled = wallet.loaded && wallet.error == null && !action.busy, onClick = { backup = true })
            SettingsAction(strings.text("restore"), strings.text("restoreHint"), Icons.Outlined.Restore,
                enabled = !action.busy, onClick = { importing = true })
            wallet.error?.let {
                Text(strings.text(it), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = vm::reload) { Text(strings.text("retry")) }
            }
            HorizontalDivider(Modifier.padding(vertical = 12.dp))
            Text(strings.text("privacyTitle"), style = MaterialTheme.typography.titleMedium)
            Text(strings.text("privacy"), modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(strings.text("version"), modifier = Modifier.padding(vertical = 18.dp), style = MaterialTheme.typography.bodySmall)
        }
    }
    if (backup) AlertDialog(onDismissRequest = { backup = false }, title = { Text(strings.text("backup")) },
        text = {
            Column {
                Text(strings.text("backupBody"))
                OutlinedButton(onClick = {
                    backup = false
                    launchPicker { saveFile.launch("kartman-backup.json") }
                }) { Text(strings.text("backupFile")) }
            }
        },
        dismissButton = { TextButton(onClick = { backup = false }) { Text(strings.text("close")) } },
        confirmButton = {
            TextButton(onClick = {
                backup = false
                vm.backupTo("backupCopied") { json ->
                    if (json.length > CLIPBOARD_LIMIT) throw WalletException("backupClipboardLarge")
                    try {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                            ?: throw WalletException("clipboardError")
                        clipboard.setPrimaryClip(ClipData.newPlainText("Kartman backup", json))
                    } catch (_: RuntimeException) {
                        throw WalletException("clipboardError")
                    }
                }
            }) { Text(strings.text("copyJson")) }
        })
    if (importing && count == null) AlertDialog(onDismissRequest = { if (!action.busy) importing = false },
        title = { Text(strings.text("restore")) }, text = {
            Column {
                OutlinedTextField(value = raw, onValueChange = vm::editInput, enabled = !action.busy,
                    label = { Text("JSON") }, modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp))
                action.error?.let { Text(strings.text(it), color = MaterialTheme.colorScheme.error) }
                OutlinedButton(onClick = {
                    launchPicker { openFile.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }
                }, enabled = !action.busy) { Text(strings.text("openBackupFile")) }
            }
        }, dismissButton = { TextButton(onClick = { importing = false }, enabled = !action.busy) {
            Text(strings.text("cancel"))
        } }, confirmButton = { TextButton(onClick = { vm.prepare(raw) }, enabled = !action.busy) {
            Text(strings.text("validate"))
        } })
    count?.let { number ->
        val cancel: () -> Unit = {
            if (!vm.action.value.busy) {
                vm.cancelRestore()
                importing = false
            }
        }
        AlertDialog(
            onDismissRequest = cancel,
            properties = DialogProperties(dismissOnBackPress = !action.busy, dismissOnClickOutside = !action.busy),
            title = { Text(strings.text("restoreTitle")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(strings.text("restoreBody", number, wallet.cards.size))
                    if (action.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    action.error?.let { Text(strings.text(it), color = MaterialTheme.colorScheme.error) }
                }
            },
            dismissButton = {
                TextButton(onClick = cancel, enabled = !action.busy) { Text(strings.text("cancel")) }
            },
            confirmButton = {
                TextButton(onClick = { importing = false; vm.restore() }, enabled = !action.busy) {
                    Text(strings.text("confirmRestore"))
                }
            }
        )
    }
}

/** Draws a settings action with an icon, explanatory text, and a navigation arrow. */
@Composable
private fun SettingsAction(title: String, subtitle: String, icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            headlineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else .38f),
            supportingColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else .38f)
        )
    )
}
