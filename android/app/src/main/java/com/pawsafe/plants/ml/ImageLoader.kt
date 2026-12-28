package com.pawsafe.plants.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build

/**
 * Galeriden/kameradan gelen fotoğrafı yükler.
 * 1) EXIF yönünü uygular (Python'daki ImageOps.exif_transpose karşılığı): telefon fotoğrafı yan durmasın.
 * 2) Çok büyük fotoğrafı yüklerken küçültür: kısa kenar en az MIN_SIDE kalır.
 *    Neden? 4000×3000'lik bir fotoğraf ~48 MB bellek tutar; model zaten 224'lük kare görüyor.
 *    Kısa kenarı 896'nın altına düşürmüyoruz; asıl küçültmeyi PlantClassifier, Pillow ile aynı yöntemle yapar.
 */
object ImageLoader {

    private const val MIN_SIDE = 896

    fun load(context: Context, uri: Uri): Bitmap =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) loadModern(context, uri)
        else loadLegacy(context, uri)

    /** Android 9+: ImageDecoder, EXIF yönünü kendisi uygular. */
    private fun loadModern(context: Context, uri: Uri): Bitmap {
        val src = ImageDecoder.createSource(context.contentResolver, uri)
        return ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
            // Yazılım belleği: piksellerini okuyabilmemiz için (HARDWARE bitmap okunamaz)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val shortSide = minOf(info.size.width, info.size.height)
            var sample = 1
            while (shortSide / (sample * 2) >= MIN_SIDE) sample *= 2
            decoder.setTargetSampleSize(sample)
        }
    }

    /** Android 8.x: BitmapFactory + EXIF'i elle uygula. */
    private fun loadLegacy(context: Context, uri: Uri): Bitmap {
        val cr = context.contentResolver
        // Önce yalnızca boyutları oku (pikselleri yüklemeden)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        cr.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, bounds) }
        val shortSide = minOf(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (shortSide / (sample * 2) >= MIN_SIDE) sample *= 2

        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bmp = cr.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, opts) }
            ?: error("Görüntü okunamadı")

        val orientation = cr.openInputStream(uri).use {
            ExifInterface(it!!).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }
        val m = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> m.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> m.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> m.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> m.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> m.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { m.postRotate(90f); m.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_TRANSVERSE -> { m.postRotate(270f); m.postScale(-1f, 1f) }
            else -> return bmp
        }
        return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
    }
}
