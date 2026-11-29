package com.sigap.mobile.data.model

// Status disimpan sebagai nama enum LaporanStatus, misalnya "MenungguVerifikasi".
// Semua field punya nilai default supaya Firestore bisa membaca ke class ini.
data class LaporanDto(
    val id: String = "",
    val judul: String = "",
    val lokasi: String = "",
    val kategori: String = "",
    val deskripsi: String = "",
    val status: String = LaporanStatus.MenungguVerifikasi.name,
    val prioritas: String = "",          // diisi admin saat verifikasi (Rendah/Sedang/Tinggi)
    val fotoUrl: String = "",
    val tanggapan: String = "",
    val alasanPenolakan: String = "",
    val idPelapor: String = "",
    val namaPelapor: String = "",
    val tanggal: Long = 0L
)


fun LaporanDto.toLaporan() = Laporan(
    id = id,
    judul = judul,
    lokasi = lokasi,
    status = runCatching { LaporanStatus.valueOf(status) }
        .getOrDefault(LaporanStatus.MenungguVerifikasi),
    kategori = kategori,
    deskripsi = deskripsi
)