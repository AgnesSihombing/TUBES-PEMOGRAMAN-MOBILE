package com.sigap.mobile.ui.admin.announcement

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.ui.components.SigapLoadingDialog
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.AdminData
import com.sigap.mobile.data.Notifikasi
import com.sigap.mobile.ui.admin.*

@Composable
fun AnnouncementListScreen(
    onBack: () -> Unit,
    onTabSelected: (AdminTab) -> Unit,
    onTambah: () -> Unit
) {
    val context = LocalContext.current
    var akanDihapus by remember { mutableStateOf<Notifikasi?>(null) }
    var menghapus by remember { mutableStateOf(false) }
    val daftar = AdminData.pengumuman.sortedByDescending { it.tanggal }

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Pengumuman", onBack) },
        bottomBar = { AdminBottomBar(AdminTab.Kelola, onTabSelected) }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Pengumuman dikirim ke semua pengguna lewat notifikasi.",
                        fontSize = 14.sp, color = SigapTextMuted, modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    TombolTambah(onTambah)
                }
            }
            if (daftar.isEmpty()) {
                item {
                    Text(
                        "Belum ada pengumuman.", color = SigapTextMuted, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                    )
                }
            }
            items(daftar, key = { it.id }) { p -> KartuPengumuman(p) { akanDihapus = p } }
        }
    }

    akanDihapus?.let { p ->
        LembarHapus(
            judul = "Hapus pengumuman ini?",
            pesan = "\"${p.judul}\" akan hilang dari notifikasi semua pengguna.",
            onHapus = {
                akanDihapus = null
                menghapus = true
                AdminData.hapusPengumuman(p.id) { berhasil ->
                    menghapus = false
                    Toast.makeText(
                        context,
                        if (berhasil) "Pengumuman dihapus" else "Gagal menghapus pengumuman. Coba lagi.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onBatal = { akanDihapus = null }
        )
    }
    SigapLoadingDialog(tampil = menghapus, judul = "Menghapus pengumuman...")
}

@Composable
private fun KartuPengumuman(p: Notifikasi, onHapus: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, SigapBorder, shape)
            .background(SigapSurface)
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(Modifier.size(42.dp).clip(CircleShape).background(SigapTint), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Campaign, null, tint = SigapPrimary)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(p.judul, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Spacer(Modifier.height(4.dp))
            Text(p.isi, fontSize = 14.sp, color = SigapText, lineHeight = 20.sp)
            Spacer(Modifier.height(6.dp))
            Text(formatTanggalTitik(p.tanggal), fontSize = 12.sp, color = SigapTextMuted)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(Color(0xFFFDE2E3)).clickable(onClick = onHapus),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Delete, "Hapus", tint = SigapError, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun AnnouncementFormScreen(
    onBack: () -> Unit,
    onTabSelected: (AdminTab) -> Unit
) {
    val context = LocalContext.current
    var judul by rememberSaveable { mutableStateOf("") }
    var isi by rememberSaveable { mutableStateOf("") }
    var mengirim by remember { mutableStateOf(false) }
    val bisaKirim = judul.isNotBlank() && isi.isNotBlank() && !mengirim

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Buat Pengumuman", onBack) },
        bottomBar = {
            TombolBatalSimpan(
                onBatal = onBack,
                onSimpan = {
                    mengirim = true
                    AdminData.buatPengumuman(judul.trim(), isi.trim()) { berhasil ->
                        mengirim = false
                        if (berhasil) {
                            Toast.makeText(context, "Pengumuman terkirim ke semua pengguna", Toast.LENGTH_SHORT).show()
                            onBack()
                        } else {
                            Toast.makeText(context, "Gagal mengirim pengumuman. Coba lagi.", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                aktif = bisaKirim,
                teksSimpan = "Kirim"
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            LabelIsian("Judul", wajib = true)
            IsianTeks(judul, { judul = it.take(80) }, "Contoh: Perbaikan Lift Gedung A")
            LabelIsian("Isi Pengumuman", wajib = true)
            IsianTeks(
                isi, { isi = it.take(500) },
                "Contoh: Lift Gedung A tidak dapat digunakan pada 12 Desember pukul 08.00 sampai 12.00.",
                modifier = Modifier.height(140.dp), satuBaris = false
            )
            Text(
                "${isi.length}/500", fontSize = 13.sp, color = SigapTextMuted,
                modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
            )
            TeksBantuan("Pengumuman langsung masuk ke tab Notifikasi semua pengguna.")
        }
    }
    SigapLoadingDialog(tampil = mengirim, judul = "Mengirim pengumuman...")
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AnnouncementFormScreenPreview() {
    SigapTheme { AnnouncementFormScreen({}, {}) }
}