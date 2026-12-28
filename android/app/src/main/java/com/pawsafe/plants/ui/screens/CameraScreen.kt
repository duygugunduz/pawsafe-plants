package com.pawsafe.plants.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.provider.Settings
import android.util.Size
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.pawsafe.plants.ui.components.LeafCorners
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as GSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.pawsafe.plants.ui.components.PrimaryButton
import com.pawsafe.plants.ui.components.SecondaryButton
import com.pawsafe.plants.ui.theme.Forest
import com.pawsafe.plants.ui.theme.InkMuted
import com.pawsafe.plants.ui.theme.SageLight

/**
 * Ekran 3 – Kamera (CameraX) ve Ekran 8 – Kamera izni reddedildi.
 * İzin yoksa önce sistem izin penceresi açılır; reddedilirse açıklama + galeri seçeneği gösterilir.
 */
@Composable
fun CameraScreen(onCaptured: (Bitmap) -> Unit, onGallery: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = remember { context.findActivity() }
    var granted by remember { mutableStateOf(hasCameraPermission(context)) }
    var asked by rememberSaveable { mutableStateOf(false) }
    var permanentlyDenied by rememberSaveable { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        granted = ok
        asked = true
        // "Bir daha sorma" seçildiyse sistem penceresi artık açılmaz; kullanıcıyı Ayarlar'a yönlendiririz
        permanentlyDenied = !ok && !activity.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)
    }
    LaunchedEffect(Unit) { if (!granted) launcher.launch(Manifest.permission.CAMERA) }

    when {
        granted -> CameraContent(onCaptured, onGallery, onBack)
        asked -> PermissionScreen(
            onAllow = {
                if (permanentlyDenied) {
                    // Uygulamanın sistem ayarları sayfasını aç; kullanıcı izni oradan verir
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                    )
                } else launcher.launch(Manifest.permission.CAMERA)
            },
            onGallery = onGallery,
            onBack = onBack,
        )
        else -> Box(Modifier.fillMaxSize().background(Color.Black))   // izin penceresi açıkken
    }
}

@Composable
private fun CameraContent(onCaptured: (Bitmap) -> Unit, onGallery: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = remember { context.findActivity() as LifecycleOwner }
    var flashOn by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    // 4:3 oranı: sensörün doğal oranı. Portre modda 3:4 olur; önizleme kutusu da tam bu oranda.
    val selector = remember {
        ResolutionSelector.Builder()
            .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
            // ~1280×960 yeterli: model zaten 224'lük kare görüyor, büyük fotoğraf yalnızca belleği doldurur
            .setResolutionStrategy(ResolutionStrategy(Size(1280, 960), ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER))
            .build()
    }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setResolutionSelector(selector)
            .build()
    }

    // Kamerayı ekranın yaşam döngüsüne bağla; ekrandan çıkınca kamera serbest bırakılır
    DisposableEffect(Unit) {
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            val provider = future.get()
            val preview = Preview.Builder().setResolutionSelector(selector).build()
            preview.setSurfaceProvider(previewView.surfaceProvider)
            val camera = if (provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) CameraSelector.DEFAULT_BACK_CAMERA
                         else CameraSelector.DEFAULT_FRONT_CAMERA
            provider.unbindAll()
            provider.bindToLifecycle(lifecycleOwner, camera, preview, imageCapture)
        }, ContextCompat.getMainExecutor(context))
        onDispose { runCatching { future.get().unbindAll() } }
    }

    Column(
        Modifier.fillMaxSize().background(Color(0xFF111A15)).windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Geri", tint = Color.White) }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {
                flashOn = !flashOn
                imageCapture.flashMode = if (flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
            }) { Icon(if (flashOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff, if (flashOn) "Flaş açık" else "Flaş kapalı", tint = Color.White) }
        }

        // Önizleme + modelin göreceği kare kadraj
        Box(Modifier.fillMaxWidth().aspectRatio(3f / 4f)) {
            AndroidView({ previewView }, Modifier.fillMaxSize())
            CenterSquareOverlay(Modifier.fillMaxSize())
        }

        Spacer(Modifier.height(16.dp))
        Text("Yaprakları kareye doldur", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Text("Yaklaş; saksı ve arka plan az görünsün", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
        Spacer(Modifier.weight(1f))

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onGallery, modifier = Modifier.size(52.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f))) {
                Icon(Icons.Rounded.PhotoLibrary, "Galeriden seç", tint = Color.White)
            }
            // Deklanşör
            Box(
                Modifier.size(78.dp).clip(CircleShape).border(4.dp, Color(0xFF7DB46C), CircleShape).padding(8.dp)
                    .clip(CircleShape).background(if (busy) Color.Gray else Color.White)
                    .clickable(enabled = !busy) {
                        busy = true
                        takePhoto(context, imageCapture, onDone = { bmp -> busy = false; onCaptured(bmp) }, onFail = { busy = false })
                    },
            )
            Spacer(Modifier.size(52.dp))   // simetri için
        }
    }
}

/** Ortadaki kare: fotoğrafın tam genişliği kadar (modelin merkezden kırptığı alan). Dışı karartılır. */
@Composable
private fun CenterSquareOverlay(modifier: Modifier) {
    Canvas(modifier) {
        val side = size.width
        val top = (size.height - side) / 2f
        val dim = Color.Black.copy(alpha = 0.45f)
        drawRect(dim, topLeft = Offset.Zero, size = GSize(size.width, top))
        drawRect(dim, topLeft = Offset(0f, top + side), size = GSize(size.width, size.height - top - side))
        // Köşe çizgileri
        val inset = 18.dp.toPx(); val len = 36.dp.toPx(); val sw = 4.dp.toPx()
        val l = inset; val r = side - inset; val t = top + inset; val b = top + side - inset
        val c = Color.White
        listOf(
            Offset(l, t) to Offset(l + len, t), Offset(l, t) to Offset(l, t + len),
            Offset(r, t) to Offset(r - len, t), Offset(r, t) to Offset(r, t + len),
            Offset(l, b) to Offset(l + len, b), Offset(l, b) to Offset(l, b - len),
            Offset(r, b) to Offset(r - len, b), Offset(r, b) to Offset(r, b - len),
        ).forEach { (a, z) -> drawLine(c, a, z, strokeWidth = sw, cap = StrokeCap.Round) }
    }
}

/** Fotoğrafı belleğe çeker ve sensör yönüne göre döndürür (fotoğraf yan durmasın). */
private fun takePhoto(context: Context, capture: ImageCapture, onDone: (Bitmap) -> Unit, onFail: () -> Unit) {
    capture.takePicture(ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageCapturedCallback() {
        override fun onCaptureSuccess(image: ImageProxy) {
            val bmp = image.toBitmap()
            val rot = image.imageInfo.rotationDegrees
            image.close()
            onDone(
                if (rot == 0) bmp
                else Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(rot.toFloat()) }, true)
            )
        }
        override fun onError(e: ImageCaptureException) {
            Toast.makeText(context, "Fotoğraf çekilemedi, lütfen tekrar deneyin.", Toast.LENGTH_SHORT).show()
            onFail()
        }
    })
}

/** Ekran 8 – Kamera izni reddedildi: neden gerektiği + galeri alternatifi mutlaka görünür. */
@Composable
private fun PermissionScreen(onAllow: () -> Unit, onGallery: () -> Unit, onBack: () -> Unit) {
  Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    LeafCorners()
    Column(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Geri") }
        }
        Spacer(Modifier.weight(1f))
        // Tasarımdaki ikon: açık yeşil halka içinde koyu yeşil daire
        Box(Modifier.size(132.dp).clip(CircleShape).background(SageLight), contentAlignment = Alignment.Center) {
            Box(Modifier.size(96.dp).clip(CircleShape).background(Forest), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.PhotoCamera, null, tint = Color.White, modifier = Modifier.size(50.dp))
            }
        }
        Spacer(Modifier.height(28.dp))
        Text("Kamera izni gerekli", style = MaterialTheme.typography.headlineSmall.copy(fontSize = 27.sp), fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(
            "Bitkiyi tanımak için fotoğraf çekmemiz gerekiyor. Fotoğrafın telefondan dışarı gönderilmez.",
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp, lineHeight = 28.sp), color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 12.dp),
        )
        Spacer(Modifier.weight(1f))
        PrimaryButton("İzin Ver", onAllow, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(12.dp))
        SecondaryButton("Bunun Yerine Galeriden Seç", onGallery, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(56.dp))
    }
  }
}

private fun hasCameraPermission(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

/** Compose'un verdiği Context'ten Activity'yi bulur (izin ve yaşam döngüsü için gerekli). */
private tailrec fun Context.findActivity(): Activity = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> error("Activity bulunamadı")
}
