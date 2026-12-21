package com.kampus.sigap.ui.screens.report

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.HighlightOff
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.model.Report
import com.kampus.sigap.model.ReportStatus
import com.kampus.sigap.model.UserData
import com.kampus.sigap.ui.components.*
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.model.LaporanStatus
import com.sigap.mobile.data.rememberBase64Bitmap
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val WarnaAbu = Color(0xFFCBD5DC)

@Composable
fun ReportDetailScreen(
    reportId: String,
    onBack: () -> Unit,
    onTabClick: (BottomTab) -> Unit,
    onAddClick: () -> Unit,
    onEdit: () -> Unit = {},
    onFeedback: () -> Unit = {},
    onKembaliKeLaporan: () -> Unit = onBack
) {
    val report = UserData.findReport(reportId)
    var tampilBatal by remember { mutableStateOf(false) }
    var membatalkan by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Detail Laporan", onBack) },
        bottomBar = { SigapBottomBar(BottomTab.Reports, onTabClick, onAddClick) }
    ) { padding ->
        if (report == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Laporan tidak ditemukan", color = SigapTextMuted)
            }
            return@Scaffold
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "#${report.id}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SigapText,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(report.status)
            }
            Spacer(Modifier.height(18.dp))
            Text(report.title, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocationOn, null, tint = SigapPrimary)
                Spacer(Modifier.width(8.dp))
                Text(report.fullLocation, fontSize = 15.sp, color = SigapText)
            }
            Spacer(Modifier.height(16.dp))
            Row {
                Icon(Icons.Outlined.Settings, null, tint = SigapPrimary)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Kategori", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SigapText)
                    Text(report.category.ifBlank { "-" }, fontSize = 15.sp, color = SigapText)
                }
            }

            JudulBagian("Deskripsi")
            Text(report.description.ifBlank { "-" }, fontSize = 15.sp, color = SigapText, lineHeight = 22.sp)

            JudulBagian("Foto")
            BarisFoto(report.fotoList)

            if (report.status == ReportStatus.Waiting) {
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TombolGaris("Edit Laporan", SigapPrimaryDark, onEdit, Modifier.weight(1f))
                    TombolGaris("Batalkan Laporan", SigapError, { tampilBatal = true }, Modifier.weight(1f))
                }
            }

            if (report.status == ReportStatus.Cancelled) {
                Spacer(Modifier.height(20.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, SigapBorder, RoundedCornerShape(12.dp))
                        .background(SigapSurface)
                        .padding(16.dp)
                ) {
                    Text("Laporan berhasil dibatalkan", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SigapText)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Laporan ini telah dibatalkan. Tindakan ini tidak dapat dikembalikan.",
                        fontSize = 13.sp,
                        color = SigapTextMuted,
                        lineHeight = 19.sp
                    )
                }
            }

            JudulBagian("Riwayat Penanganan")
            RiwayatPenanganan(report)

            if (report.fotoBukti.isNotBlank()) {
                Text("Foto bukti penanganan", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SigapText)
                Spacer(Modifier.height(8.dp))
                BarisFoto(listOf(report.fotoBukti))
                Spacer(Modifier.height(16.dp))
            }

            when (report.status) {
                ReportStatus.Done -> {
                    Spacer(Modifier.height(8.dp))
                    if (report.rating > 0) {
                        SigapPrimaryButton("Feedback Sudah Dikirim", {}, Modifier.fillMaxWidth(), enabled = false)
                    } else {
                        SigapPrimaryButton("Beri Feedback", onFeedback, Modifier.fillMaxWidth())
                    }
                }
                ReportStatus.Cancelled -> {
                    Spacer(Modifier.height(8.dp))
                    SigapOutlinedButton("Kembali ke Laporan", onKembaliKeLaporan, Modifier.fillMaxWidth())
                }
                else -> Unit
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (tampilBatal && report != null) {
        LembarBatalkan(
            nomor = report.id,
            onBatalkan = {
                tampilBatal = false
                membatalkan = true
                UserData.batalkanLaporan(report.id) { berhasil ->
                    membatalkan = false
                    Toast.makeText(
                        context,
                        if (berhasil) "Laporan berhasil dibatalkan" else "Gagal membatalkan laporan. Coba lagi.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onTutup = { tampilBatal = false }
        )
    }

    SigapLoadingDialog(tampil = membatalkan, judul = "Membatalkan laporan...")
}

@Composable
private fun JudulBagian(teks: String) {
    Spacer(Modifier.height(22.dp))
    Text(teks, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun TombolGaris(teks: String, warna: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier
            .height(48.dp)
            .clip(shape)
            .border(1.5.dp, warna, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(teks, color = warna, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarBatalkan(nomor: String, onBatalkan: () -> Unit, onTutup: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onTutup,
        containerColor = SigapSurface,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(Color(0xFFFDE2E3)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.HighlightOff, null, tint = SigapError, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text("Batalkan laporan ini?", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
            Spacer(Modifier.height(8.dp))
            Text(
                "Laporan #$nomor akan dibatalkan. Penanganan akan dihentikan dan tindakan ini tidak dapat dikembalikan.",
                fontSize = 14.sp,
                color = SigapTextMuted,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SigapError)
                    .clickable(onClick = onBatalkan),
                contentAlignment = Alignment.Center
            ) {
                Text("Ya, batalkan laporan", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            SigapOutlinedButton("Kembali", onTutup, Modifier.fillMaxWidth())
        }
    }
}

private enum class JenisTitik { Selesai, Sekarang, Belum, Gagal, Batal }

private data class Tahap(
    val judul: String,
    val waktu: Long,
    val isi: String,
    val titik: JenisTitik,
    val labelTebal: String = ""
)

private fun tahapanDari(r: Report): List<Tahap> {
    if (r.riwayat.isNotEmpty()) return tahapanDariRiwayat(r)

    val terkirim = "Laporan berhasil dikirim."
    val diproses = "Laporan telah diverifikasi dan sedang ditangani."
    val selesai = "Laporan sudah selesai ditangani."
    fun catatan(dasar: String) = if (r.tanggapan.isBlank()) dasar else "$dasar\nCatatan admin: ${r.tanggapan}"

    return when (r.status) {
        ReportStatus.Waiting -> listOf(
            Tahap("Menunggu Verifikasi", r.tanggal, terkirim, JenisTitik.Sekarang),
            Tahap("Diproses", 0L, "", JenisTitik.Belum),
            Tahap("Selesai", 0L, "", JenisTitik.Belum)
        )
        ReportStatus.Processed, ReportStatus.InProgress -> listOf(
            Tahap("Menunggu Verifikasi", r.tanggal, terkirim, JenisTitik.Selesai),
            Tahap("Diproses", r.waktuDiproses, catatan(diproses), JenisTitik.Sekarang),
            Tahap("Selesai", 0L, "", JenisTitik.Belum)
        )
        ReportStatus.Done -> listOf(
            Tahap("Menunggu Verifikasi", r.tanggal, terkirim, JenisTitik.Selesai),
            Tahap("Diproses", r.waktuDiproses, diproses, JenisTitik.Selesai),
            Tahap("Selesai", r.waktuSelesai, catatan(selesai), JenisTitik.Selesai)
        )
        ReportStatus.Rejected -> listOf(
            Tahap("Menunggu Verifikasi", r.tanggal, terkirim, JenisTitik.Selesai),
            Tahap(
                "Ditolak",
                r.waktuDitolak,
                r.alasanPenolakan.ifBlank { "Laporan tidak dapat diproses." },
                JenisTitik.Gagal,
                labelTebal = "Alasan penolakan: "
            )
        )
        ReportStatus.Cancelled -> listOf(
            Tahap("Menunggu Verifikasi", r.tanggal, terkirim, JenisTitik.Sekarang),
            Tahap("Dibatalkan", r.waktuDibatalkan, "Laporan batal dikirimkan.", JenisTitik.Batal)
        )
    }
}

private fun tahapanDariRiwayat(r: Report): List<Tahap> {
    val judul = mapOf(
        LaporanStatus.MenungguVerifikasi.name to "Menunggu Verifikasi",
        LaporanStatus.Diproses.name to "Diproses",
        LaporanStatus.Selesai.name to "Selesai",
        LaporanStatus.Ditolak.name to "Ditolak",
        LaporanStatus.Dibatalkan.name to "Dibatalkan"
    )
    val hasil = r.riwayat.mapIndexed { indeks, baris ->
        val terakhir = indeks == r.riwayat.lastIndex
        val titik = when (baris.status) {
            LaporanStatus.Ditolak.name -> JenisTitik.Gagal
            LaporanStatus.Dibatalkan.name -> JenisTitik.Batal
            LaporanStatus.MenungguVerifikasi.name, LaporanStatus.Diproses.name ->
                if (terakhir) JenisTitik.Sekarang else JenisTitik.Selesai
            else -> JenisTitik.Selesai
        }
        Tahap(
            judul = judul[baris.status] ?: baris.status,
            waktu = baris.waktu,
            isi = baris.catatan.ifBlank { "-" },
            titik = titik,
            labelTebal = if (baris.status == LaporanStatus.Ditolak.name) "Alasan penolakan: " else ""
        )
    }.toMutableList()
    when (r.riwayat.last().status) {
        LaporanStatus.MenungguVerifikasi.name -> {
            hasil += Tahap("Diproses", 0L, "", JenisTitik.Belum)
            hasil += Tahap("Selesai", 0L, "", JenisTitik.Belum)
        }
        LaporanStatus.Diproses.name -> hasil += Tahap("Selesai", 0L, "", JenisTitik.Belum)
    }
    return hasil
}

private fun formatTanggal(waktu: Long): String =
    if (waktu <= 0L) "" else SimpleDateFormat("d MMM yyyy, HH.mm", Locale("id", "ID")).format(Date(waktu))

@Composable
private fun RiwayatPenanganan(report: Report) {
    val tahapan = tahapanDari(report)
    Column {
        tahapan.forEachIndexed { index, tahap ->
            val terakhir = index == tahapan.lastIndex
            val berikutnya = tahapan.getOrNull(index + 1)?.titik
            val warnaGaris = when (berikutnya) {
                JenisTitik.Selesai, JenisTitik.Sekarang -> SigapPrimary
                JenisTitik.Gagal -> SigapPrimary
                else -> WarnaAbu
            }
            Row(Modifier.height(IntrinsicSize.Min)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TitikRiwayat(tahap.titik)
                    if (!terakhir) {
                        Box(Modifier.width(2.dp).weight(1f).background(warnaGaris))
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.padding(bottom = if (terakhir) 8.dp else 28.dp)) {
                    Text(tahap.judul, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SigapText)
                    if (tahap.titik == JenisTitik.Belum) {
                        Spacer(Modifier.height(2.dp))
                        Text("-", fontSize = 15.sp, color = SigapTextMuted)
                    } else {
                        val tanggal = formatTanggal(tahap.waktu)
                        if (tanggal.isNotEmpty()) {
                            Spacer(Modifier.height(2.dp))
                            Text(tanggal, fontSize = 14.sp, color = SigapTextMuted)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            buildAnnotatedString {
                                if (tahap.labelTebal.isNotEmpty()) {
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(tahap.labelTebal) }
                                }
                                append(tahap.isi)
                            },
                            fontSize = if (tahap.titik == JenisTitik.Batal) 14.sp else 15.sp,
                            color = if (tahap.titik == JenisTitik.Batal) SigapTextMuted else SigapText,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TitikRiwayat(jenis: JenisTitik) {
    val latar = when (jenis) {
        JenisTitik.Selesai, JenisTitik.Sekarang -> SigapPrimary
        JenisTitik.Gagal -> SigapError
        JenisTitik.Belum, JenisTitik.Batal -> WarnaAbu
    }
    Box(
        Modifier.size(28.dp).clip(CircleShape).background(latar),
        contentAlignment = Alignment.Center
    ) {
        when (jenis) {
            JenisTitik.Selesai -> Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
            JenisTitik.Gagal -> Icon(Icons.Filled.Close, null, tint = Color.White, modifier = Modifier.size(18.dp))
            JenisTitik.Sekarang, JenisTitik.Belum ->
                Box(Modifier.size(10.dp).clip(CircleShape).background(Color.White))
            JenisTitik.Batal -> Unit
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ReportDetailScreenPreview() {
    SigapTheme { ReportDetailScreen("", {}, {}, {}) }
}