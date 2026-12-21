package com.sigap.mobile.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import com.google.firebase.firestore.FirebaseFirestore
import com.sigap.mobile.data.util.awaitTask
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Foto dikompres jadi JPEG kecil, disimpan sebagai teks Base64 di koleksi "foto".
// Yang disimpan di LaporanDto.fotoUrl / PenggunaDto.fotoId hanya ID dokumennya.
interface FotoRepository {
    suspend fun upload(
        context: Context,
        uri: Uri,
        pemilikUid: String,
        sisiMaks: Int = 1024,
        kualitas: Int = 70
    ): Result<String>

    suspend fun ambil(id: String): Result<Bitmap>
    suspend fun hapus(id: String): Result<Unit>
}

class FirestoreFotoRepository(
    db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : FotoRepository {

    private val col = db.collection("foto")

    override suspend fun upload(
        context: Context,
        uri: Uri,
        pemilikUid: String,
        sisiMaks: Int,
        kualitas: Int
    ): Result<String> = runCatching {
        val base64 = withContext(Dispatchers.IO) {
            kompresKeBase64(context.applicationContext, uri, sisiMaks, kualitas)
        }
        val doc = col.document()
        doc.set(
            mapOf(
                "id" to doc.id,
                "pemilik" to pemilikUid,
                "data" to base64,
                "tanggal" to System.currentTimeMillis()
            )
        ).awaitTask()
        doc.id
    }

    override suspend fun ambil(id: String): Result<Bitmap> = runCatching {
        cache.get(id)?.let { return@runCatching it }

        val base64 = col.document(id).get().awaitTask().getString("data")
            ?: error("Foto tidak ditemukan.")
        val bitmap = withContext(Dispatchers.IO) {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } ?: error("Foto rusak.")
        cache.put(id, bitmap)
        bitmap
    }

    override suspend fun hapus(id: String): Result<Unit> = runCatching {
        col.document(id).delete().awaitTask()
        cache.remove(id)
        Unit
    }

    private companion object {
        val cache = LruCache<String, Bitmap>(30)

        const val BATAS_AMAN_BYTE = 500_000
        const val BATAS_MAKS_BYTE = 650_000

        fun kompresKeBase64(context: Context, uri: Uri, sisiMaks: Int, kualitasAwal: Int): String {
            val resolver = context.contentResolver

            // 1) Baca ukuran asli saja
            val batas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, batas) }
                ?: error("Tidak bisa membuka gambar.")
            if (batas.outWidth <= 0 || batas.outHeight <= 0) error("File bukan gambar yang valid.")

            var sample = 1
            while (max(batas.outWidth, batas.outHeight) / (sample * 2) >= sisiMaks) sample *= 2

            // 2) Muat gambar yang sudah dikecilkan kasar
            val opsi = BitmapFactory.Options().apply { inSampleSize = sample }
            val asli = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opsi) }
                ?: error("Gagal membaca gambar.")

            // 3) Putar sesuai EXIF + kecilkan ke sisiMaks
            val orientasi = resolver.openInputStream(uri)?.use {
                runCatching {
                    ExifInterface(it).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
                    )
                }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL

            val derajat = when (orientasi) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            val skala = sisiMaks.toFloat() / max(asli.width, asli.height)
            val matrix = Matrix().apply {
                if (derajat != 0f) postRotate(derajat)
                if (skala < 1f) postScale(skala, skala)
            }
            val hasilBitmap = Bitmap.createBitmap(asli, 0, 0, asli.width, asli.height, matrix, true)

            // 4) Kompres JPEG, turunkan kualitas bertahap kalau masih kebesaran
            var kualitas = kualitasAwal.coerceIn(20, 95)
            var bytes: ByteArray
            do {
                val out = ByteArrayOutputStream()
                hasilBitmap.compress(Bitmap.CompressFormat.JPEG, kualitas, out)
                bytes = out.toByteArray()
                kualitas -= 15
            } while (bytes.size > BATAS_AMAN_BYTE && kualitas >= 20)

            if (hasilBitmap !== asli) asli.recycle()
            hasilBitmap.recycle()

            if (bytes.size > BATAS_MAKS_BYTE) error("Foto terlalu besar, pilih foto lain.")
            return Base64.encodeToString(bytes, Base64.NO_WRAP)
        }
    }
}