package com.sigap.mobile.ui.admin.dashboard

import com.kampus.sigap.ui.components.SigapKonfirmasiDialog

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CancelPresentation
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.ui.components.SigapDropdown
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.R
import com.sigap.mobile.data.AdminData
import com.sigap.mobile.data.model.Laporan
import com.sigap.mobile.data.model.LaporanStatus
import com.sigap.mobile.ui.admin.AdminBottomBar
import com.sigap.mobile.ui.admin.AdminTab
import com.sigap.mobile.ui.admin.waktuLalu
import java.util.Calendar

private val Kuning = Color(0xFFFFD166)
private val Biru = Color(0xFF6CB8E6)
private val Hijau = Color(0xFF6CCB7E)
private val Merah = Color(0xFFF08A8A)
private val Abu = Color(0xFFCBD5DC)

private val PilihanPeriode = listOf("7 Hari Terakhir", "30 Hari Terakhir", "Semua Waktu")

@Composable
fun DashboardScreen(
    onTabSelected: (AdminTab) -> Unit,
    onLaporanClick: (String) -> Unit,
    onLihatSemuaMenunggu: () -> Unit,
    onKeluar: () -> Unit
) {
    val semua = AdminData.laporan
    var periode by rememberSaveable { mutableStateOf(PilihanPeriode[0]) }
    var tanyaKeluar by remember { mutableStateOf(false) }

    fun jumlah(s: LaporanStatus) = semua.count { it.status == s }
    val menunggu = semua.filter { it.status == LaporanStatus.MenungguVerifikasi }

    if (tanyaKeluar) {
        SigapKonfirmasiDialog(
            judul = "Keluar dari akun?",
            isi = "Kamu perlu masuk lagi untuk menggunakan SIGAP.",
            teksYa = "Keluar",
            onYa = { tanyaKeluar = false; onKeluar() },
            onTutup = { tanyaKeluar = false },
            berbahaya = true
        )
    }

    Scaffold(
        containerColor = SigapBackground,
        bottomBar = { AdminBottomBar(AdminTab.Beranda, onTabSelected) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Halo, Admin 👋", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SigapText, modifier = Modifier.weight(1f))
                Image(painterResource(R.drawable.logo_sigap_hijau), "Logo SIGAP", Modifier.height(24.dp))
            }
            Spacer(Modifier.height(16.dp))

            Kartu {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFDDF3E4)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Assignment, null, tint = SigapPrimary, modifier = Modifier.size(30.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("${semua.size}", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
                        Text("Total Laporan", fontSize = 14.sp, color = SigapText)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KartuStatus("Menunggu\nVerifikasi", jumlah(LaporanStatus.MenungguVerifikasi), Color(0xFFFFF0C9), Color(0xFFE08A00), Icons.Outlined.HourglassTop, Modifier.weight(1f))
                KartuStatus("Diproses", jumlah(LaporanStatus.Diproses), Color(0xFFDDF0FD), Color(0xFF0B87D6), Icons.Outlined.Build, Modifier.weight(1f))
                KartuStatus("Selesai", jumlah(LaporanStatus.Selesai), Color(0xFFDDF3E4), Color(0xFF2E8B57), Icons.Outlined.TaskAlt, Modifier.weight(1f))
                KartuStatus("Ditolak", jumlah(LaporanStatus.Ditolak), Color(0xFFFDE2E3), Color(0xFFE5484D), Icons.Outlined.CancelPresentation, Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Perlu Diverifikasi (${menunggu.size})",
                    fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = SigapText,
                    modifier = Modifier.weight(1f)
                )
                if (menunggu.isNotEmpty()) {
                    Text(
                        "Lihat semua", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SigapPrimary,
                        modifier = Modifier.clickable(onClick = onLihatSemuaMenunggu)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            if (menunggu.isEmpty()) {
                Text("Tidak ada laporan yang menunggu verifikasi.", fontSize = 14.sp, color = SigapTextMuted)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    menunggu.take(3).forEach { KartuMenunggu(it) { onLaporanClick(it.id) } }
                }
            }
            Spacer(Modifier.height(24.dp))

            Kartu {
                Column(Modifier.padding(16.dp)) {
                    Text("Tren Laporan (7 Hari Terakhir)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SigapText)
                    Spacer(Modifier.height(12.dp))
                    GrafikTren(semua)
                }
            }
            Spacer(Modifier.height(28.dp))

            Text("Statistik Laporan", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
            Spacer(Modifier.height(12.dp))
            SigapDropdown(periode, PilihanPeriode, { periode = it }, "Pilih periode")
            Spacer(Modifier.height(20.dp))
            val batas = when (periode) {
                PilihanPeriode[0] -> System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
                PilihanPeriode[1] -> System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
                else -> 0L
            }
            StatistikDonat(semua.filter { it.tanggal >= batas })
            Spacer(Modifier.height(28.dp))

            Row(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, SigapError, RoundedCornerShape(12.dp))
                    .clickable { tanyaKeluar = true },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, null, tint = SigapError)
                Spacer(Modifier.width(8.dp))
                Text("Keluar", color = SigapError, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Kartu(isi: @Composable () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier.fillMaxWidth().clip(shape).border(1.dp, SigapBorder, shape).background(SigapSurface)
    ) { isi() }
}

@Composable
private fun KartuStatus(
    label: String,
    jumlah: Int,
    latar: Color,
    warna: Color,
    ikon: ImageVector,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier.clip(shape).border(1.dp, SigapBorder, shape).background(SigapSurface).padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.clip(RoundedCornerShape(10.dp)).background(latar).padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$jumlah", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = warna)
            Icon(ikon, null, tint = warna, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = SigapText, textAlign = TextAlign.Center, lineHeight = 13.sp)
    }
}

@Composable
private fun KartuMenunggu(l: Laporan, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SigapSurface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("#${l.id}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Text(l.judul, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Text(l.lokasiSingkat, fontSize = 14.sp, color = SigapTextMuted)
        }
        Text(waktuLalu(l.tanggal), fontSize = 12.sp, color = SigapTextMuted)
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SigapText)
    }
}

@Composable
private fun GrafikTren(semua: List<Laporan>) {
    val namaHari = listOf("MIN", "SEN", "SEL", "RAB", "KAM", "JUM", "SAB")
    val hari = (6 downTo 0).map { mundur ->
        val awal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -mundur)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val mulai = awal.timeInMillis
        val akhir = mulai + 24L * 60 * 60 * 1000
        val label = namaHari[awal.get(Calendar.DAY_OF_WEEK) - 1]
        label to semua.count { it.tanggal in mulai until akhir }
    }
    val maks = maxOf(2, hari.maxOf { it.second }).let { if (it % 2 == 0) it else it + 1 }
    val gradien = Brush.verticalGradient(listOf(Color(0xFF26A096), Color(0xFF087760)))

    Row {
        Column(Modifier.height(130.dp), verticalArrangement = Arrangement.SpaceBetween) {
            listOf(maks, maks * 2 / 3, maks / 3, 0).forEach {
                Text("$it", fontSize = 10.sp, color = SigapTextMuted)
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Canvas(Modifier.fillMaxWidth().height(130.dp)) {
                val lebarKolom = size.width / hari.size
                val lebarBatang = lebarKolom * 0.45f
                hari.forEachIndexed { i, (_, jumlah) ->
                    val tinggi = if (jumlah == 0) 2f else size.height * jumlah / maks
                    val x = i * lebarKolom + (lebarKolom - lebarBatang) / 2
                    drawRoundRect(
                        brush = if (jumlah == 0) Brush.linearGradient(listOf(Abu, Abu)) else gradien,
                        topLeft = Offset(x, size.height - tinggi),
                        size = Size(lebarBatang, tinggi),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row {
                hari.forEach { (label, _) ->
                    Text(label, fontSize = 10.sp, color = SigapTextMuted, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StatistikDonat(daftar: List<Laporan>) {
    val bagian = buildList {
        add(Triple("Menunggu Verifikasi", daftar.count { it.status == LaporanStatus.MenungguVerifikasi }, Kuning))
        add(Triple("Diproses", daftar.count { it.status == LaporanStatus.Diproses }, Biru))
        add(Triple("Selesai", daftar.count { it.status == LaporanStatus.Selesai }, Hijau))
        add(Triple("Ditolak", daftar.count { it.status == LaporanStatus.Ditolak }, Merah))
        val batal = daftar.count { it.status == LaporanStatus.Dibatalkan }
        if (batal > 0) add(Triple("Dibatalkan", batal, Abu))
    }
    val total = bagian.sumOf { it.second }

    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(210.dp)) {
            val tebal = size.width * 0.17f
            val gaya = Stroke(width = tebal)
            val kotak = Size(size.width - tebal, size.height - tebal)
            val pojok = Offset(tebal / 2, tebal / 2)
            if (total == 0) {
                drawArc(Abu, 0f, 360f, false, pojok, kotak, style = gaya)
            } else {
                var mulai = -90f
                bagian.forEach { (_, jumlah, warna) ->
                    val sapuan = 360f * jumlah / total
                    drawArc(warna, mulai, sapuan, false, pojok, kotak, style = gaya)
                    mulai += sapuan
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$total", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
            Text("Laporan", fontSize = 16.sp, color = SigapText)
        }
    }
    Spacer(Modifier.height(20.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        bagian.forEach { (label, jumlah, warna) ->
            val persen = if (total == 0) 0 else Math.round(jumlah * 100f / total)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(warna))
                Spacer(Modifier.width(10.dp))
                Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SigapText, modifier = Modifier.weight(1f))
                Text("$jumlah ($persen%)", fontSize = 14.sp, color = SigapText)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DashboardScreenPreview() {
    SigapTheme { DashboardScreen({}, {}, {}, {}) }
}