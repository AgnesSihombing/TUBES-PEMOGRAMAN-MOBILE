package com.sigap.mobile.data

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

private const val TAG = "SIGAP_FIREBASE"

const val KOLEKSI_FAKULTAS = "fakultas"
const val KOLEKSI_GEDUNG = "gedung"
const val KOLEKSI_RUANGAN = "ruangan"

data class Fakultas(val id: String, val nama: String, val kode: String)

data class Gedung(
    val id: String,
    val idFakultas: String,
    val nama: String,
    val kode: String,
    val jumlahLantai: Int
)

data class Ruangan(
    val id: String,
    val idFakultas: String,
    val idGedung: String,
    val lantai: Int,
    val nama: String,
    val kode: String
)

object LocationData {

    val fakultas = mutableStateListOf<Fakultas>()
    val gedung = mutableStateListOf<Gedung>()
    val ruangan = mutableStateListOf<Ruangan>()

    private val pendengar = mutableListOf<ListenerRegistration>()

    init {
        runCatching {
            FirebaseAuth.getInstance().addAuthStateListener { auth ->
                mulai(auth.currentUser != null)
            }
        }
    }

    private fun mulai(login: Boolean) {
        pendengar.forEach { it.remove() }
        pendengar.clear()
        fakultas.clear()
        gedung.clear()
        ruangan.clear()
        if (!login) return

        val db = FirebaseFirestore.getInstance()

        pendengar += db.collection(KOLEKSI_FAKULTAS).addSnapshotListener { snap, error ->
            if (error != null) { Log.e(TAG, "LOKASI: gagal baca fakultas", error); return@addSnapshotListener }
            if (snap == null) return@addSnapshotListener
            fakultas.clear()
            fakultas.addAll(
                snap.documents.map {
                    Fakultas(it.id, it.getString("nama").orEmpty(), it.getString("kode").orEmpty())
                }.sortedBy { it.nama }
            )
        }

        pendengar += db.collection(KOLEKSI_GEDUNG).addSnapshotListener { snap, error ->
            if (error != null) { Log.e(TAG, "LOKASI: gagal baca gedung", error); return@addSnapshotListener }
            if (snap == null) return@addSnapshotListener
            gedung.clear()
            gedung.addAll(
                snap.documents.map {
                    Gedung(
                        id = it.id,
                        idFakultas = it.getString("idFakultas").orEmpty(),
                        nama = it.getString("nama").orEmpty(),
                        kode = it.getString("kode").orEmpty(),
                        jumlahLantai = (it.getLong("jumlahLantai") ?: 1L).toInt()
                    )
                }.sortedBy { it.nama }
            )
        }

        pendengar += db.collection(KOLEKSI_RUANGAN).addSnapshotListener { snap, error ->
            if (error != null) { Log.e(TAG, "LOKASI: gagal baca ruangan", error); return@addSnapshotListener }
            if (snap == null) return@addSnapshotListener
            ruangan.clear()
            ruangan.addAll(
                snap.documents.map {
                    Ruangan(
                        id = it.id,
                        idFakultas = it.getString("idFakultas").orEmpty(),
                        idGedung = it.getString("idGedung").orEmpty(),
                        lantai = (it.getLong("lantai") ?: 1L).toInt(),
                        nama = it.getString("nama").orEmpty(),
                        kode = it.getString("kode").orEmpty()
                    )
                }.sortedWith(compareBy<Ruangan> { it.lantai }.thenBy { it.nama })
            )
        }
    }

    fun cariFakultas(id: String) = fakultas.firstOrNull { it.id == id }
    fun cariGedung(id: String) = gedung.firstOrNull { it.id == id }
    fun gedungDi(idFakultas: String) = gedung.filter { it.idFakultas == idFakultas }
    fun ruanganDi(idGedung: String) = ruangan.filter { it.idGedung == idGedung }
    fun ruanganDi(idGedung: String, lantai: Int) = ruangan.filter { it.idGedung == idGedung && it.lantai == lantai }

    fun fakultasSiap(): List<Fakultas> =
        fakultas.filter { f -> ruangan.any { it.idFakultas == f.id } }.distinctBy { it.nama }
    fun gedungSiap(idFakultas: String): List<Gedung> =
        gedungDi(idFakultas).filter { g -> ruangan.any { it.idGedung == g.id } }.distinctBy { it.nama }
    fun lantaiSiap(idGedung: String): List<Int> =
        ruanganDi(idGedung).map { it.lantai }.distinct().sorted()

    fun teksLokasi(f: Fakultas, g: Gedung, lantai: Int, r: Ruangan): String {
        val bagian = mutableListOf(f.kode, g.nama)
        if (lantaiSiap(g.id).size > 1) bagian += "Lantai $lantai"
        if (ruanganDi(g.id).size > 1) bagian += r.nama
        return bagian.joinToString(", ")
    }

    fun semuaTeksLokasi(): List<String> = ruangan.mapNotNull { r ->
        val f = cariFakultas(r.idFakultas) ?: return@mapNotNull null
        val g = cariGedung(r.idGedung) ?: return@mapNotNull null
        teksLokasi(f, g, r.lantai, r)
    }.sorted()

    private val fakultasBawaan = listOf(
        "Fakultas Teknik" to "FT",
        "Fakultas Ilmu Komputer dan Teknologi Informasi" to "FASILKOM",
        "Fakultas Hukum" to "FH",
        "Fakultas Pertanian" to "FP",
        "Fakultas Kedokteran" to "FK",
        "Fakultas Kedokteran Gigi" to "FKG",
        "Fakultas Ekonomi dan Bisnis" to "FEB",
        "Fakultas Ilmu Budaya" to "FIB"
    )

    private val fasilitasUmum = listOf(
        "Gedung Pancasila (Pendopo USU)" to "GP",
        "Auditorium USU" to "AUD",
        "Perpustakaan Universitas" to "PUS",
        "Gelanggang Mahasiswa" to "GEL",
        "Pusat Bahasa USU" to "PBH",
        "Asrama Mahasiswa USU" to "ASR",
        "Wisma Internasional" to "WIS",
        "Kantong Parkir USU" to "PKR",
        "Taman USU" to "TMN"
    )

    fun isiDataAwalJikaKosong() {
        db.collection(KOLEKSI_FAKULTAS).get()
            .addOnSuccessListener { hasil ->
                if (hasil.isEmpty) {
                    val batch = db.batch()
                    fakultasBawaan.forEach { (namaFakultas, kodeFakultas) ->
                        val fakultasBaru = db.collection(KOLEKSI_FAKULTAS).document()
                        batch.set(fakultasBaru, mapOf("nama" to namaFakultas, "kode" to kodeFakultas))
                        tambahGedungBawaan(batch, fakultasBaru.id)
                    }
                    val umum = db.collection(KOLEKSI_FAKULTAS).document()
                    batch.set(umum, mapOf("nama" to "Fasilitas Umum USU", "kode" to "UMUM"))
                    tambahFasilitasUmum(batch, umum.id)
                    batch.commit()
                        .addOnSuccessListener {
                            Preferensi.fibDilengkapi = true
                            Preferensi.fasilitasUmumDilengkapi = true
                            Log.d(TAG, "LOKASI: data awal ditambahkan")
                        }
                        .addOnFailureListener { Log.e(TAG, "LOKASI: gagal menambah data awal", it) }
                } else {
                    if (!Preferensi.fibDilengkapi) pastikanArea(
                        hasil.documents, "FIB", "Ilmu Budaya", "Fakultas Ilmu Budaya",
                        { batch, id -> tambahGedungBawaan(batch, id) },
                        { Preferensi.fibDilengkapi = true }
                    )
                    if (!Preferensi.fasilitasUmumDilengkapi) pastikanArea(
                        hasil.documents, "UMUM", "Fasilitas Umum", "Fasilitas Umum USU",
                        { batch, id -> tambahFasilitasUmum(batch, id) },
                        { Preferensi.fasilitasUmumDilengkapi = true }
                    )
                }
            }
    }

    private fun pastikanArea(
        daftar: List<com.google.firebase.firestore.DocumentSnapshot>,
        kode: String,
        potonganNama: String,
        namaBaru: String,
        isi: (com.google.firebase.firestore.WriteBatch, String) -> Unit,
        selesai: () -> Unit
    ) {
        val area = daftar.firstOrNull {
            it.getString("kode").equals(kode, ignoreCase = true) ||
                    it.getString("nama").orEmpty().contains(potonganNama, ignoreCase = true)
        }
        if (area == null) {
            val batch = db.batch()
            val baru = db.collection(KOLEKSI_FAKULTAS).document()
            batch.set(baru, mapOf("nama" to namaBaru, "kode" to kode))
            isi(batch, baru.id)
            batch.commit()
                .addOnSuccessListener { selesai(); Log.d(TAG, "LOKASI: $namaBaru ditambahkan") }
                .addOnFailureListener { Log.e(TAG, "LOKASI: gagal menambah $namaBaru", it) }
            return
        }
        db.collection(KOLEKSI_GEDUNG).whereEqualTo("idFakultas", area.id).limit(1).get()
            .addOnSuccessListener { gedungArea ->
                if (!gedungArea.isEmpty) {
                    selesai()
                    return@addOnSuccessListener
                }
                val batch = db.batch()
                isi(batch, area.id)
                batch.commit()
                    .addOnSuccessListener { selesai(); Log.d(TAG, "LOKASI: isi $namaBaru ditambahkan") }
                    .addOnFailureListener { Log.e(TAG, "LOKASI: gagal melengkapi $namaBaru", it) }
            }
    }

    private fun tambahFasilitasUmum(batch: com.google.firebase.firestore.WriteBatch, idArea: String) {
        fasilitasUmum.forEach { (nama, kode) ->
            val gedungBaru = db.collection(KOLEKSI_GEDUNG).document()
            batch.set(
                gedungBaru,
                mapOf("idFakultas" to idArea, "nama" to nama, "kode" to kode, "jumlahLantai" to 1L)
            )
            batch.set(
                db.collection(KOLEKSI_RUANGAN).document(),
                mapOf(
                    "idFakultas" to idArea,
                    "idGedung" to gedungBaru.id,
                    "lantai" to 1L,
                    "nama" to "Area Utama",
                    "kode" to "${kode}-UTAMA"
                )
            )
        }
    }

    private fun tambahGedungBawaan(batch: com.google.firebase.firestore.WriteBatch, idFakultas: String) {
        listOf("A", "B", "C").forEach { huruf ->
            val gedungBaru = db.collection(KOLEKSI_GEDUNG).document()
            batch.set(
                gedungBaru,
                mapOf(
                    "idFakultas" to idFakultas,
                    "nama" to "Gedung $huruf",
                    "kode" to "G$huruf",
                    "jumlahLantai" to 3L
                )
            )
            (1..3).forEach { lantai ->
                (1..5).forEach { nomor ->
                    val kodeRuang = "$huruf${lantai}0$nomor"
                    batch.set(
                        db.collection(KOLEKSI_RUANGAN).document(),
                        mapOf(
                            "idFakultas" to idFakultas,
                            "idGedung" to gedungBaru.id,
                            "lantai" to lantai.toLong(),
                            "nama" to "Ruang $kodeRuang",
                            "kode" to "R$kodeRuang"
                        )
                    )
                }
            }
        }
    }

    private val db get() = FirebaseFirestore.getInstance()

    private fun simpan(koleksi: String, id: String, data: Map<String, Any>, onSelesai: (Boolean) -> Unit) {
        val dok = if (id.isBlank()) db.collection(koleksi).document() else db.collection(koleksi).document(id)
        dok.set(data)
            .addOnSuccessListener { Log.d(TAG, "LOKASI: $koleksi tersimpan"); onSelesai(true) }
            .addOnFailureListener { Log.e(TAG, "LOKASI: $koleksi gagal disimpan", it); onSelesai(false) }
    }

    fun simpanFakultas(id: String, nama: String, kode: String, onSelesai: (String?) -> Unit) {
        val dok = if (id.isBlank()) db.collection(KOLEKSI_FAKULTAS).document() else db.collection(KOLEKSI_FAKULTAS).document(id)
        simpan(KOLEKSI_FAKULTAS, dok.id, mapOf("nama" to nama, "kode" to kode)) { berhasil ->
            onSelesai(if (berhasil) dok.id else null)
        }
    }

    fun simpanGedung(
        id: String,
        idFakultas: String,
        nama: String,
        kode: String,
        jumlahLantai: Int,
        onSelesai: (String?) -> Unit
    ) {
        val idDok = id.ifBlank { db.collection(KOLEKSI_GEDUNG).document().id }
        simpan(
            KOLEKSI_GEDUNG, idDok,
            mapOf("idFakultas" to idFakultas, "nama" to nama, "kode" to kode, "jumlahLantai" to jumlahLantai.toLong())
        ) { berhasil ->
            if (berhasil && id.isNotBlank()) {
                val batch = db.batch()
                ruanganDi(id).filter { it.idFakultas != idFakultas }.forEach {
                    batch.update(db.collection(KOLEKSI_RUANGAN).document(it.id), "idFakultas", idFakultas)
                }
                batch.commit()
            }
            onSelesai(if (berhasil) idDok else null)
        }
    }

    fun simpanRuangan(
        id: String,
        idFakultas: String,
        idGedung: String,
        lantai: Int,
        nama: String,
        kode: String,
        onSelesai: (Boolean) -> Unit
    ) = simpan(
        KOLEKSI_RUANGAN, id,
        mapOf(
            "idFakultas" to idFakultas,
            "idGedung" to idGedung,
            "lantai" to lantai.toLong(),
            "nama" to nama,
            "kode" to kode
        ),
        onSelesai
    )

    fun hapusFakultas(id: String, onSelesai: (Boolean) -> Unit) {
        val batch = db.batch()
        batch.delete(db.collection(KOLEKSI_FAKULTAS).document(id))
        gedungDi(id).forEach { batch.delete(db.collection(KOLEKSI_GEDUNG).document(it.id)) }
        ruangan.filter { it.idFakultas == id }.forEach { batch.delete(db.collection(KOLEKSI_RUANGAN).document(it.id)) }
        batch.commit()
            .addOnSuccessListener { onSelesai(true) }
            .addOnFailureListener { Log.e(TAG, "LOKASI: gagal hapus fakultas", it); onSelesai(false) }
    }

    fun hapusGedung(id: String, onSelesai: (Boolean) -> Unit) {
        val batch = db.batch()
        batch.delete(db.collection(KOLEKSI_GEDUNG).document(id))
        ruanganDi(id).forEach { batch.delete(db.collection(KOLEKSI_RUANGAN).document(it.id)) }
        batch.commit()
            .addOnSuccessListener { onSelesai(true) }
            .addOnFailureListener { Log.e(TAG, "LOKASI: gagal hapus gedung", it); onSelesai(false) }
    }

    fun hapusRuangan(id: String, onSelesai: (Boolean) -> Unit) {
        db.collection(KOLEKSI_RUANGAN).document(id).delete()
            .addOnSuccessListener { onSelesai(true) }
            .addOnFailureListener { Log.e(TAG, "LOKASI: gagal hapus ruangan", it); onSelesai(false) }
    }
}