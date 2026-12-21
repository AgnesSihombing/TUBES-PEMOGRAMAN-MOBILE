package com.sigap.mobile.data

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.sigap.mobile.data.model.Laporan
import com.sigap.mobile.data.model.LaporanDto
import com.sigap.mobile.data.model.LaporanStatus
import com.sigap.mobile.data.model.Pengguna
import com.sigap.mobile.data.model.Peran
import com.sigap.mobile.data.model.barisRiwayat
import com.sigap.mobile.data.model.peranDari
import com.sigap.mobile.data.model.toLaporan
import java.net.URLEncoder

private const val TAG = "SIGAP_FIREBASE"

val EMAIL_ADMIN = listOf("admin@sigap.com")

data class Vendor(
    val id: String,
    val nama: String,
    val alamat: String,
    val wa: String,
    val aktif: Boolean = true
)

const val JENIS_KRITIK = "Kritik & Saran"
const val JENIS_KENDALA = "Kendala Aplikasi"

data class KritikSaran(
    val id: String,
    val jenis: String,
    val subjek: String,
    val isi: String,
    val idPengirim: String,
    val namaPengirim: String,
    val emailPengirim: String,
    val nomorPengirim: String,
    val tanggal: Long,
    val sudahDibaca: Boolean,
    val balasan: String,
    val waktuBalasan: Long,
    val daftarBalasan: List<BalasanMasukan> = emptyList()
)

data class BalasanMasukan(val isi: String, val waktu: Long)

fun DocumentSnapshot.keKritikSaran() = KritikSaran(
    id = id,
    jenis = getString("jenis") ?: JENIS_KRITIK,
    subjek = getString("subjek").orEmpty(),
    isi = getString("isi").orEmpty(),
    idPengirim = getString("idPengirim").orEmpty(),
    namaPengirim = getString("namaPengirim").orEmpty(),
    emailPengirim = getString("emailPengirim").orEmpty(),
    nomorPengirim = getString("nomorPengirim").orEmpty(),
    tanggal = getLong("tanggal") ?: 0L,
    sudahDibaca = getBoolean("sudahDibaca") ?: false,
    balasan = getString("balasan").orEmpty(),
    waktuBalasan = getLong("waktuBalasan") ?: 0L,
    daftarBalasan = ambilDaftarBalasan(this)
)

private fun ambilDaftarBalasan(dok: DocumentSnapshot): List<BalasanMasukan> {
    val daftar = (dok.get("daftarBalasan") as? List<*>).orEmpty().mapNotNull { item ->
        val m = item as? Map<*, *> ?: return@mapNotNull null
        val isi = m["isi"] as? String ?: return@mapNotNull null
        BalasanMasukan(isi, (m["waktu"] as? Number)?.toLong() ?: 0L)
    }.sortedBy { it.waktu }
    if (daftar.isNotEmpty()) return daftar
    val lama = dok.getString("balasan").orEmpty()
    return if (lama.isBlank()) emptyList() else listOf(BalasanMasukan(lama, dok.getLong("waktuBalasan") ?: 0L))
}

object AdminData {

    val laporan = mutableStateListOf<Laporan>()
    val pengguna = mutableStateListOf<Pengguna>()
    val vendor = mutableStateListOf<Vendor>()
    val kritikSaran = mutableStateListOf<KritikSaran>()
    val faq = mutableStateListOf<Faq>()
    val pengumuman = mutableStateListOf<Notifikasi>()

    private val pendengar = mutableListOf<ListenerRegistration>()
    private val db get() = FirebaseFirestore.getInstance()

    init {
        runCatching {
            FirebaseAuth.getInstance().addAuthStateListener { auth ->
                mulai(auth.currentUser?.email)
            }
        }
    }

    private fun mulai(email: String?) {
        pendengar.forEach { it.remove() }
        pendengar.clear()
        laporan.clear()
        pengguna.clear()
        vendor.clear()
        kritikSaran.clear()
        faq.clear()
        pengumuman.clear()
        if (email == null || email !in EMAIL_ADMIN) return
        Log.d(TAG, "ADMIN: login sebagai $email")

        LocationData.isiDataAwalJikaKosong()
        isiVendorAwalJikaKosong()

        pendengar += db.collection("laporan").addSnapshotListener { snap, error ->
            if (error != null) { Log.e(TAG, "ADMIN: gagal baca laporan", error); return@addSnapshotListener }
            if (snap == null) return@addSnapshotListener
            Log.d(TAG, "ADMIN: laporan terbaca, jumlah = ${snap.size()}")
            laporan.clear()
            laporan.addAll(
                snap.toObjects(LaporanDto::class.java).sortedByDescending { it.tanggal }.map { it.toLaporan() }
            )
        }

        pendengar += db.collection("users").addSnapshotListener { snap, error ->
            if (error != null) { Log.e(TAG, "ADMIN: gagal baca pengguna", error); return@addSnapshotListener }
            if (snap == null) return@addSnapshotListener
            pengguna.clear()
            pengguna.addAll(
                snap.documents
                    .filter { it.getString("email") !in EMAIL_ADMIN }
                    .map { doc ->
                        Pengguna(
                            uid = doc.id,
                            nama = doc.getString("nama").orEmpty(),
                            nomorIdentitas = doc.getString("nomorIdentitas").orEmpty(),
                            email = doc.getString("email").orEmpty(),
                            peran = peranDari(doc.getString("jenisPengguna")),
                            aktif = doc.getBoolean("aktif") ?: true
                        )
                    }
                    .sortedBy { it.nama.lowercase() }
            )
        }

        pendengar += db.collection("vendor").addSnapshotListener { snap, error ->
            if (error != null) { Log.e(TAG, "ADMIN: gagal baca vendor", error); return@addSnapshotListener }
            if (snap == null) return@addSnapshotListener
            vendor.clear()
            vendor.addAll(
                snap.documents.map {
                    Vendor(
                        id = it.id,
                        nama = it.getString("nama").orEmpty(),
                        alamat = it.getString("alamat").orEmpty(),
                        wa = it.getString("wa").orEmpty(),
                        aktif = it.getBoolean("aktif") ?: true
                    )
                }.sortedBy { it.nama.lowercase() }
            )
        }

        pendengar += db.collection("kritikSaran").addSnapshotListener { snap, error ->
            if (error != null) { Log.e(TAG, "ADMIN: gagal baca kritik saran", error); return@addSnapshotListener }
            if (snap == null) return@addSnapshotListener
            kritikSaran.clear()
            kritikSaran.addAll(
                snap.documents.map { it.keKritikSaran() }.sortedByDescending { it.tanggal }
            )
        }

        pendengar += db.collection(KOLEKSI_NOTIFIKASI).whereEqualTo("idPenerima", UNTUK_SEMUA)
            .addSnapshotListener { snap, error ->
                if (error != null) { Log.e(TAG, "ADMIN: gagal baca pengumuman", error); return@addSnapshotListener }
                if (snap == null) return@addSnapshotListener
                pengumuman.clear()
                pengumuman.addAll(snap.documents.map { it.keNotifikasi() }.sortedByDescending { it.tanggal })
            }

        pendengar += db.collection(KOLEKSI_FAQ).addSnapshotListener { snap, error ->
            if (error != null) { Log.e(TAG, "ADMIN: gagal baca FAQ", error); return@addSnapshotListener }
            if (snap == null) return@addSnapshotListener
            faq.clear()
            faq.addAll(
                snap.documents.map { it.keFaq() }.sortedWith(compareBy<Faq> { it.urutan }.thenBy { it.tanggal })
            )
        }
    }

    fun cariLaporan(id: String?) = laporan.firstOrNull { it.id == id }
    fun cariPengguna(uid: String?) = pengguna.firstOrNull { it.uid == uid }
    fun cariVendor(id: String?) = vendor.firstOrNull { it.id == id }
    fun cariKritikSaran(id: String?) = kritikSaran.firstOrNull { it.id == id }
    fun cariFaq(id: String?) = faq.firstOrNull { it.id == id }

    private fun <T> hasil(tugas: Task<T>, pesan: String, onSelesai: (Boolean) -> Unit) {
        tugas.addOnSuccessListener { Log.d(TAG, "ADMIN: $pesan berhasil"); onSelesai(true) }
            .addOnFailureListener { Log.e(TAG, "ADMIN: $pesan gagal", it); onSelesai(false) }
    }

    fun tolakLaporan(l: Laporan, alasan: String, onSelesai: (Boolean) -> Unit) {
        hasil(
            db.collection("laporan").document(l.id).update(
                mapOf(
                    "status" to LaporanStatus.Ditolak.name,
                    "alasanPenolakan" to alasan,
                    "waktuDitolak" to System.currentTimeMillis(),
                    "riwayat" to FieldValue.arrayUnion(barisRiwayat(LaporanStatus.Ditolak, alasan))
                )
            ),
            "tolak laporan ${l.id}"
        ) { berhasil ->
            if (berhasil) kirimNotifikasi(
                l.idPelapor, "Laporan", "Laporan Ditolak",
                "Laporan #${l.id} ditolak. Alasan: $alasan", l.id
            )
            onSelesai(berhasil)
        }
    }

    fun tugaskanVendor(l: Laporan, v: Vendor, catatan: String, onSelesai: (Boolean) -> Unit) {
        val gantiVendorSaja = l.status == LaporanStatus.Diproses
        val data = mutableMapOf<String, Any>(
            "idVendor" to v.id,
            "namaVendor" to v.nama,
            "waVendor" to v.wa,
            "catatanVendor" to catatan
        )
        if (!gantiVendorSaja) {
            data["status"] = LaporanStatus.Diproses.name
            data["waktuDiproses"] = System.currentTimeMillis()
            data["riwayat"] = FieldValue.arrayUnion(
                barisRiwayat(LaporanStatus.Diproses, "Laporan telah diverifikasi dan sedang ditangani.")
            )
        }
        hasil(db.collection("laporan").document(l.id).update(data), "tugaskan vendor ${l.id}") { berhasil ->
            if (berhasil && !gantiVendorSaja) kirimNotifikasi(
                l.idPelapor, "Laporan",
                if (l.status == LaporanStatus.MenungguVerifikasi) "Laporan Diverifikasi" else "Status Laporan Diperbarui",
                "Laporan #${l.id} telah diverifikasi dan diproses.", l.id
            )
            onSelesai(berhasil)
        }
    }

    fun perbaruiStatus(
        l: Laporan,
        status: LaporanStatus,
        catatan: String,
        fotoBukti: String,
        onSelesai: (Boolean) -> Unit
    ) {
        val sekarang = System.currentTimeMillis()
        val catatanRiwayat = catatan.ifBlank {
            when (status) {
                LaporanStatus.Diproses -> "Laporan sedang ditangani."
                LaporanStatus.Selesai -> "Laporan sudah selesai ditangani."
                LaporanStatus.Ditolak -> "Laporan tidak dapat diproses."
                else -> ""
            }
        }
        val data = mutableMapOf<String, Any>(
            "status" to status.name,
            "riwayat" to FieldValue.arrayUnion(barisRiwayat(status, catatanRiwayat))
        )
        when (status) {
            LaporanStatus.Diproses -> {
                data["tanggapan"] = catatan
                if (l.waktuDiproses == 0L) data["waktuDiproses"] = sekarang
            }
            LaporanStatus.Selesai -> {
                data["tanggapan"] = catatan
                data["waktuSelesai"] = sekarang
            }
            LaporanStatus.Ditolak -> {
                data["alasanPenolakan"] = catatanRiwayat
                data["waktuDitolak"] = sekarang
            }
            else -> Unit
        }
        if (fotoBukti.isNotBlank()) data["fotoBukti"] = fotoBukti
        hasil(db.collection("laporan").document(l.id).update(data), "perbarui status ${l.id}") { berhasil ->
            if (berhasil) {
                val (judul, isi) = when (status) {
                    LaporanStatus.Selesai -> "Laporan Selesai" to "Laporan #${l.id} telah selesai ditangani."
                    LaporanStatus.Ditolak -> "Laporan Ditolak" to "Laporan #${l.id} ditolak. Alasan: $catatanRiwayat"
                    else -> "Status Laporan Diperbarui" to "Laporan #${l.id} mendapat catatan progres baru."
                }
                kirimNotifikasi(l.idPelapor, "Laporan", judul, isi, l.id)
            }
            onSelesai(berhasil)
        }
    }

    fun pesanWhatsApp(l: Laporan, namaVendor: String, catatan: String): String = buildString {
        append("Halo $namaVendor, berikut laporan kerusakan fasilitas yang perlu ditindaklanjuti. ")
        append("Mohon konfirmasi penanganannya. Terima kasih.\n\n")
        append("Nomor: #${l.id}\n")
        append("Judul: ${l.judul}\n")
        append("Kategori: ${l.kategori}\n")
        append("Lokasi: ${l.lokasi}\n")
        append("Deskripsi: ${l.deskripsi.ifBlank { "-" }}")
        if (catatan.isNotBlank()) append("\nCatatan: $catatan")
    }

    fun tautanWhatsApp(wa: String, pesan: String): String =
        "https://wa.me/62${wa.filter { it.isDigit() }.trimStart('0')}?text=" + URLEncoder.encode(pesan, "UTF-8")

    private val vendorBawaan = listOf(
        Triple("CV Sejuk Teknik", "Jalan Gatot Subroto No. 45 E", "81234567890"),
        Triple("Terang Jaya Listrik", "Jalan Sisingamangaraja No. 12", "81322224455"),
        Triple("Net Solusi Prima", "Jalan Dr. Mansur No. 8", "82198765432"),
        Triple("Bersih Mandiri", "Jalan Setia Budi No. 21", "85711002233")
    )

    private fun isiVendorAwalJikaKosong() {
        db.collection("vendor").limit(1).get()
            .addOnSuccessListener { hasil ->
                if (!hasil.isEmpty) return@addOnSuccessListener
                val batch = db.batch()
                vendorBawaan.forEach { (nama, alamat, wa) ->
                    batch.set(db.collection("vendor").document(), mapOf("nama" to nama, "alamat" to alamat, "wa" to wa, "aktif" to true))
                }
                batch.commit()
                    .addOnSuccessListener { Log.d(TAG, "ADMIN: ${vendorBawaan.size} vendor bawaan ditambahkan") }
                    .addOnFailureListener { Log.e(TAG, "ADMIN: gagal menambah vendor bawaan", it) }
            }
    }

    fun simpanVendor(
        id: String,
        nama: String,
        alamat: String,
        wa: String,
        aktif: Boolean,
        onSelesai: (Boolean) -> Unit
    ) {
        val dok = if (id.isBlank()) db.collection("vendor").document() else db.collection("vendor").document(id)
        hasil(dok.set(mapOf("nama" to nama, "alamat" to alamat, "wa" to wa, "aktif" to aktif)), "simpan vendor") { berhasil ->
            if (berhasil && id.isNotBlank()) {
                val batch = db.batch()
                laporan.filter { it.idVendor == id }.forEach {
                    batch.update(db.collection("laporan").document(it.id), mapOf("namaVendor" to nama, "waVendor" to wa))
                }
                batch.commit()
            }
            onSelesai(berhasil)
        }
    }

    fun hapusVendor(id: String, onSelesai: (Boolean) -> Unit) =
        hasil(db.collection("vendor").document(id).delete(), "hapus vendor", onSelesai)

    fun ubahPengguna(
        uid: String,
        nama: String,
        nomorIdentitas: String,
        peran: Peran,
        aktif: Boolean,
        onSelesai: (Boolean) -> Unit
    ) = hasil(
        db.collection("users").document(uid).update(
            mapOf(
                "nama" to nama,
                "nomorIdentitas" to nomorIdentitas,
                "jenisPengguna" to peran.label,
                "aktif" to aktif
            )
        ),
        "ubah pengguna $uid",
        onSelesai
    )

    fun hapusPengguna(uid: String, onSelesai: (Boolean) -> Unit) =
        hasil(db.collection("users").document(uid).delete(), "hapus pengguna $uid", onSelesai)

    fun kirimResetSandi(email: String, onSelesai: (Boolean) -> Unit) =
        hasil(FirebaseAuth.getInstance().sendPasswordResetEmail(email), "kirim reset sandi $email", onSelesai)

    fun buatPengguna(
        context: Context,
        nama: String,
        nomorIdentitas: String,
        email: String,
        sandi: String,
        peran: Peran,
        aktif: Boolean,
        onSelesai: (String?) -> Unit
    ) {
        val namaApp = "sigap_buat_akun"
        val appKedua = FirebaseApp.getApps(context).firstOrNull { it.name == namaApp }
            ?: FirebaseApp.initializeApp(context, FirebaseApp.getInstance().options, namaApp)
        val authKedua = FirebaseAuth.getInstance(appKedua)

        authKedua.createUserWithEmailAndPassword(email, sandi)
            .addOnSuccessListener { hasilBuat ->
                val userBaru = hasilBuat.user
                if (userBaru == null) {
                    onSelesai("Gagal membuat akun. Coba lagi.")
                    return@addOnSuccessListener
                }
                userBaru.sendEmailVerification().addOnCompleteListener { authKedua.signOut() }
                db.collection("users").document(userBaru.uid).set(
                    mapOf(
                        "nama" to nama,
                        "nomorIdentitas" to nomorIdentitas,
                        "email" to email,
                        "jenisPengguna" to peran.label,
                        "aktif" to aktif
                    )
                )
                    .addOnSuccessListener { Log.d(TAG, "ADMIN: pengguna $email dibuat"); onSelesai(null) }
                    .addOnFailureListener {
                        Log.e(TAG, "ADMIN: profil $email gagal disimpan", it)
                        onSelesai("Akun dibuat, tetapi profil gagal disimpan.")
                    }
            }
            .addOnFailureListener {
                Log.e(TAG, "ADMIN: gagal membuat akun $email", it)
                onSelesai(
                    when (it) {
                        is FirebaseAuthUserCollisionException -> "Email sudah terdaftar"
                        is FirebaseAuthWeakPasswordException -> "Kata sandi terlalu lemah"
                        else -> "Gagal membuat akun. Periksa email dan koneksi internet."
                    }
                )
            }
    }

    fun tandaiDibaca(id: String) {
        db.collection("kritikSaran").document(id).update("sudahDibaca", true)
    }

    fun balasMasukan(m: KritikSaran, balasan: String, onSelesai: (Boolean) -> Unit) {
        val waktu = System.currentTimeMillis()
        val data = mutableMapOf<String, Any>(
            "balasan" to balasan,
            "waktuBalasan" to waktu,
            "sudahDibaca" to true
        )
        val lama = m.daftarBalasan
        data["daftarBalasan"] = if (lama.isNotEmpty() && m.daftarBalasan.size == 1 && m.balasan.isNotBlank() && lama[0].isi == m.balasan) {
            FieldValue.arrayUnion(
                mapOf("isi" to lama[0].isi, "waktu" to lama[0].waktu),
                mapOf("isi" to balasan, "waktu" to waktu)
            )
        } else {
            FieldValue.arrayUnion(mapOf("isi" to balasan, "waktu" to waktu))
        }
        hasil(
            db.collection("kritikSaran").document(m.id).update(data),
            "balas masukan ${m.id}"
        ) { berhasil ->
            if (berhasil && m.idPengirim.isNotBlank()) kirimNotifikasi(
                m.idPengirim, "Sistem", "Balasan dari Admin: ${m.subjek}", balasan
            )
            onSelesai(berhasil)
        }
    }

    fun buatPengumuman(judul: String, isi: String, onSelesai: (Boolean) -> Unit) {
        hasil(
            db.collection(KOLEKSI_NOTIFIKASI).add(
                mapOf(
                    "idPenerima" to UNTUK_SEMUA,
                    "tipe" to "Sistem",
                    "judul" to judul,
                    "isi" to isi,
                    "idLaporan" to "",
                    "tanggal" to System.currentTimeMillis()
                )
            ),
            "buat pengumuman",
            onSelesai
        )
    }

    fun hapusPengumuman(id: String, onSelesai: (Boolean) -> Unit) =
        hasil(db.collection(KOLEKSI_NOTIFIKASI).document(id).delete(), "hapus pengumuman", onSelesai)

    fun simpanFaq(id: String, pertanyaan: String, jawaban: String, onSelesai: (Boolean) -> Unit) {
        val tugas = if (id.isBlank()) {
            db.collection(KOLEKSI_FAQ).document().set(
                mapOf(
                    "pertanyaan" to pertanyaan,
                    "jawaban" to jawaban,
                    "dibuatOleh" to "admin",
                    "urutan" to ((faq.maxOfOrNull { it.urutan } ?: 0L) + 1L),
                    "tanggal" to System.currentTimeMillis()
                )
            )
        } else {
            db.collection(KOLEKSI_FAQ).document(id).update(mapOf("pertanyaan" to pertanyaan, "jawaban" to jawaban))
        }
        hasil(tugas, "simpan FAQ", onSelesai)
    }

    fun hapusFaq(id: String, onSelesai: (Boolean) -> Unit) =
        hasil(db.collection(KOLEKSI_FAQ).document(id).delete(), "hapus FAQ", onSelesai)
}