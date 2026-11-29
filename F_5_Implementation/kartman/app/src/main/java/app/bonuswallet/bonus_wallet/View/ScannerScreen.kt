package app.bonuswallet.bonus_wallet.View

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.bonuswallet.bonus_wallet.Model.BarcodeDetection
import app.bonuswallet.bonus_wallet.Model.BarcodeScannerEngine
import app.bonuswallet.bonus_wallet.Model.ScanResult
import app.bonuswallet.bonus_wallet.ViewModel.ScannerViewModel
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/** Requests camera access, renders scan controls, and passes an accepted result back to the editor. */
@Composable
fun ScannerScreen(vm: ScannerViewModel, back: () -> Unit, accept: (ScanResult) -> Unit) {
    val context = LocalContext.current
    val state by vm.state.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context,
        Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    LaunchedEffect(Unit) { if (!granted) permission.launch(Manifest.permission.CAMERA) }
    LaunchedEffect(state.result) { state.result?.let(accept) }
    Scaffold(topBar = { PageBar(strings.text("scan"), back) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(strings.text("scanHint"))
            if (granted) {
                NativeCamera(state.torch, vm::acceptFrame, vm::failed, Modifier.fillMaxWidth().weight(1f))
                OutlinedButton(onClick = vm::toggleTorch) { Text(strings.text("torch")) }
            } else {
                Text(strings.text("cameraError"))
                Button(onClick = { permission.launch(Manifest.permission.CAMERA) }) { Text(strings.text("permission")) }
            }
            state.error?.let { Text(strings.text(it), color = MaterialTheme.colorScheme.error) }
            TextButton(onClick = back) { Text(strings.text("manual")) }
        }
    }
}

// Camera binding is tied to the destination lifecycle; leaving releases native resources.
/** Connects CameraX preview and frame analysis to the current screen lifecycle. */
@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
private fun NativeCamera(torch: Boolean, frame: (List<BarcodeDetection>) -> Unit,
    failed: (String) -> Unit, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val latestFrame by rememberUpdatedState(frame)
    val latestFailed by rememberUpdatedState(failed)
    val previewView = remember { PreviewView(context) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    AndroidView(factory = { previewView }, modifier = modifier)
    DisposableEffect(lifecycle, previewView) {
        val active = AtomicBoolean(true)
        val executor = Executors.newSingleThreadExecutor()
        val engine = BarcodeScannerEngine()
        val future = ProcessCameraProvider.getInstance(context)
        val preview = Preview.Builder().build().apply { setSurfaceProvider(previewView.surfaceProvider) }
        val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
        analysis.setAnalyzer(executor) { proxy ->
            val image = proxy.image
            if (!active.get() || image == null) proxy.close()
            else {
                try {
                    engine.process(InputImage.fromMediaImage(image, proxy.imageInfo.rotationDegrees),
                        frame = { if (active.get()) latestFrame(it) },
                        failed = { if (active.get()) latestFailed(it) }, completed = { proxy.close() })
                } catch (_: Exception) { proxy.close() }
            }
        }
        future.addListener({
            if (active.get()) {
                try {
                    camera = future.get().bindToLifecycle(lifecycle, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                } catch (_: Exception) { latestFailed("cameraError") }
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            active.set(false)
            analysis.clearAnalyzer()
            if (future.isDone) runCatching { future.get().unbind(preview, analysis) }
            engine.close()
            executor.shutdown()
        }
    }
    LaunchedEffect(camera, torch) {
        camera?.let { current ->
            if (torch && !current.cameraInfo.hasFlashUnit()) latestFailed("torchError")
            else current.cameraControl.enableTorch(torch)
        }
    }
}
