package com.kampus.sigap.model

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.kampus.sigap.notification.LocalNotification
import com.sigap.mobile.data.KOLEKSI_NOTIFIKASI
import com.sigap.mobile.data.UNTUK_SEMUA
import com.sigap.mobile.data.KritikSaran
import com.sigap.mobile.data.keKritikSaran
import com.sigap.mobile.data.model.LaporanDto
import com.sigap.mobile.data.model.RiwayatDto
import com.sigap.mobile.data.model.barisRiwayat
import com.sigap.mobile.data.model.semuaFoto
import com.sigap.mobile.data.model.LaporanStatus
import com.sigap.mobile.data.kirimNotifikasi

private const val TAG = "SIGAP_FIREBASE"

object UserData {

    var userName by mutableStateOf("")
        private set
    var userId by mutableStateOf("")
        private set
    var userEmail by mutableStateOf("")
        private set
    var fotoProfil by mutableStateOf("")
        private set
    var notifikasiAktif by mutableStateOf(true)
        private set

    val categories = listOf("AC", "Lampu", "Plafon", "Meja", "Kursi", "Jaringan", "Sanitasi", "Lainnya")
    val userTypes = listOf("Mahasiswa", "Dosen", "Staff")

    val reports = mutableStateListOf<Report>()
    val masukanSaya = mutableStateListOf<KritikSaran>()

    private var listenerLaporan: ListenerRegistration? = null
    private var listenerProfil: ListenerRegistration? = null
    private var listenerNotifPribadi: ListenerRegistration? = null
    private var listenerNotifSemua: ListenerRegistration? = null
    private var listenerMasukan: ListenerRegistration? = null

    private val EMAIL_ADMIN = listOf("admin@sigap.com")

    init {
        runCatching {
            FirebaseAuth.getInstance().addAuthStateListener { auth ->
                mulai(auth.currentUser?.uid)
            }
        }
    }

    private fun mulai(uid: String?) {
        listenerLaporan?.remove()
        listenerProfil?.remove()
        listenerNotifPribadi?.remove()
        listenerNotifSemua?.remove()
        listenerMasukan?.remove()
        reports.clear()
        masukanSaya.clear()
        userName = ""
        userId = ""
        userEmail = ""
        fotoProfil = ""
        notifikasiAktif = true
        if (uid == null) {
            Log.d(TAG, "USER: belum login / sudah logout")
            return
        }
        Log.d(TAG, "USER: login dengan uid = $uid")

        val db = FirebaseFirestore.getInstance()

        listenerProfil = db.collection("users").document(uid)
            .addSnapshotListener { doc, error ->
                if (error != null) {
                    Log.e(TAG, "USER: gagal baca profil", error)
                    return@addSnapshotListener
                }
                if (doc == null) return@addSnapshotListener
                Log.d(TAG, "USER: profil terbaca, ada data = ${doc.exists()}")
                userName = doc.getString("nama").orEmpty()
                userId = doc.getString("nomorIdentitas").orEmpty()
                userEmail = doc.getString("email").orEmpty()
                fotoProfil = doc.getString("fotoProfil").orEmpty()
                notifikasiAktif = doc.getBoolean("notifikasiAktif") ?: true
                val emailAuth = FirebaseAuth.getInstance().currentUser?.email
                if (doc.exists() && emailAuth != null && emailAuth != userEmail) {
                    doc.reference.update("email", emailAuth)
                }
            }

        listenerMasukan = db.collection("kritikSaran")
            .whereEqualTo("idPengirim", uid)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    Log.e(TAG, "USER: gagal baca masukan", error)
                    return@addSnapshotListener
                }
                if (snap == null) return@addSnapshotListener
                masukanSaya.clear()
                masukanSaya.addAll(snap.documents.map { it.keKritikSaran() }.sortedByDescending { it.tanggal })
            }

        val email = FirebaseAuth.getInstance().currentUser?.email
        if (email !in EMAIL_ADMIN) {
            listenerNotifPribadi = pantauNotifikasi(
                db.collection(KOLEKSI_NOTIFIKASI).whereEqualTo("idPenerima", uid)
            )
            listenerNotifSemua = pantauNotifikasi(
                db.collection(KOLEKSI_NOTIFIKASI).whereEqualTo("idPenerima", UNTUK_SEMUA)
            )
        }

        listenerLaporan = db.collection("laporan")
            .whereEqualTo("idPelapor", uid)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    Log.e(TAG, "USER: gagal baca laporan", error)
                    return@addSnapshotListener
                }
                if (snap == null) return@addSnapshotListener
                Log.d(TAG, "USER: laporan terbaca, jumlah = ${snap.size()}")
                val list = snap.toObjects(LaporanDto::class.java)
                    .sortedByDescending { it.tanggal }
                    .map { it.toReport() }
                reports.clear()
                reports.addAll(list)
            }
    }

    fun gantiFotoProfil(fotoBase64: String, onSelesai: (Boolean) -> Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null || fotoBase64.isBlank()) {
            onSelesai(false)
            return
        }
        FirebaseFirestore.getInstance().collection("users").document(uid)
            .update("fotoProfil", fotoBase64)
            .addOnSuccessListener {
                Log.d(TAG, "USER: foto profil tersimpan")
                onSelesai(true)
            }
            .addOnFailureListener {
                Log.e(TAG, "USER: foto profil gagal disimpan", it)
                onSelesai(false)
            }
    }

    fun ubahProfil(nama: String, nomorIdentitas: String, onSelesai: (Boolean) -> Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            onSelesai(false)
            return
        }
        FirebaseFirestore.getInstance().collection("users").document(uid)
            .update(mapOf("nama" to nama, "nomorIdentitas" to nomorIdentitas))
            .addOnSuccessListener {
                Log.d(TAG, "USER: profil diubah")
                onSelesai(true)
            }
            .addOnFailureListener {
                Log.e(TAG, "USER: profil gagal diubah", it)
                onSelesai(false)
            }
    }

    fun ubahEmail(sandi: String, emailBaru: String, onSelesai: (String?) -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        val emailLama = user?.email
        if (user == null || emailLama == null) {
            onSelesai("Sesi berakhir. Silakan masuk kembali.")
            return
        }
        user.reauthenticate(EmailAuthProvider.getCredential(emailLama, sandi))
            .addOnSuccessListener {
                user.verifyBeforeUpdateEmail(emailBaru)
                    .addOnSuccessListener {
                        Log.d(TAG, "USER: tautan ganti email dikirim ke $emailBaru")
                        onSelesai(null)
                    }
                    .addOnFailureListener {
                        Log.e(TAG, "USER: gagal kirim tautan ganti email", it)
                        onSelesai("Gagal mengirim tautan. Pastikan email baru benar dan belum dipakai akun lain.")
                    }
            }
            .addOnFailureListener {
                Log.e(TAG, "USER: kata sandi salah saat ganti email", it)
                onSelesai(
                    if (it is FirebaseAuthInvalidCredentialsException) "Kata sandi salah"
                    else "Gagal memeriksa kata sandi. Periksa koneksi internet."
                )
            }
    }

    private fun pantauNotifikasi(query: Query): ListenerRegistration {
        var bacaanPertama = true
        return query.addSnapshotListener { snap, error ->
            if (error != null) {
                Log.e(TAG, "USER: gagal pantau notifikasi", error)
                return@addSnapshotListener
            }
            if (snap == null) return@addSnapshotListener
            if (bacaanPertama) {
                bacaanPertama = false
                return@addSnapshotListener
            }
            if (!notifikasiAktif) return@addSnapshotListener
            snap.documentChanges
                .filter { it.type == DocumentChange.Type.ADDED }
                .forEach { perubahan ->
                    val dok = perubahan.document
                    Log.d(TAG, "USER: notifikasi baru, tampilkan di HP: ${dok.getString("judul")}")
                    LocalNotification.tampilkan(
                        idUnik = dok.id,
                        judul = dok.getString("judul").orEmpty(),
                        isi = dok.getString("isi").orEmpty()
                    )
                }
        }
    }

    fun aturNotifikasi(aktif: Boolean) {
        notifikasiAktif = aktif
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance().collection("users").document(uid)
            .update("notifikasiAktif", aktif)
            .addOnSuccessListener { Log.d(TAG, "USER: pengaturan notifikasi = $aktif") }
            .addOnFailureListener { Log.e(TAG, "USER: gagal simpan pengaturan notifikasi", it) }
    }

    fun findReport(id: String?): Report? = reports.firstOrNull { it.id == id }

    fun editLaporan(
        id: String,
        judul: String,
        kategori: String,
        lokasi: String,
        deskripsi: String,
        fotoList: List<String>,
        onSelesai: (Boolean) -> Unit
    ) {
        val data = mutableMapOf<String, Any>(
            "judul" to judul,
            "kategori" to kategori,
            "lokasi" to lokasi,
            "deskripsi" to deskripsi
        )
        if (fotoList.isNotEmpty()) {
            data["fotoList"] = fotoList
            data["fotoBase64"] = fotoList.first()
        }
        FirebaseFirestore.getInstance().collection("laporan").document(id)
            .update(data)
            .addOnSuccessListener {
                Log.d(TAG, "USER: laporan $id berhasil diubah")
                onSelesai(true)
            }
            .addOnFailureListener {
                Log.e(TAG, "USER: laporan $id gagal diubah", it)
                onSelesai(false)
            }
    }

    fun batalkanLaporan(id: String, onSelesai: (Boolean) -> Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        FirebaseFirestore.getInstance().collection("laporan").document(id)
            .update(
                mapOf(
                    "status" to LaporanStatus.Dibatalkan.name,
                    "waktuDibatalkan" to System.currentTimeMillis(),
                    "riwayat" to FieldValue.arrayUnion(barisRiwayat(LaporanStatus.Dibatalkan, "Laporan dibatalkan oleh pelapor."))
                )
            )
            .addOnSuccessListener {
                Log.d(TAG, "USER: laporan $id dibatalkan")
                if (uid != null) {
                    kirimNotifikasi(
                        idPenerima = uid,
                        tipe = "Laporan",
                        judul = "Laporan Dibatalkan",
                        isi = "Laporan #$id telah kamu batalkan.",
                        idLaporan = id
                    )
                }
                onSelesai(true)
            }
            .addOnFailureListener {
                Log.e(TAG, "USER: laporan $id gagal dibatalkan", it)
                onSelesai(false)
            }
    }

    fun kirimFeedback(id: String, rating: Int, komentar: String, onSelesai: (Boolean) -> Unit) {
        FirebaseFirestore.getInstance().collection("laporan").document(id)
            .update(
                mapOf(
                    "rating" to rating.toLong(),
                    "komentarFeedback" to komentar
                )
            )
            .addOnSuccessListener {
                Log.d(TAG, "USER: feedback laporan $id tersimpan")
                onSelesai(true)
            }
            .addOnFailureListener {
                Log.e(TAG, "USER: feedback laporan $id gagal disimpan", it)
                onSelesai(false)
            }
    }

    fun kirimKritikSaran(subjek: String, isi: String, jenis: String, onSelesai: (Boolean) -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            onSelesai(false)
            return
        }
        FirebaseFirestore.getInstance().collection("kritikSaran")
            .add(
                mapOf(
                    "jenis" to jenis,
                    "subjek" to subjek,
                    "isi" to isi,
                    "idPengirim" to user.uid,
                    "namaPengirim" to userName,
                    "emailPengirim" to (user.email ?: ""),
                    "nomorPengirim" to userId,
                    "sudahDibaca" to false,
                    "tanggal" to System.currentTimeMillis()
                )
            )
            .addOnSuccessListener {
                Log.d(TAG, "USER: kritik dan saran tersimpan")
                onSelesai(true)
            }
            .addOnFailureListener {
                Log.e(TAG, "USER: kritik dan saran gagal disimpan", it)
                onSelesai(false)
            }
    }

    fun akunGoogle(): Boolean {
        val user = FirebaseAuth.getInstance().currentUser ?: return false
        val penyedia = user.providerData.map { it.providerId }
        return "google.com" in penyedia && "password" !in penyedia
    }

    fun ubahKataSandi(lama: String, baru: String, onSelesai: (String?) -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        val email = user?.email
        if (user == null || email == null) {
            onSelesai("Sesi berakhir. Silakan masuk kembali.")
            return
        }
        val kredensial = EmailAuthProvider.getCredential(email, lama)
        user.reauthenticate(kredensial)
            .addOnSuccessListener {
                user.updatePassword(baru)
                    .addOnSuccessListener {
                        Log.d(TAG, "USER: kata sandi berhasil diubah")
                        onSelesai(null)
                    }
                    .addOnFailureListener {
                        Log.e(TAG, "USER: kata sandi gagal diubah", it)
                        onSelesai("Kata sandi gagal diubah. Coba lagi.")
                    }
            }
            .addOnFailureListener {
                Log.e(TAG, "USER: kata sandi lama salah", it)
                onSelesai(
                    if (it is FirebaseAuthInvalidCredentialsException) "Kata sandi saat ini salah"
                    else "Gagal memeriksa kata sandi. Periksa koneksi internet."
                )
            }
    }

    fun buatKataSandi(baru: String, onSelesai: (String?) -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        val email = user?.email
        if (user == null || email == null) {
            onSelesai("Sesi berakhir. Silakan masuk kembali.")
            return
        }
        user.linkWithCredential(EmailAuthProvider.getCredential(email, baru))
            .addOnSuccessListener {
                Log.d(TAG, "USER: kata sandi ditambahkan ke akun Google")
                onSelesai(null)
            }
            .addOnFailureListener {
                Log.e(TAG, "USER: gagal menambahkan kata sandi", it)
                onSelesai(
                    if (it is FirebaseAuthRecentLoginRequiredException)
                        "Demi keamanan, keluar lalu masuk lagi dengan Google, kemudian coba lagi."
                    else "Kata sandi gagal disimpan. Coba lagi."
                )
            }
    }

    fun addReport(report: Report, onSelesai: (Boolean) -> Unit = {}) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Log.e(TAG, "USER: gagal kirim laporan, belum login")
            onSelesai(false)
            return
        }

        val dto = LaporanDto(
            id = report.id,
            judul = report.title,
            lokasi = report.fullLocation,
            kategori = report.category,
            deskripsi = report.description,
            status = LaporanStatus.MenungguVerifikasi.name,
            fotoBase64 = report.fotoList.firstOrNull() ?: report.fotoBase64,
            fotoList = report.fotoList,
            idPelapor = user.uid,
            namaPelapor = userName.ifBlank { user.email.orEmpty() },
            tanggal = System.currentTimeMillis(),
            riwayat = listOf(
                RiwayatDto(LaporanStatus.MenungguVerifikasi.name, System.currentTimeMillis(), "Laporan berhasil dikirim.")
            )
        )
        Log.d(TAG, "USER: mengirim laporan ${report.id}, jumlah foto = ${report.fotoList.size}")

        FirebaseFirestore.getInstance()
            .collection("laporan")
            .document(report.id)
            .set(dto)
            .addOnSuccessListener {
                Log.d(TAG, "USER: laporan ${report.id} TERSIMPAN")
                kirimNotifikasi(
                    idPenerima = user.uid,
                    tipe = "Laporan",
                    judul = "Laporan Terkirim",
                    isi = "Laporan #${report.id} berhasil dikirim dan sedang menunggu verifikasi admin.",
                    idLaporan = report.id
                )
                onSelesai(true)
            }
            .addOnFailureListener {
                Log.e(TAG, "USER: laporan ${report.id} GAGAL disimpan", it)
                onSelesai(false)
            }
    }
}

private fun LaporanDto.toReport(): Report {
    val bagian = lokasi.split(", ").takeLast(3)
    return Report(
        id = id,
        title = judul,
        building = bagian.getOrElse(0) { "" },
        floor = bagian.getOrElse(1) { "" },
        room = bagian.getOrElse(2) { "" },
        lokasiLengkap = lokasi,
        fotoBukti = fotoBukti,
        category = kategori,
        description = deskripsi,
        status = when (status) {
            LaporanStatus.Diproses.name -> ReportStatus.Processed
            LaporanStatus.Selesai.name -> ReportStatus.Done
            LaporanStatus.Ditolak.name -> ReportStatus.Rejected
            LaporanStatus.Dibatalkan.name -> ReportStatus.Cancelled
            else -> ReportStatus.Waiting
        },
        fotoBase64 = fotoBase64,
        tanggal = tanggal,
        waktuDiproses = waktuDiproses,
        waktuSelesai = waktuSelesai,
        waktuDitolak = waktuDitolak,
        waktuDibatalkan = waktuDibatalkan,
        tanggapan = tanggapan,
        alasanPenolakan = alasanPenolakan,
        rating = rating,
        fotoList = semuaFoto(fotoList, fotoBase64),
        riwayat = riwayat.sortedBy { it.waktu }
    )
}