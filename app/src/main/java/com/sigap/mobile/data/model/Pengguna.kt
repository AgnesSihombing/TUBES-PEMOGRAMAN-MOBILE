package com.sigap.mobile.data.model

// idLabel = nama nomor identitas yang tampil di UI (NIM / NIP)
enum class Peran(val label: String, val idLabel: String) {
    Mahasiswa("Mahasiswa", "NIM"),
    Dosen("Dosen", "NIP"),
    Staff("Staff", "NIP")
}

// "Tenaga Kependidikan" dari data lama dianggap Staff
fun peranDari(teks: String?): Peran = when (teks) {
    "Dosen" -> Peran.Dosen
    "Staff", "Tenaga Kependidikan" -> Peran.Staff
    else -> Peran.Mahasiswa
}

data class Pengguna(
    val uid: String,                 // id dokumen di koleksi "users"
    val nama: String,
    val nomorIdentitas: String,      // NIM / NIP
    val email: String,
    val peran: Peran,
    val aktif: Boolean = true
)