package app.bonuswallet.bonus_wallet.View

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.bonuswallet.bonus_wallet.Model.*
import app.bonuswallet.bonus_wallet.R
import app.bonuswallet.bonus_wallet.ViewModel.ActionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Provides a standard screen title, back button, and optional toolbar actions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageBar(title: String, back: () -> Unit, actions: @Composable RowScope.() -> Unit = {}) {
    val strings = LocalStrings.current
    TopAppBar(title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = { IconButton(onClick = back) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, strings.text("back"))
        } }, actions = actions)
}

/** Displays command feedback in the snackbar and acknowledges it afterward. */
@Composable
fun ActionFeedback(vm: ActionViewModel, host: SnackbarHostState) {
    val action by vm.action.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    LaunchedEffect(action.error, action.message) {
        val key = action.error ?: action.message
        if (key != null) { host.showSnackbar(strings.text(key)); vm.clearFeedback() }
    }
}

/** Prompts for confirmation before invoking the requested action. */
@Composable
fun ConfirmDialog(title: String, message: String, confirm: String, cancel: () -> Unit, accept: () -> Unit) {
    val strings = LocalStrings.current
    AlertDialog(onDismissRequest = cancel, title = { Text(title) }, text = { Text(message) },
        dismissButton = { TextButton(onClick = cancel) { Text(strings.text("cancel")) } },
        confirmButton = { TextButton(onClick = accept) { Text(confirm) } })
}

/** Shows a labeled field that lets the user select an option from a menu. */
@Composable
fun <T> ChoiceField(label: String, value: T, options: List<T>, enabled: Boolean = true,
    display: (T) -> String, choose: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
            Text(label + " · " + display(value), modifier = Modifier.padding(6.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { item -> DropdownMenuItem(text = { Text(display(item)) },
                onClick = { expanded = false; choose(item) }) }
        }
    }
}

/** Displays a brand logo when available and falls back to the store name. */
@Composable
fun BrandLabel(brand: StoreBrand?, name: String, foreground: Color) {
    val logo = when (brand?.id) {
        "5ka" -> R.drawable.brand_5ka
        "magnit" -> R.drawable.brand_magnit
        "rendezvous" -> R.drawable.brand_rendezvous
        "lenta" -> R.drawable.brand_lenta
        "letual" -> R.drawable.brand_letual
        "detmir" -> R.drawable.brand_detmir
        "hoff" -> R.drawable.brand_hoff
        else -> 0
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        if (logo != 0) Image(painterResource(logo), null, Modifier.size(23.dp)
            .background(Color.White, RoundedCornerShape(4.dp)).padding(2.dp))
        Text(brand?.name ?: name, color = foreground, fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

// The miniature face preserves plastic-card proportions and only reveals trailing digits.
/** Draws a wallet card tile and opens that card when tapped. */
@Composable
fun CardTile(card: LoyaltyCard, open: () -> Unit) {
    val brand = findBrand(card.name, card.brandId)
    val background = Color(brand?.color ?: card.color)
    val foreground = if (background.luminance() < .45f) Color.White else Color(0xff111a42)
    Column(Modifier.clickable(onClick = open), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(color = background, shape = RoundedCornerShape(10.dp),
            shadowElevation = 3.dp, modifier = Modifier.fillMaxWidth().aspectRatio(1.586f)) {
            Box(Modifier.background(Brush.linearGradient(listOf(Color.White.copy(alpha = .2f),
                Color.Transparent, Color.Black.copy(alpha = .1f)))).padding(8.dp)) {
                Box(Modifier.align(Alignment.Center).padding(bottom = 12.dp)) { BrandLabel(brand, card.name, foreground) }
                Text("•••• " + card.number.takeLast(4), color = foreground, fontSize = 9.sp,
                    maxLines = 1, modifier = Modifier.align(Alignment.BottomEnd))
            }
        }
        Text(card.name, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
    }
}

/** Generates and displays the current card's barcode and human-readable value. */
@Composable
fun CodePanel(card: LoyaltyCard) {
    val strings = LocalStrings.current
    // Encoding runs off the UI thread. The white quiet zone remains visible in dark mode.
    val bitmap by produceState<Result<Bitmap>?>(null, card.number, card.codeType) {
        value = withContext(Dispatchers.Default) {
            runCatching {
                val size = if (card.codeType.square) 720 else 1080
                val matrix = card.codeType.encode(card.number, size, if (card.codeType.square) size else 380)
                val pixels = IntArray(matrix.width * matrix.height) { index ->
                    if (matrix[index % matrix.width, index / matrix.width]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                }
                Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
            }
        }
    }
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(24.dp)).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        val image = bitmap?.getOrNull()
        if (image != null) Image(image.asImageBitmap(), strings.text("checkout"),
            Modifier.fillMaxWidth().height(if (card.codeType.square) 280.dp else 190.dp))
        else if (bitmap == null) CircularProgressIndicator(color = Color.Black)
        else Text(strings.text("invalidCode"), color = Color.Black)
        Text(card.number, color = Color.Black, textAlign = TextAlign.Center, maxLines = 4)
        Text(card.codeType.label, color = Color(0xff7783a0), fontSize = 12.sp)
    }
}
