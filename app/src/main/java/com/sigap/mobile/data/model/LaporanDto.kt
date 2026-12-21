package com.sigap.mobile.data.model

data class LaporanDto(
    val id: String = "",
    val judul: String = "",
    val lokasi: String = "",
    val kategori: String = "",
    val deskripsi: String = "",
    val status: String = LaporanStatus.MenungguVerifikasi.name,
    val fotoUrl: String = "",
    val fotoBase64: String = "",
    val tanggapan: String = "",
    val alasanPenolakan: String = "",
    val idPelapor: String = "",
    val namaPelapor: String = "",
    val tanggal: Long = 0L,
    val waktuDiproses: Long = 0L,
    val waktuSelesai: Long = 0L,
    val waktuDitolak: Long = 0L,
    val waktuDibatalkan: Long = 0L,
    val rating: Long = 0L,
    val komentarFeedback: String = "",
    val idVendor: String = "",
    val namaVendor: String = "",
    val waVendor: String = "",
    val catatanVendor: String = "",
    val fotoBukti: String = "",
    val fotoList: List<String> = emptyList(),
    val riwayat: List<RiwayatDto> = emptyList()
)

data class RiwayatDto(
    val status: String = "",
    val waktu: Long = 0L,
    val catatan: String = ""
)

fun barisRiwayat(status: LaporanStatus, catatan: String): Map<String, Any> = mapOf(
    "status" to status.name,
    "waktu" to System.currentTimeMillis(),
    "catatan" to catatan
)

fun semuaFoto(fotoList: List<String>, fotoBase64: String): List<String> =
    fotoList.filter { it.isNotBlank() }.ifEmpty { listOf(fotoBase64).filter { it.isNotBlank() } }

fun LaporanDto.toLaporan() = Laporan(
    id = id,
    judul = judul,
    lokasi = lokasi,
    status = runCatching { LaporanStatus.valueOf(status) }
        .getOrDefault(LaporanStatus.MenungguVerifikasi),
    kategori = kategori,
    deskripsi = deskripsi,
    fotoBase64 = fotoBase64,
    idPelapor = idPelapor,
    namaPelapor = namaPelapor,
    tanggal = tanggal,
    waktuDiproses = waktuDiproses,
    waktuSelesai = waktuSelesai,
    waktuDitolak = waktuDitolak,
    waktuDibatalkan = waktuDibatalkan,
    tanggapan = tanggapan,
    alasanPenolakan = alasanPenolakan,
    rating = rating,
    komentarFeedback = komentarFeedback,
    idVendor = idVendor,
    namaVendor = namaVendor,
    waVendor = waVendor,
    catatanVendor = catatanVendor,
    fotoBukti = fotoBukti,
    fotoList = semuaFoto(fotoList, fotoBase64),
    riwayat = riwayat.sortedBy { it.waktu }
)