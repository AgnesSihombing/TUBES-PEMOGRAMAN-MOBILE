package com.sigap.mobile.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.model.ReportStatus
import com.kampus.sigap.ui.components.SigapOutlinedButton
import com.kampus.sigap.ui.components.SigapPrimaryButton
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.R
import com.sigap.mobile.data.model.LaporanStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ===================== BOTTOM BAR ADMIN =====================

enum class AdminTab(val label: String) { Beranda("Beranda"), Laporan("Laporan"), Kelola("Kelola") }

@Composable
fun AdminBottomBar(selected: AdminTab?, onSelect: (AdminTab) -> Unit) {
    Surface(color = SigapSurface, shadowElevation = 16.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(76.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AdminTab.entries.forEach { tab ->
                val aktif = tab == selected
                val ikon: Painter = when (tab) {
                    AdminTab.Beranda -> painterResource(R.drawable.ic_nav_home)
                    AdminTab.Laporan -> painterResource(R.drawable.ic_nav_report)
                    AdminTab.Kelola -> rememberVectorPainter(Icons.Outlined.GridView)
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (aktif) SigapTint else Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelect(tab) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(ikon, tab.label, tint = SigapPrimaryDark, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            tab.label,
                            fontSize = 12.sp,
                            fontWeight = if (aktif) FontWeight.Bold else FontWeight.Medium,
                            color = if (aktif) SigapPrimary else SigapText
                        )
                    }
                }
            }
        }
    }
}

// ===================== STATUS =====================

// Warna status admin disamakan dengan warna status di sisi user
fun LaporanStatus.keReportStatus(): ReportStatus = when (this) {
    LaporanStatus.MenungguVerifikasi -> ReportStatus.Waiting
    LaporanStatus.Diproses -> ReportStatus.Processed
    LaporanStatus.Selesai -> ReportStatus.Done
    LaporanStatus.Ditolak -> ReportStatus.Rejected
    LaporanStatus.Dibatalkan -> ReportStatus.Cancelled
}

@Composable
fun ChipStatus(status: LaporanStatus) {
    val s = status.keReportStatus()
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(s.background)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(s.label, color = s.foreground, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

// Label kecil berwarna, misalnya "Mahasiswa", "Staff", "Belum dibaca"
@Composable
fun ChipLabel(teks: String, latar: Color, warna: Color) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(latar)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(teks, color = warna, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ===================== ISIAN =====================

@Composable
fun KotakCari(nilai: String, onUbah: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = SigapTextMuted) },
        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = SigapPrimary) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SigapPrimary,
            unfocusedBorderColor = SigapBorder,
            focusedContainerColor = SigapFieldBg,
            unfocusedContainerColor = SigapFieldBg,
            cursorColor = SigapPrimary
        )
    )
}

// Kolom isian sederhana dengan gaya SIGAP
@Composable
fun IsianTeks(
    nilai: String,
    onUbah: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    satuBaris: Boolean = true,
    angka: Boolean = false,
    aktif: Boolean = true
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = SigapTextMuted) },
        singleLine = satuBaris,
        enabled = aktif,
        keyboardOptions = KeyboardOptions(keyboardType = if (angka) KeyboardType.Number else KeyboardType.Text),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SigapPrimary,
            unfocusedBorderColor = SigapBorder,
            focusedContainerColor = SigapFieldBg,
            unfocusedContainerColor = SigapFieldBg,
            disabledContainerColor = SigapFieldBg,
            disabledBorderColor = SigapBorder,
            disabledTextColor = SigapTextMuted,
            cursorColor = SigapPrimary
        )
    )
}

// Label isian, dengan bintang merah kalau wajib
@Composable
fun LabelIsian(teks: String, wajib: Boolean = false) {
    Spacer(Modifier.height(16.dp))
    Text(
        buildAnnotatedString {
            append(teks)
            if (wajib) withStyle(SpanStyle(color = SigapError)) { append(" *") }
        },
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = SigapText
    )
    Spacer(Modifier.height(8.dp))
}

@Composable
fun TeksBantuan(teks: String) {
    Text(teks, fontSize = 12.sp, color = SigapTextMuted, lineHeight = 17.sp, modifier = Modifier.padding(top = 8.dp))
}

// ===================== TOMBOL =====================

// Tombol kecil "+ Tambah" di kanan atas
@Composable
fun TombolTambah(onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SigapGradient)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("Tambah", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

// Dua tombol di bawah form: Batal dan Simpan
@Composable
fun TombolBatalSimpan(
    onBatal: () -> Unit,
    onSimpan: () -> Unit,
    aktif: Boolean,
    teksSimpan: String = "Simpan"
) {
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SigapOutlinedButton("Batal", onBatal, Modifier.weight(1f))
        SigapPrimaryButton(teksSimpan, onSimpan, Modifier.weight(1f), enabled = aktif)
    }
}

// ===================== KARTU DAFTAR =====================

// Kartu untuk daftar fakultas, gedung, dan ruangan: judul, keterangan, tombol ubah dan hapus
@Composable
fun KartuData(
    judul: String,
    keterangan: String,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    onBuka: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, SigapBorder, shape)
            .background(SigapSurface)
            .then(if (onBuka != null) Modifier.clickable(onClick = onBuka) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(judul, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Spacer(Modifier.height(2.dp))
            Text(keterangan, fontSize = 13.sp, color = SigapTextMuted)
        }
        TombolIkonBulat(Icons.Outlined.EditNote, SigapTint, SigapPrimary, "Ubah", onUbah)
        Spacer(Modifier.width(8.dp))
        TombolIkonBulat(Icons.Outlined.Delete, Color(0xFFFDE2E3), SigapError, "Hapus", onHapus)
        if (onBuka != null) {
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SigapText)
        }
    }
}

@Composable
private fun TombolIkonBulat(
    ikon: androidx.compose.ui.graphics.vector.ImageVector,
    latar: Color,
    warna: Color,
    keterangan: String,
    onClick: () -> Unit
) {
    Box(
        Modifier.size(34.dp).clip(CircleShape).background(latar).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(ikon, keterangan, tint = warna, modifier = Modifier.size(20.dp))
    }
}

// Lingkaran berisi inisial nama, misalnya "MS"
@Composable
fun AvatarInisial(nama: String, ukuran: Int = 48) {
    Box(
        Modifier.size(ukuran.dp).clip(CircleShape).background(SigapTint),
        contentAlignment = Alignment.Center
    ) {
        Text(inisial(nama), fontSize = (ukuran / 3).sp, fontWeight = FontWeight.Bold, color = SigapPrimaryDark)
    }
}

fun inisial(nama: String): String =
    nama.trim().split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

// ===================== LEMBAR KONFIRMASI HAPUS =====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LembarHapus(judul: String, pesan: String, onHapus: () -> Unit, onBatal: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onBatal,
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
                Modifier.size(60.dp).clip(CircleShape).background(Color(0xFFFDE2E3)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Delete, null, tint = SigapError, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(judul, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = SigapText, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(pesan, fontSize = 14.sp, color = SigapTextMuted, textAlign = TextAlign.Center, lineHeight = 20.sp)
            Spacer(Modifier.height(20.dp))
            TombolMerah("Ya, hapus", onHapus, Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            SigapOutlinedButton("Batal", onBatal, Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun TombolMerah(teks: String, onClick: () -> Unit, modifier: Modifier = Modifier, aktif: Boolean = true) {
    Box(
        modifier
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (aktif) SigapError else SigapDisabled)
            .clickable(enabled = aktif, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(teks, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

// ===================== WAKTU =====================

private val INDONESIA = Locale("id", "ID")

// "6 Des 2026 • 09.41"
fun formatTanggalTitik(waktu: Long): String =
    if (waktu <= 0L) "" else SimpleDateFormat("d MMM yyyy '•' HH.mm", INDONESIA).format(Date(waktu))

// "8 Nov 2026, 10.30"
fun formatTanggalKoma(waktu: Long): String =
    if (waktu <= 0L) "" else SimpleDateFormat("d MMM yyyy, HH.mm", INDONESIA).format(Date(waktu))

// "5 mnt lalu", "1 jam lalu", "2 hari lalu"
fun waktuLalu(waktu: Long): String {
    if (waktu <= 0L) return ""
    val menit = (System.currentTimeMillis() - waktu) / 60_000L
    return when {
        menit < 1 -> "Baru saja"
        menit < 60 -> "$menit mnt lalu"
        menit < 60 * 24 -> "${menit / 60} jam lalu"
        else -> "${menit / (60 * 24)} hari lalu"
    }
}