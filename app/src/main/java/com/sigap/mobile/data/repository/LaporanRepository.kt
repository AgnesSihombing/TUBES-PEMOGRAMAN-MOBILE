package com.sigap.mobile.data.repository

import com.sigap.mobile.data.model.LaporanDto
import com.sigap.mobile.data.model.LaporanStatus

//  Layar cukup memanggil fungsi ini, tanpa tahu soal Firestore.
interface LaporanRepository {
    suspend fun buatLaporan(laporan: LaporanDto): Result<String>              // mengembalikan id baru
    suspend fun getLaporanSaya(uid: String): Result<List<LaporanDto>>
    suspend fun getSemuaLaporan(status: LaporanStatus? = null): Result<List<LaporanDto>> // untuk admin
    suspend fun getLaporan(id: String): Result<LaporanDto?>
    suspend fun updateStatus(
        id: String,
        status: LaporanStatus,
        tanggapan: String = "",
        alasanPenolakan: String = "",
        prioritas: String? = null          // diisi admin saat verifikasi, null = tidak diubah
    ): Result<Unit>
}

