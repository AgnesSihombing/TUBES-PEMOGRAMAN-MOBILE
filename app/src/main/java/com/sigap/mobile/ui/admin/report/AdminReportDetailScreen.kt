package com.sigap.mobile.ui.admin.report

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.ui.components.BarisFoto
import com.kampus.sigap.ui.components.SigapLoadingDialog
import com.kampus.sigap.ui.components.SigapPrimaryButton
import com.kampus.sigap.ui.components.SigapOutlinedButton
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.AdminData
import com.sigap.mobile.data.model.LaporanStatus
import com.sigap.mobile.data.model.RiwayatDto
import com.sigap.mobile.ui.admin.*

fun bukaWhatsApp(context: Context, wa: String, pesan: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AdminData.tautanWhatsApp(wa, pesan))))
    } catch (e: Exception) {
        Toast.makeText(context, "WhatsApp tidak dapat dibuka", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun AdminReportDetailScreen(
    id: String,
    onBack: () -> Unit,
    onTabSelected: (AdminTab) -> Unit,
    onTugaskanVendor: () -> Unit,
    onPerbaruiStatus: () -> Unit,
    onLihatFeedback: () -> Unit
) {
    val l = AdminData.cariLaporan(id)
    val context = LocalContext.current
    var tampilTolak by remember { mutableStateOf(false) }
    var menolak by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Detail Laporan", onBack) },
        bottomBar = { AdminBottomBar(AdminTab.Laporan, onTabSelected) }
    ) { padding ->
        if (l == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Laporan tidak ditemukan", color = SigapTextMuted)
            }
            return@Scaffold
        }
        val vendorKini = AdminData.cariVendor(l.idVendor)
        val namaVendor = vendorKini?.nama ?: l.namaVendor
        val waVendor = vendorKini?.wa ?: l.waVendor
        val pelapor = AdminData.cariPengguna(l.idPelapor)

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("#${l.id}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SigapText, modifier = Modifier.weight(1f))
                ChipStatus(l.status)
            }
            Spacer(Modifier.height(18.dp))
            Text(l.judul, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocationOn, null, tint = SigapPrimary)
                Spacer(Modifier.width(8.dp))
                Text(l.lokasi, fontSize = 15.sp, color = SigapText)
            }
            Spacer(Modifier.height(16.dp))
            Row {
                Icon(Icons.Outlined.Settings, null, tint = SigapPrimary)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Kategori", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SigapText)
                    Text(l.kategori.ifBlank { "-" }, fontSize = 15.sp, color = SigapText)
                }
            }

            JudulBagian("Pelapor")
            val shapePelapor = RoundedCornerShape(14.dp)
            Row(
                Modifier.fillMaxWidth().clip(shapePelapor).border(1.dp, SigapBorder, shapePelapor)
                    .background(SigapSurface).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val nama = pelapor?.nama ?: l.namaPelapor.ifBlank { "Pengguna" }
                AvatarInisial(nama, 44)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(nama, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SigapText)
                    if (pelapor != null) {
                        Text(
                            "${pelapor.peran.label} • ${pelapor.peran.idLabel} ${pelapor.nomorIdentitas.ifBlank { "-" }}",
                            fontSize = 13.sp, color = SigapTextMuted
                        )
                        Text(pelapor.email, fontSize = 13.sp, color = SigapTextMuted)
                    } else {
                        Text("Akun pelapor sudah dihapus", fontSize = 13.sp, color = SigapTextMuted)
                    }
                    Text("Dilaporkan ${formatTanggalKoma(l.tanggal)}", fontSize = 12.sp, color = SigapTextMuted)
                }
            }

            JudulBagian("Deskripsi")
            Text(l.deskripsi.ifBlank { "-" }, fontSize = 15.sp, color = SigapText, lineHeight = 22.sp)
            JudulBagian("Foto")
            BarisFoto(l.fotoList)
            Text("Ketuk foto untuk melihat ukuran penuh", fontSize = 12.sp, color = SigapTextMuted, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(20.dp))

            if (namaVendor.isNotBlank()) {
                KartuVendor(namaVendor, waVendor, l.waktuDiproses, nonaktif = vendorKini?.aktif == false)
                Spacer(Modifier.height(12.dp))
            }

            when (l.status) {
                LaporanStatus.MenungguVerifikasi -> {
                    Row(
                        Modifier.fillMaxWidth().height(52.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.5.dp, SigapError, RoundedCornerShape(12.dp))
                                .clickable { tampilTolak = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Tolak", color = SigapError, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        SigapPrimaryButton("Verifikasi", onTugaskanVendor, Modifier.weight(1f).fillMaxHeight())
                    }
                    Text(
                        "Verifikasi lalu pilih vendor yang menangani laporan ini.",
                        fontSize = 13.sp, color = SigapTextMuted, modifier = Modifier.padding(top = 8.dp)
                    )
                }

                LaporanStatus.Diproses -> {
                    if (l.tanggapan.isNotBlank()) {
                        KotakKeterangan("Catatan progres: ", l.tanggapan, SigapTint)
                        Spacer(Modifier.height(12.dp))
                    }
                    FotoBuktiAdmin(l.fotoBukti)
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SigapOutlinedButton(
                            if (namaVendor.isNotBlank()) "Ganti Vendor" else "Tugaskan Vendor",
                            onTugaskanVendor,
                            Modifier.weight(1f)
                        )
                        SigapPrimaryButton("Ubah Status", onPerbaruiStatus, Modifier.weight(1f))
                    }
                    if (waVendor.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        SigapOutlinedButton(
                            "Kirim Ulang WhatsApp ke Vendor",
                            { bukaWhatsApp(context, waVendor, AdminData.pesanWhatsApp(l, namaVendor, l.catatanVendor)) },
                            Modifier.fillMaxWidth()
                        )
                    }
                }

                LaporanStatus.Ditolak -> {
                    KotakKeterangan("Alasan penolakan: ", l.alasanPenolakan.ifBlank { "-" }, Color(0xFFFDE2E3))
                    Spacer(Modifier.height(12.dp))
                    SigapPrimaryButton("Ubah Status", onPerbaruiStatus, Modifier.fillMaxWidth())
                }

                LaporanStatus.Selesai -> {
                    if (l.tanggapan.isNotBlank()) {
                        KotakKeterangan("Catatan penyelesaian: ", l.tanggapan, SigapTint)
                        Spacer(Modifier.height(12.dp))
                    }
                    FotoBuktiAdmin(l.fotoBukti)
                    val shape = RoundedCornerShape(14.dp)
                    Column(
                        Modifier.fillMaxWidth().clip(shape).border(1.dp, SigapBorder, shape).background(SigapSurface).padding(14.dp)
                    ) {
                        Text("Feedback & Penilaian", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SigapText)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (l.rating > 0) "Lihat penilaian dan komentar pengguna." else "Pengguna belum memberikan feedback.",
                            fontSize = 13.sp, color = SigapTextMuted
                        )
                        Spacer(Modifier.height(12.dp))
                        SigapPrimaryButton("Lihat Feedback", onLihatFeedback, Modifier.fillMaxWidth(), enabled = l.rating > 0)
                    }
                    Spacer(Modifier.height(12.dp))
                    SigapOutlinedButton("Ubah Status", onPerbaruiStatus, Modifier.fillMaxWidth())
                }

                LaporanStatus.Dibatalkan -> KotakKeterangan(
                    "Dibatalkan: ",
                    "Laporan ini dibatalkan oleh pelapor sebelum diverifikasi.",
                    Color(0xFFE5E7EB)
                )
            }

            if (l.riwayat.isNotEmpty()) {
                JudulBagian("Riwayat Status")
                l.riwayat.forEachIndexed { i, r ->
                    BarisRiwayat(r, terakhir = i == l.riwayat.lastIndex)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (tampilTolak && l != null) {
        LembarTolak(
            onTolak = { alasan ->
                tampilTolak = false
                menolak = true
                AdminData.tolakLaporan(l, alasan) { berhasil ->
                    menolak = false
                    Toast.makeText(
                        context,
                        if (berhasil) "Laporan ditolak" else "Gagal menolak laporan. Coba lagi.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onBatal = { tampilTolak = false }
        )
    }

    SigapLoadingDialog(tampil = menolak, judul = "Menolak laporan...")
}

@Composable
private fun FotoBuktiAdmin(fotoBukti: String) {
    if (fotoBukti.isBlank()) return
    Text("Foto bukti", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SigapText)
    Spacer(Modifier.height(8.dp))
    BarisFoto(listOf(fotoBukti))
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun BarisRiwayat(r: RiwayatDto, terakhir: Boolean) {
    val status = LaporanStatus.entries.firstOrNull { it.name == r.status }
    val warna = status?.keReportStatus()?.foreground ?: SigapPrimary
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(20.dp)) {
            Box(Modifier.padding(top = 4.dp).size(12.dp).clip(RoundedCornerShape(50)).background(warna))
            if (!terakhir) Box(Modifier.width(2.dp).weight(1f).background(SigapBorder))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.padding(bottom = 14.dp)) {
            Text(status?.label ?: r.status, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Text(formatTanggalKoma(r.waktu), fontSize = 12.sp, color = SigapTextMuted)
            if (r.catatan.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(r.catatan, fontSize = 14.sp, color = SigapText, lineHeight = 20.sp)
            }
        }
    }
}

@Composable
private fun JudulBagian(teks: String) {
    Spacer(Modifier.height(22.dp))
    Text(teks, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun KotakKeterangan(label: String, isi: String, latar: Color) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(label) }
            append(isi)
        },
        fontSize = 13.sp,
        color = SigapText,
        lineHeight = 19.sp,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(latar).padding(14.dp)
    )
}

@Composable
private fun KartuVendor(nama: String, wa: String, waktu: Long, nonaktif: Boolean) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).border(1.dp, SigapBorder, shape).background(SigapSurface).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarInisial(nama, 44)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(if (nonaktif) "Vendor ditugaskan (nonaktif)" else "Vendor ditugaskan", fontSize = 12.sp, color = SigapTextMuted)
            Text(nama, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Text(
                listOf(if (wa.isNotBlank()) "+62 $wa" else "", formatTanggalKoma(waktu)).filter { it.isNotBlank() }.joinToString(" • "),
                fontSize = 12.sp, color = SigapTextMuted
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarTolak(onTolak: (String) -> Unit, onBatal: () -> Unit) {
    var alasan by remember { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onBatal,
        containerColor = SigapSurface,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text("Tolak laporan ini?", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
            Spacer(Modifier.height(6.dp))
            Text("Alasan penolakan akan dikirim ke pelapor.", fontSize = 14.sp, color = SigapTextMuted)
            LabelIsian("Alasan penolakan", wajib = true)
            IsianTeks(alasan, { alasan = it.take(200) }, "Contoh: Laporan tidak jelas", satuBaris = false)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SigapOutlinedButton("Batal", onBatal, Modifier.weight(1f))
                TombolMerah("Tolak Laporan", { onTolak(alasan.trim()) }, Modifier.weight(1f), aktif = alasan.isNotBlank())
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DetailLaporanAdminScreenPreview() {
    SigapTheme { AdminReportDetailScreen("", {}, {}, {}, {}, {}) }
}