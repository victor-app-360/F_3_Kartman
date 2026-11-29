package app.bonuswallet.bonus_wallet.View

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.bonuswallet.bonus_wallet.ViewModel.BrandPickerViewModel

/** Shows searchable brand choices and returns the selected brand ID to the editor. */
@Composable
fun BrandPickerScreen(vm: BrandPickerViewModel, back: () -> Unit, choose: (String) -> Unit) {
    val query by vm.query.collectAsStateWithLifecycle()
    val brands by vm.brands.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    Scaffold(topBar = { PageBar(strings.text("brand"), back) }) { padding ->
        Column(Modifier.padding(padding).imePadding().padding(horizontal = 22.dp)) {
            OutlinedTextField(query, vm::search, label = { Text(strings.text("brandSearch")) },
                singleLine = true, modifier = Modifier.fillMaxWidth())
            LazyColumn {
                item { TextButton(onClick = { choose("custom") }) { Text(strings.text("custom")) } }
                items(brands, key = { it.id }) { brand ->
                    TextButton(onClick = { choose(brand.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text(brand.name, modifier = Modifier.fillMaxWidth().padding(8.dp))
                    }
                }
            }
        }
    }
}
