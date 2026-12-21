package com.sigap.mobile.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream

private const val SISI_MAKS = 1280
private const val BATAS_BYTE = 130_000
private const val KUALITAS_AWAL = 90
private const val KUALITAS_MIN = 50

fun uriKeBase64(context: Context, uri: Uri): String? {
    return runCatching {
        val resolver = context.contentResolver

        val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, ukuran) }

        var sample = 1
        while (ukuran.outWidth / (sample * 2) >= SISI_MAKS &&
            ukuran.outHeight / (sample * 2) >= SISI_MAKS
        ) sample *= 2
        val opsi = BitmapFactory.Options().apply { inSampleSize = sample }
        var bitmap = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opsi)
        } ?: return null

        val derajat = resolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
            )) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
        if (derajat != 0f) {
            bitmap = Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height,
                Matrix().apply { postRotate(derajat) }, true
            )
        }

        val sisi = maxOf(bitmap.width, bitmap.height)
        if (sisi > SISI_MAKS) {
            val skala = SISI_MAKS.toFloat() / sisi
            bitmap = Bitmap.createScaledBitmap(
                bitmap, (bitmap.width * skala).toInt(), (bitmap.height * skala).toInt(), true
            )
        }

        Base64.encodeToString(kompresSeimbang(bitmap), Base64.NO_WRAP)
    }.getOrNull()
}

private fun kompresSeimbang(awal: Bitmap): ByteArray {
    var bitmap = awal
    while (true) {
        var kualitas = KUALITAS_AWAL
        var hasil: ByteArray
        do {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, kualitas, out)
            hasil = out.toByteArray()
            kualitas -= 5
        } while (hasil.size > BATAS_BYTE && kualitas >= KUALITAS_MIN)
        if (hasil.size <= BATAS_BYTE || maxOf(bitmap.width, bitmap.height) <= 640) return hasil
        bitmap = Bitmap.createScaledBitmap(
            bitmap, (bitmap.width * 0.8f).toInt(), (bitmap.height * 0.8f).toInt(), true
        )
    }
}

@Composable
fun rememberBase64Bitmap(base64: String): ImageBitmap? = remember(base64) {
    if (base64.isBlank()) {
        null
    } else {
        runCatching {
            val bytes = Base64.decode(base64, Base64.NO_WRAP)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
}