package com.pawsafe.plants.ui

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.pawsafe.plants.data.PlantRepository
import com.pawsafe.plants.data.Prefs
import com.pawsafe.plants.data.SafetyRule
import com.pawsafe.plants.data.Verdict
import com.pawsafe.plants.ml.ImageLoader
import com.pawsafe.plants.ml.ImageQuality
import com.pawsafe.plants.ml.PlantClassifier
import com.pawsafe.plants.ui.screens.AnalyzingScreen
import com.pawsafe.plants.ui.screens.CameraScreen
import com.pawsafe.plants.ui.screens.HomeScreen
import com.pawsafe.plants.ui.screens.NotPlantScreen
import com.pawsafe.plants.ui.screens.OnboardingScreen
import com.pawsafe.plants.ui.screens.QualityScreen
import com.pawsafe.plants.ui.screens.ResultScreen
import com.pawsafe.plants.ui.screens.SettingsScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Uygulamadaki ekranlar. */
enum class Screen { SPLASH, ONBOARDING, HOME, CAMERA, ANALYZING, QUALITY, NOT_PLANT, RESULT, SETTINGS }

private const val TAG = "PawSafe"

/**
 * Uygulamanın tüm ekran akışı:
 *   fotoğraf (kamera/galeri) -> kalite kontrolü -> [uyarı] -> model -> bitki mi? -> güvenlik kuralı -> sonuç
 * Model ve bilgi tablosu uygulama açıkken BİR KEZ yüklenir.
 */
@Composable
fun PawSafeApp() {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    val repo = remember { PlantRepository(context) }   // ~200 ms (emülatörde ölçüldü)
    val scope = rememberCoroutineScope()
    // Model ARKA PLANDA yüklenir: ana iş parçacığında yüklenince açılış ekranı saniyelerce donuyordu.
    // async -> "ileride hazır olacak sonuç"; ilk fotoğrafta await() ile beklenir (o ana kadar çoktan hazırdır).
    val classifierJob = remember {
        scope.async(Dispatchers.Default) {
            val t0 = System.currentTimeMillis()
            PlantClassifier(context).also { Log.i(TAG, "Model yüklendi: ${System.currentTimeMillis() - t0} ms") }
        }
    }

    var pet by remember { mutableStateOf(prefs.petChoice) }
    var screen by remember { mutableStateOf(if (pet == null) Screen.ONBOARDING else Screen.SPLASH) }
    var source by remember { mutableStateOf(Screen.HOME) }          // fotoğraf nereden geldi (Tekrar Çek için)
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var quality by remember { mutableStateOf<ImageQuality.Report?>(null) }
    var verdict by remember { mutableStateOf<Verdict?>(null) }

    /** Model + güvenlik kuralı -> sonuç ekranı. */
    fun classify(bmp: Bitmap) {
        val animals = pet?.animals ?: return
        screen = Screen.ANALYZING
        scope.launch {
            val t0 = System.currentTimeMillis()
            val classifier = classifierJob.await()
            val r = withContext(Dispatchers.Default) { classifier.classify(bmp) }
            // Önce "bu bir bitki mi?" denetimi. Değilse tür tahmini hiç gösterilmez (olası 3 tür listesi de).
            val v = if (SafetyRule.isPlant(r)) SafetyRule.decide(r, repo, animals) else null
            Log.i(TAG, "Bitki olasılığı %.3f | tahmin: ${r.top3[0].label} %.3f, model ${r.inferenceMs} ms".format(r.plantProb, r.top3[0].prob))
            // Model ~10 ms'de bitiyor; analiz ekranı göz kırpar gibi kaybolmasın diye kısa bir an göster
            delay((500 - (System.currentTimeMillis() - t0)).coerceAtLeast(0))
            verdict = v
            screen = if (v == null) Screen.NOT_PLANT else Screen.RESULT
        }
    }

    /** Fotoğrafı yükle -> kalite kontrolü (modelin göreceği 224'lük karede) -> sorun yoksa sınıflandır. */
    fun analyze(from: Screen, load: () -> Bitmap) {
        source = from
        photo = null
        screen = Screen.ANALYZING
        scope.launch {
            val outcome = runCatching {
                val classifier = classifierJob.await()
                withContext(Dispatchers.Default) {
                    val bmp = load()
                    bmp to ImageQuality.measure(classifier.toModelSquare(bmp))
                }
            }
            outcome.onSuccess { (bmp, rep) ->
                Log.i(TAG, "Kalite: parlaklık %.1f, keskinlik %.1f".format(rep.brightness, rep.sharpness))
                photo = bmp
                quality = rep
                if (rep.ok) classify(bmp) else screen = Screen.QUALITY
            }.onFailure {
                Log.w(TAG, "Fotoğraf açılamadı", it)   // teknik ayrıntı yalnızca logda (İngilizce olabilir)
                toast(context, "Fotoğraf açılamadı, lütfen başka bir fotoğraf seçin.")
                screen = from
            }
        }
    }

    // Galeri: Android'in fotoğraf seçicisi (izin gerektirmez; yalnızca seçilen fotoğrafa erişilir)
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) analyze(Screen.HOME) { ImageLoader.load(context, uri) }
    }
    val openGallery = { galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    val retake = { screen = if (source == Screen.CAMERA) Screen.CAMERA else Screen.HOME }

    // Telefonun geri tuşu: alt ekranlardan ana ekrana döner
    BackHandler(enabled = screen in setOf(Screen.RESULT, Screen.SETTINGS, Screen.CAMERA, Screen.QUALITY, Screen.NOT_PLANT)) { screen = Screen.HOME }

    when (screen) {
        Screen.SPLASH -> OnboardingScreen(welcomeBack = pet, onWelcomeDone = { screen = Screen.HOME })
        Screen.ONBOARDING -> OnboardingScreen { choice ->
            prefs.petChoice = choice; pet = choice; screen = Screen.HOME
        }
        Screen.HOME -> HomeScreen(
            pet = pet!!,
            onCamera = { screen = Screen.CAMERA },
            onGallery = openGallery,
            onSettings = { screen = Screen.SETTINGS },
        )
        Screen.CAMERA -> CameraScreen(
            onCaptured = { bmp -> analyze(Screen.CAMERA) { bmp } },
            onGallery = openGallery,
            onBack = { screen = Screen.HOME },
        )
        Screen.ANALYZING -> AnalyzingScreen(photo)
        Screen.QUALITY -> QualityScreen(photo!!, quality!!, onRetake = retake, onContinue = { classify(photo!!) })
        Screen.NOT_PLANT -> NotPlantScreen(photo!!, onRetake = retake, onGallery = openGallery)
        Screen.RESULT -> ResultScreen(verdict!!, photo, onNewPhoto = retake, onBack = { screen = Screen.HOME })
        Screen.SETTINGS -> SettingsScreen(
            pet = pet!!, plantCount = repo.size,
            onPetChange = { choice -> prefs.petChoice = choice; pet = choice },
            onBack = { screen = Screen.HOME },
        )
    }
}

private fun toast(context: Context, msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
