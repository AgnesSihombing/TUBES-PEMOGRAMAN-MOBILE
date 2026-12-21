package com.kampus.sigap.ui.screens.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.History
import com.sigap.mobile.data.JENIS_KENDALA
import com.sigap.mobile.data.JENIS_KRITIK
import com.sigap.mobile.data.KritikSaran
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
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
import com.kampus.sigap.model.UserData
import com.kampus.sigap.ui.components.BottomTab
import com.kampus.sigap.ui.components.SigapBottomBar
import com.kampus.sigap.ui.components.SigapLoadingDialog
import com.kampus.sigap.ui.components.SigapPrimaryButton
import com.kampus.sigap.ui.components.SigapTextField
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.theme.*

@Composable
fun SuggestionScreen(
    onBack: () -> Unit,
    onTerkirim: () -> Unit,
    onTabClick: (BottomTab) -> Unit,
    onAddClick: () -> Unit,
    onMasukanSaya: () -> Unit = {}
) {
    var subjek by rememberSaveable { mutableStateOf("") }
    var isi by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf(JENIS_KRITIK) }
    var mengirim by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val bisaKirim = subjek.isNotBlank() && isi.isNotBlank() && !mengirim

    fun kirim() {
        mengirim = true
        UserData.kirimKritikSaran(subjek.trim(), isi.trim(), jenis) { berhasil ->
            mengirim = false
            if (berhasil) {
                onTerkirim()
            } else {
                Toast.makeText(context, "Gagal mengirim masukan. Periksa koneksi internet.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Kritik, Saran & Kendala", onBack) },
        bottomBar = { SigapBottomBar(BottomTab.Profile, onTabClick, onAddClick) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Text(
                "Sampaikan kritik, saran, atau kendala saat memakai aplikasi. Admin akan membalas lewat notifikasi.",
                fontSize = 15.sp,
                color = SigapTextMuted,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SigapTint)
                    .clickable(onClick = onMasukanSaya)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.History, null, tint = SigapPrimary, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "Masukan Saya dan Balasan Admin",
                    fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SigapPrimary,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SigapPrimary)
            }
            Spacer(Modifier.height(20.dp))

            Text("Jenis *", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(JENIS_KRITIK, JENIS_KENDALA).forEach { pilihan ->
                    val dipilih = jenis == pilihan
                    Box(
                        Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (dipilih) SigapPrimary else SigapSurface)
                            .border(1.dp, if (dipilih) SigapPrimary else SigapBorder, RoundedCornerShape(12.dp))
                            .clickable { jenis = pilihan },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            pilihan, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            color = if (dipilih) Color.White else SigapText
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            Text("Subjek *", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Spacer(Modifier.height(8.dp))
            SigapTextField(
                value = subjek,
                onValueChange = { subjek = it.take(100) },
                placeholder = if (jenis == JENIS_KENDALA) "Contoh: Foto gagal terkirim" else "Contoh: Laporan terlalu lama diproses"
            )
            Spacer(Modifier.height(16.dp))

            Text("Isi masukan *", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Spacer(Modifier.height(8.dp))
            SigapTextField(
                value = isi,
                onValueChange = { isi = it.take(500) },
                placeholder = "Tulis kritik dan saranmu di sini",
                modifier = Modifier.height(180.dp),
                singleLine = false
            )
            Text(
                "${isi.length}/500",
                fontSize = 13.sp,
                color = SigapTextMuted,
                modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
            )
            Spacer(Modifier.height(16.dp))

            SigapPrimaryButton("Kirim Masukan", { kirim() }, Modifier.fillMaxWidth(), enabled = bisaKirim)
            Spacer(Modifier.height(16.dp))
        }
    }

    SigapLoadingDialog(tampil = mengirim, judul = "Mengirim masukan...")
}

@Composable
fun SuggestionSentScreen(onKembaliKeBeranda: () -> Unit) {
    Scaffold(containerColor = SigapBackground) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(100.dp))
            Box(
                Modifier
                    .size(136.dp)
                    .clip(CircleShape)
                    .background(SigapGradientVertical),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(80.dp))
            }
            Spacer(Modifier.height(32.dp))
            Text(
                "Masukan Sudah Diterima",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SigapText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "Terima kasih atas masukan yang telah Anda berikan.\n\n" +
                        "Kritik dan saran Anda akan menjadi bahan evaluasi kami untuk meningkatkan kualitas layanan SIGAP.",
                fontSize = 16.sp,
                color = SigapText,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
            Spacer(Modifier.height(32.dp))
            SigapPrimaryButton("Kembali ke Beranda", onKembaliKeBeranda, Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun MySuggestionsScreen(
    onBack: () -> Unit,
    onTabClick: (BottomTab) -> Unit,
    onAddClick: () -> Unit
) {
    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Masukan Saya", onBack) },
        bottomBar = { SigapBottomBar(BottomTab.Profile, onTabClick, onAddClick) }
    ) { padding ->
        if (UserData.masukanSaya.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding).padding(32.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Belum ada masukan yang kamu kirim.",
                    fontSize = 15.sp, color = SigapTextMuted, textAlign = TextAlign.Center
                )
            }
            return@Scaffold
        }
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(UserData.masukanSaya, key = { it.id }) { KartuMasukanSaya(it) }
        }
    }
}

@Composable
private fun KartuMasukanSaya(m: KritikSaran) {
    val format = remember { SimpleDateFormat("d MMM yyyy, HH:mm", Locale("id", "ID")) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SigapSurface)
            .border(1.dp, SigapBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                m.jenis.ifBlank { JENIS_KRITIK }, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                color = if (m.jenis == JENIS_KENDALA) Color(0xFFB45309) else SigapPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (m.jenis == JENIS_KENDALA) Color(0xFFFEF3C7) else SigapTint)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
            Spacer(Modifier.weight(1f))
            Text(format.format(Date(m.tanggal)), fontSize = 12.sp, color = SigapTextMuted)
        }
        Spacer(Modifier.height(10.dp))
        Text(m.subjek, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SigapText)
        Spacer(Modifier.height(4.dp))
        Text(m.isi, fontSize = 14.sp, color = SigapText, lineHeight = 20.sp)
        Spacer(Modifier.height(12.dp))
        if (m.daftarBalasan.isEmpty()) {
            Text("Menunggu balasan admin", fontSize = 13.sp, color = SigapTextMuted)
        } else {
            m.daftarBalasan.forEachIndexed { i, b ->
                if (i > 0) Spacer(Modifier.height(8.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SigapTint)
                        .padding(12.dp)
                ) {
                    Text("Balasan Admin", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SigapPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(b.isi, fontSize = 14.sp, color = SigapText, lineHeight = 20.sp)
                    if (b.waktu > 0) {
                        Spacer(Modifier.height(4.dp))
                        Text(format.format(Date(b.waktu)), fontSize = 12.sp, color = SigapTextMuted)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun KritikSaranScreenPreview() {
    SigapTheme { SuggestionScreen({}, {}, {}, {}) }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun KritikSaranTerkirimScreenPreview() {
    SigapTheme { SuggestionSentScreen({}) }
}