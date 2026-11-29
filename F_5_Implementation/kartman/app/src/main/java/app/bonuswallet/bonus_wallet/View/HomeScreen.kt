package app.bonuswallet.bonus_wallet.View

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.bonuswallet.bonus_wallet.ViewModel.*

/** Shows the card collection or settings according to the selected bottom tab. */
@Composable
fun HomeScreen(vm: HomeViewModel, preferences: SettingsViewModel, add: () -> Unit, open: (String) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val host = remember { SnackbarHostState() }
    ActionFeedback(vm, host)
    Scaffold(snackbarHost = { SnackbarHost(host) }, bottomBar = {
        NavigationBar {
            NavigationBarItem(selected = tab == 0, onClick = { tab = 0 },
                icon = { Icon(Icons.Default.CreditCard, null) }, label = { Text(strings.text("cards")) })
            NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                icon = { Icon(Icons.Default.Settings, null) }, label = { Text(strings.text("settings")) })
        }
    }, floatingActionButton = {
        if (tab == 0) FloatingActionButton(onClick = add) { Icon(Icons.Default.Add, strings.text("add")) }
    }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (tab == 1) SettingsScreen(preferences)
            else Column(Modifier.widthIn(max = 850.dp).fillMaxWidth().padding(horizontal = 22.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("Kartman", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    Text(state.total.toString(), fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("card-count"))
                }
                Text(strings.text("intro"), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 14.dp)) {
                    listOf("Продукты", "Кофе").forEach { category ->
                        FilterChip(selected = state.category == category, onClick = { vm.selectCategory(category) },
                            label = { Text(strings.text(category)) })
                    }
                }
                if (!state.loaded) CircularProgressIndicator()
                state.error?.let { error ->
                    Text(strings.text(error), color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = vm::reload) { Text(strings.text("retry")) }
                }
                if (state.loaded && state.cards.isEmpty()) {
                    Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(strings.text("empty"), style = MaterialTheme.typography.titleLarge)
                        Text(strings.text(if (state.category == null) "emptyHint" else "filterHint"),
                            modifier = Modifier.padding(top = 12.dp))
                    }
                }
                // Text scaling can reduce the grid to two columns for readable labels.
                BoxWithConstraints {
                    val columns = if (LocalDensity.current.fontScale > 1.3f || maxWidth < 300.dp) 2
                        else if (maxWidth > 650.dp) 5 else 3
                    LazyVerticalGrid(columns = GridCells.Fixed(columns),
                        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(20.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)) {
                        items(state.cards, key = { it.id }) { card -> CardTile(card) { open(card.id) } }
                    }
                }
            }
        }
    }
}
