package com.sigap.mobile.ui.admin.suggestion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.platform.LocalContext
import com.kampus.sigap.ui.components.SigapFilterChip
import com.kampus.sigap.ui.components.SigapLoadingDialog
import com.kampus.sigap.ui.components.SigapPrimaryButton
import com.sigap.mobile.data.JENIS_KENDALA
import com.sigap.mobile.data.JENIS_KRITIK
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.AdminData
import com.sigap.mobile.data.KritikSaran
import com.sigap.mobile.ui.admin.*

@Composable
fun SuggestionListScreen(
    onBack: () -> Unit,
    onTabSelected: (AdminTab) -> Unit,
    onMasukanClick: (String) -> Unit
) {
    var cari by rememberSaveable { mutableStateOf("") }
    var hanyaBelumDibaca by rememberSaveable { mutableStateOf(false) }
    var jenis by rememberSaveable { mutableStateOf("") }
    val kunci = cari.trim().lowercase()
    val daftar = AdminData.kritikSaran.filter { m ->
        (!hanyaBelumDibaca || !m.sudahDibaca) &&
                (jenis.isEmpty() || m.jenis.ifBlank { JENIS_KRITIK } == jenis) &&
                (kunci.isEmpty() || m.subjek.lowercase().contains(kunci) || m.namaPengirim.lowercase().contains(kunci))
    }

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Masukan Pengguna", onBack) },
        bottomBar = { AdminBottomBar(AdminTab.Kelola, onTabSelected) }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    KotakCari(cari, { cari = it }, "Cari ...")
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TombolFilter("Semua", !hanyaBelumDibaca) { hanyaBelumDibaca = false }
                        TombolFilter("Belum dibaca", hanyaBelumDibaca) { hanyaBelumDibaca = true }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SigapFilterChip("Semua jenis", jenis.isEmpty(), { jenis = "" })
                        SigapFilterChip(JENIS_KRITIK, jenis == JENIS_KRITIK, { jenis = JENIS_KRITIK })
                        SigapFilterChip(JENIS_KENDALA, jenis == JENIS_KENDALA, { jenis = JENIS_KENDALA })
                    }
                }
            }
            if (daftar.isEmpty()) {
                item {
                    Text(
                        "Belum ada masukan.", color = SigapTextMuted, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                    )
                }
            }
            items(daftar, key = { it.id }) { KartuMasukan(it) { onMasukanClick(it.id) } }
        }
    }
}

@Composable
private fun TombolFilter(teks: String, dipilih: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier
            .clip(shape)
            .background(if (dipilih) SigapTint else SigapSurface)
            .border(1.dp, if (dipilih) SigapPrimaryDark else SigapBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(teks, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (dipilih) SigapPrimaryDark else SigapTextMuted)
    }
}

@Composable
private fun ChipBaca(sudah: Boolean) {
    if (sudah) ChipLabel("Sudah dibaca", SigapTint, SigapPrimaryDark)
    else ChipLabel("Belum dibaca", Color(0xFFFFF0C9), Color(0xFF8A5A00))
}

@Composable
private fun KartuMasukan(m: KritikSaran, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, SigapBorder, shape)
            .background(SigapSurface)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(m.namaPengirim.ifBlank { m.emailPengirim }, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SigapText, modifier = Modifier.weight(1f))
            ChipBaca(m.sudahDibaca)
        }
        Spacer(Modifier.height(8.dp))
        ChipJenis(m.jenis)
        Spacer(Modifier.height(6.dp))
        Text(m.subjek, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SigapText)
        Spacer(Modifier.height(6.dp))
        Row {
            Text(formatTanggalTitik(m.tanggal), fontSize = 13.sp, color = SigapTextMuted, modifier = Modifier.weight(1f))
            Text(
                if (m.balasan.isBlank()) "Belum dibalas" else "Sudah dibalas",
                fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                color = if (m.balasan.isBlank()) Color(0xFF8A5A00) else SigapPrimaryDark
            )
        }
    }
}

@Composable
private fun ChipJenis(jenis: String) {
    if (jenis == JENIS_KENDALA) ChipLabel(JENIS_KENDALA, Color(0xFFFEF3C7), Color(0xFFB45309))
    else ChipLabel(JENIS_KRITIK, SigapTint, SigapPrimaryDark)
}

@Composable
fun SuggestionDetailScreen(id: String, onBack: () -> Unit) {
    val m = AdminData.cariKritikSaran(id)
    val context = LocalContext.current
    var balasan by rememberSaveable { mutableStateOf("") }
    var mengirim by remember { mutableStateOf(false) }

    LaunchedEffect(id, m?.sudahDibaca) {
        if (m != null && !m.sudahDibaca) AdminData.tandaiDibaca(m.id)
    }

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Detail Masukan", onBack) },
        bottomBar = {}
    ) { padding ->
        if (m == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Masukan tidak ditemukan", color = SigapTextMuted)
            }
            return@Scaffold
        }
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            ChipJenis(m.jenis)
            Spacer(Modifier.height(8.dp))
            Text(m.subjek, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
            Spacer(Modifier.height(14.dp))
            Text(m.namaPengirim, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Text(
                listOf(m.emailPengirim, m.nomorPengirim).filter { it.isNotBlank() }.joinToString(" • "),
                fontSize = 13.sp, color = SigapTextMuted
            )
            Spacer(Modifier.height(16.dp))
            val shape = RoundedCornerShape(14.dp)
            Column(
                Modifier.fillMaxWidth().clip(shape).border(1.dp, SigapBorder, shape).background(SigapSurface).padding(16.dp)
            ) {
                Text(formatTanggalTitik(m.tanggal), fontSize = 13.sp, color = SigapTextMuted)
                Spacer(Modifier.height(8.dp))
                Text(m.isi, fontSize = 15.sp, color = SigapText, lineHeight = 22.sp)
            }

            Spacer(Modifier.height(20.dp))
            if (m.daftarBalasan.isNotEmpty()) {
                Text(
                    "Balasan kamu (${m.daftarBalasan.size})",
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SigapText
                )
                Spacer(Modifier.height(8.dp))
                m.daftarBalasan.forEach { b ->
                    Column(
                        Modifier.fillMaxWidth().clip(shape).background(SigapTint).padding(16.dp)
                    ) {
                        Text(b.isi, fontSize = 15.sp, color = SigapText, lineHeight = 22.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(formatTanggalTitik(b.waktu), fontSize = 12.sp, color = SigapTextMuted)
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.height(4.dp))
            }
            if (m.idPengirim.isBlank()) {
                Text("Pengirim tidak diketahui, balasan tidak bisa dikirim.", fontSize = 13.sp, color = SigapTextMuted)
            } else {
                LabelIsian(if (m.balasan.isBlank()) "Balas Masukan" else "Kirim Balasan Baru", wajib = true)
                IsianTeks(
                    balasan, { balasan = it.take(500) }, "Tulis balasan untuk pengguna",
                    modifier = Modifier.height(130.dp), satuBaris = false
                )
                Text(
                    "${balasan.length}/500", fontSize = 13.sp, color = SigapTextMuted,
                    modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
                )
                Spacer(Modifier.height(12.dp))
                SigapPrimaryButton(
                    "Kirim Balasan",
                    {
                        mengirim = true
                        AdminData.balasMasukan(m, balasan.trim()) { berhasil ->
                            mengirim = false
                            if (berhasil) {
                                balasan = ""
                                Toast.makeText(context, "Balasan terkirim ke pengguna", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Gagal mengirim balasan. Coba lagi.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    Modifier.fillMaxWidth(),
                    enabled = balasan.isNotBlank() && !mengirim
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    SigapLoadingDialog(tampil = mengirim, judul = "Mengirim balasan...")
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DaftarMasukanScreenPreview() {
    SigapTheme { SuggestionListScreen({}, {}, {}) }
}