package com.kampus.sigap.model

import android.net.Uri
import androidx.compose.ui.graphics.Color
import com.sigap.mobile.data.model.RiwayatDto

enum class ReportStatus(val label: String, val background: Color, val foreground: Color) {
    Waiting("Menunggu Verifikasi", Color(0xFFFFF0C9), Color(0xFFE08A00)),
    Processed("Diproses", Color(0xFFDDF0FD), Color(0xFF0B87D6)),
    InProgress("Dalam Pengerjaan", Color(0xFFECE6FA), Color(0xFF7550C2)),
    Done("Selesai", Color(0xFFDDF3E4), Color(0xFF2E8B57)),
    Rejected("Ditolak", Color(0xFFFDE2E3), Color(0xFFE5484D)),
    Cancelled("Dibatalkan", Color(0xFFE5E7EB), Color(0xFF6B7280))
}

data class Report(
    val id: String,
    val title: String,
    val building: String,
    val floor: String,
    val room: String,
    val category: String,
    val description: String,
    val status: ReportStatus,
    val photos: List<Int> = emptyList(),
    val photoUris: List<Uri> = emptyList(),
    val fotoBase64: String = "",
    val tanggal: Long = 0L,
    val waktuDiproses: Long = 0L,
    val waktuSelesai: Long = 0L,
    val waktuDitolak: Long = 0L,
    val waktuDibatalkan: Long = 0L,
    val tanggapan: String = "",
    val alasanPenolakan: String = "",
    val rating: Long = 0L,
    val fotoBukti: String = "",
    val lokasiLengkap: String = "",
    val fotoList: List<String> = emptyList(),
    val riwayat: List<RiwayatDto> = emptyList()
) {
    val fullLocation: String
        get() = lokasiLengkap.ifBlank { listOf(building, floor, room).filter { it.isNotBlank() }.joinToString(", ") }

    val shortLocation: String
        get() {
            val bagian = fullLocation.split(", ")
            return when (bagian.size) {
                4 -> "${bagian[1]}, ${bagian[3]}"
                3 -> "${bagian[0]}, ${bagian[2]}"
                else -> fullLocation
            }
        }
}
