package com.sigap.mobile.data.model

enum class LaporanStatus(val label: String) {
    MenungguVerifikasi("Menunggu Verifikasi"),
    Diproses("Diproses"),
    Selesai("Selesai"),
    Ditolak("Ditolak"),
    Dibatalkan("Dibatalkan")
}

data class Laporan(
    val id: String,
    val judul: String,
    val lokasi: String,
    val status: LaporanStatus,
    val kategori: String = "",
    val deskripsi: String = "",
    val fotoBase64: String = "",
    val idPelapor: String = "",
    val namaPelapor: String = "",
    val tanggal: Long = 0L,
    val waktuDiproses: Long = 0L,
    val waktuSelesai: Long = 0L,
    val waktuDitolak: Long = 0L,
    val waktuDibatalkan: Long = 0L,
    val tanggapan: String = "",
    val alasanPenolakan: String = "",
    val rating: Long = 0L,
    val komentarFeedback: String = "",
    val idVendor: String = "",
    val namaVendor: String = "",
    val waVendor: String = "",
    val catatanVendor: String = "",
    val fotoBukti: String = "",
    val fotoList: List<String> = emptyList(),
    val riwayat: List<RiwayatDto> = emptyList()
) {
    val lokasiSingkat: String
        get() {
            val bagian = lokasi.split(", ")
            return when (bagian.size) {
                4 -> "${bagian[1]}, ${bagian[3]}"
                3 -> "${bagian[0]}, ${bagian[2]}"
                else -> lokasi
            }
        }
}