package com.sigap.mobile.ui.admin.report

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.ui.components.SigapDropdown
import com.kampus.sigap.ui.components.SigapLoadingDialog
import com.kampus.sigap.ui.components.SigapPrimaryButton
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.components.rememberUriBitmap
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.R
import com.sigap.mobile.data.AdminData
import com.sigap.mobile.data.model.LaporanStatus
import com.sigap.mobile.data.uriKeBase64
import com.sigap.mobile.ui.admin.*

@Composable
fun AssignVendorScreen(
    id: String,
    onBack: () -> Unit,
    onTabSelected: (AdminTab) -> Unit,
    onSelesai: () -> Unit,
    onTambahVendor: () -> Unit = {}
) {
    val l = AdminData.cariLaporan(id)
    val context = LocalContext.current
    var namaVendor by rememberSaveable { mutableStateOf(l?.namaVendor.orEmpty()) }
    var catatan by rememberSaveable { mutableStateOf(l?.catatanVendor.orEmpty()) }
    var menyimpan by remember { mutableStateOf(false) }
    val vendorAktif = AdminData.vendor.filter { it.aktif }
    val vendor = vendorAktif.firstOrNull { it.nama == namaVendor }
    val gantiVendor = l?.idVendor?.isNotBlank() == true

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar(if (gantiVendor) "Ganti Vendor" else "Tugaskan Vendor", onBack) },
        bottomBar = { AdminBottomBar(AdminTab.Laporan, onTabSelected) }
    ) { padding ->
        if (l == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Laporan tidak ditemukan", color = SigapTextMuted)
            }
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            LabelIsian("Laporan")
            IsianTeks("#${l.id} - ${l.judul}", {}, "", aktif = false)

            LabelIsian("Pilih Vendor", wajib = true)
            if (vendorAktif.isEmpty()) {
                Text("Belum ada vendor aktif.", fontSize = 14.sp, color = SigapError)
                Spacer(Modifier.height(10.dp))
                TombolTambah(onTambahVendor)
            } else {
                SigapDropdown(namaVendor, vendorAktif.map { it.nama }, { namaVendor = it }, "Pilih vendor")
                if (gantiVendor) {
                    Text(
                        "Vendor sekarang: ${l.namaVendor}",
                        fontSize = 13.sp, color = SigapTextMuted, modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            LabelIsian("Catatan untuk Vendor (Opsional)")
            IsianTeks(
                catatan, { catatan = it.take(300) },
                "Contoh: Periksa kondisi AC dan lakukan perbaikan.",
                modifier = Modifier.height(130.dp), satuBaris = false
            )
            Text(
                "${catatan.length}/300", fontSize = 13.sp, color = SigapTextMuted,
                modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
            )

            if (vendor != null) {
                Spacer(Modifier.height(16.dp))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(SigapTint).padding(14.dp)) {
                    Text("Pesan otomatis ke WhatsApp", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SigapPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text("+62 ${vendor.wa}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SigapText)
                    Spacer(Modifier.height(6.dp))
                    Text(AdminData.pesanWhatsApp(l, vendor.nama, catatan.trim()), fontSize = 12.sp, color = SigapText, lineHeight = 17.sp)
                }
            }
            Spacer(Modifier.height(24.dp))
            SigapPrimaryButton(
                if (gantiVendor) "Simpan & Buka WhatsApp" else "Tugaskan & Buka WhatsApp",
                {
                    val v = vendor ?: return@SigapPrimaryButton
                    menyimpan = true
                    AdminData.tugaskanVendor(l, v, catatan.trim()) { berhasil ->
                        menyimpan = false
                        if (berhasil) {
                            bukaWhatsApp(context, v.wa, AdminData.pesanWhatsApp(l, v.nama, catatan.trim()))
                            onSelesai()
                        } else {
                            Toast.makeText(context, "Gagal menugaskan vendor. Coba lagi.", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                Modifier.fillMaxWidth(),
                enabled = vendor != null && !menyimpan
            )
            Spacer(Modifier.height(20.dp))
        }
    }
    SigapLoadingDialog(tampil = menyimpan, judul = "Menugaskan vendor...")
}

private val PilihanStatus = listOf(LaporanStatus.Diproses, LaporanStatus.Selesai, LaporanStatus.Ditolak)

@Composable
fun UpdateStatusScreen(
    id: String,
    onBack: () -> Unit,
    onTabSelected: (AdminTab) -> Unit,
    onSelesai: () -> Unit
) {
    val l = AdminData.cariLaporan(id)
    val context = LocalContext.current
    var status by rememberSaveable {
        mutableStateOf((l?.status?.takeIf { it in PilihanStatus } ?: LaporanStatus.Diproses).label)
    }
    val pilihDitolak = status == LaporanStatus.Ditolak.label
    var catatan by rememberSaveable { mutableStateOf("") }
    var foto by remember { mutableStateOf<Uri?>(null) }
    var menyimpan by remember { mutableStateOf(false) }
    val pilihFoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { if (it != null) foto = it }
    val fotoBitmap = rememberUriBitmap(foto)

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Ubah Status", onBack) },
        bottomBar = { AdminBottomBar(AdminTab.Laporan, onTabSelected) }
    ) { padding ->
        if (l == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Laporan tidak ditemukan", color = SigapTextMuted)
            }
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Text(
                "Status sekarang: ${l.status.label}",
                fontSize = 14.sp, color = SigapTextMuted, modifier = Modifier.padding(top = 12.dp)
            )
            LabelIsian("Status Baru", wajib = true)
            SigapDropdown(status, PilihanStatus.map { it.label }, { status = it }, "Pilih status")

            if (pilihDitolak) LabelIsian("Alasan Penolakan", wajib = true) else LabelIsian("Catatan Progres")
            IsianTeks(
                catatan, { catatan = it.take(200) },
                if (pilihDitolak) "Contoh: Kerusakan bukan tanggung jawab kampus." else "Contoh: Perbaikan sedang dilakukan.",
                modifier = Modifier.height(110.dp), satuBaris = false
            )
            Text(
                "${catatan.length}/200", fontSize = 13.sp, color = SigapTextMuted,
                modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
            )
            Text(
                "Perubahan status tercatat di riwayat dan terlihat oleh pelapor.",
                fontSize = 13.sp, color = SigapTextMuted
            )

            LabelIsian("Foto Bukti (Opsional)")
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SigapFieldBg)
                    .border(1.dp, SigapBorder, RoundedCornerShape(12.dp))
                    .clickable { pilihFoto.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (fotoBitmap != null) {
                    Image(fotoBitmap, "Foto bukti", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Add, null, tint = SigapPrimary, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(4.dp))
                        Text("Tambah Foto", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SigapPrimaryDark)
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            SigapPrimaryButton(
                "Simpan Perubahan",
                {
                    menyimpan = true
                    val statusBaru = PilihanStatus.first { it.label == status }
                    val fotoTeks = foto?.let { uriKeBase64(context, it) }.orEmpty()
                    AdminData.perbaruiStatus(l, statusBaru, catatan.trim(), fotoTeks) { berhasil ->
                        menyimpan = false
                        if (berhasil) {
                            Toast.makeText(context, "Status laporan diperbarui", Toast.LENGTH_SHORT).show()
                            onSelesai()
                        } else {
                            Toast.makeText(context, "Gagal memperbarui status. Coba lagi.", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                Modifier.fillMaxWidth(),
                enabled = !menyimpan && (!pilihDitolak || catatan.isNotBlank())
            )
            Spacer(Modifier.height(20.dp))
        }
    }
    SigapLoadingDialog(tampil = menyimpan, judul = "Menyimpan status...")
}

@Composable
fun AdminFeedbackScreen(id: String, onBack: () -> Unit) {
    val l = AdminData.cariLaporan(id)
    val rating = (l?.rating ?: 0L).toInt()
    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Feedback & Penilaian", onBack) },
        bottomBar = {
            Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(24.dp)) {
                SigapPrimaryButton("Kembali ke Laporan", onBack, Modifier.fillMaxWidth())
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Image(painterResource(R.drawable.img_feedback_mascot), null, Modifier.size(150.dp))
            Spacer(Modifier.height(16.dp))
            Text("Penilaian pengguna", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Spacer(Modifier.height(12.dp))
            val shape = RoundedCornerShape(14.dp)
            Column(
                Modifier.fillMaxWidth().clip(shape).border(1.dp, SigapBorder, shape).background(SigapSurface).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("$rating dari 5", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SigapText)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { i ->
                        Icon(
                            if (i <= rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            null,
                            tint = if (i <= rating) Color(0xFFF5A300) else Color(0xFF9AA5B1),
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Column(
                Modifier.fillMaxWidth().clip(shape).border(1.dp, SigapBorder, shape).background(SigapSurface).padding(16.dp)
            ) {
                Text("Komentar pengguna", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SigapText)
                Spacer(Modifier.height(6.dp))
                Text(
                    l?.komentarFeedback?.ifBlank { null } ?: "Tidak ada komentar.",
                    fontSize = 14.sp, color = SigapTextMuted, lineHeight = 20.sp
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PerbaruiStatusScreenPreview() {
    SigapTheme { UpdateStatusScreen("", {}, {}, {}) }
}