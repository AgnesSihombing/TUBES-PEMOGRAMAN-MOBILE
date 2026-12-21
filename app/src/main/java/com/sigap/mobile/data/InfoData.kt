package com.sigap.mobile.data

import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val TAG = "SIGAP_FIREBASE"

// Nama koleksi di Firestore
const val KOLEKSI_NOTIFIKASI = "notifikasi"
const val KOLEKSI_FAQ = "faq"

// Nilai idPenerima untuk notifikasi yang dikirim ke semua pengguna
const val UNTUK_SEMUA = "semua"

// ===================== NOTIFIKASI =====================

data class Notifikasi(
    val id: String,
    val idPenerima: String,
    val tipe: String,          // "Laporan" atau "Sistem"
    val judul: String,
    val isi: String,
    val idLaporan: String,
    val tanggal: Long
)

fun DocumentSnapshot.keNotifikasi() = Notifikasi(
    id = id,
    idPenerima = getString("idPenerima").orEmpty(),
    tipe = getString("tipe").orEmpty(),
    judul = getString("judul").orEmpty(),
    isi = getString("isi").orEmpty(),
    idLaporan = getString("idLaporan").orEmpty(),
    tanggal = getLong("tanggal") ?: 0L
)

// Simpan satu notifikasi ke Firestore
fun kirimNotifikasi(
    idPenerima: String,
    tipe: String,
    judul: String,
    isi: String,
    idLaporan: String = ""
) {
    FirebaseFirestore.getInstance().collection(KOLEKSI_NOTIFIKASI)
        .add(
            mapOf(
                "idPenerima" to idPenerima,
                "tipe" to tipe,
                "judul" to judul,
                "isi" to isi,
                "idLaporan" to idLaporan,
                "tanggal" to System.currentTimeMillis()
            )
        )
        .addOnSuccessListener { Log.d(TAG, "NOTIFIKASI: terkirim ke $idPenerima ($judul)") }
        .addOnFailureListener { Log.e(TAG, "NOTIFIKASI: gagal dikirim", it) }
}

// Ubah waktu jadi teks, misalnya "Hari ini, 14.20" atau "5 Nov 2026, 16.45"
fun formatWaktu(waktu: Long): String {
    if (waktu <= 0L) return ""
    val indo = Locale("id", "ID")
    val sekarang = Calendar.getInstance()
    val kalender = Calendar.getInstance().apply { timeInMillis = waktu }
    val jam = SimpleDateFormat("HH.mm", indo).format(Date(waktu))
    val hariSama = sekarang.get(Calendar.YEAR) == kalender.get(Calendar.YEAR) &&
            sekarang.get(Calendar.DAY_OF_YEAR) == kalender.get(Calendar.DAY_OF_YEAR)
    return if (hariSama) "Hari ini, $jam"
    else SimpleDateFormat("d MMM yyyy", indo).format(Date(waktu)) + ", " + jam
}

// ===================== FAQ =====================

data class Faq(
    val id: String,
    val pertanyaan: String,
    val jawaban: String,
    val dibuatOleh: String,    // "admin"
    val urutan: Long,
    val tanggal: Long
)

fun DocumentSnapshot.keFaq() = Faq(
    id = id,
    pertanyaan = getString("pertanyaan").orEmpty(),
    jawaban = getString("jawaban").orEmpty(),
    dibuatOleh = getString("dibuatOleh").orEmpty(),
    urutan = getLong("urutan") ?: 999L,
    tanggal = getLong("tanggal") ?: 0L
)