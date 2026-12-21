package com.sigap.mobile.ui.admin.faq

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.ui.components.SigapLoadingDialog
import com.kampus.sigap.ui.components.SigapPrimaryButton
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.AdminData
import com.sigap.mobile.ui.admin.*

@Composable
fun ManageFaqScreen(onBack: () -> Unit, onTambah: () -> Unit, onKelola: (String) -> Unit) {
    val daftar = AdminData.faq
    Scaffold(containerColor = SigapBackground, topBar = { SigapTopBar("Kelola FAQ", onBack) }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        "Tambahkan dan kelola pertanyaan serta jawaban untuk ditampilkan kepada pengguna.",
                        fontSize = 15.sp, color = SigapTextMuted, lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    SigapPrimaryButton("+  Tambah FAQ", onTambah, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(20.dp))
                    Text("Daftar FAQ (${daftar.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SigapText)
                }
            }
            if (daftar.isEmpty()) {
                item {
                    Text("Belum ada FAQ.", color = SigapTextMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 24.dp))
                }
            }
            items(daftar, key = { it.id }) { f ->
                val shape = RoundedCornerShape(12.dp)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .border(1.dp, SigapBorder, shape)
                        .background(SigapSurface)
                        .clickable { onKelola(f.id) }
                        .padding(14.dp)
                ) {
                    Text(f.pertanyaan, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SigapText)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Kelola FAQ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SigapPrimaryDark,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}

// id kosong = Tambah FAQ, id terisi = Kelola FAQ (ubah dan hapus)
@Composable
fun FaqFormScreen(id: String, onBack: () -> Unit) {
    val lama = AdminData.cariFaq(id)
    val modeTambah = id.isBlank()
    val context = LocalContext.current
    var pertanyaan by rememberSaveable { mutableStateOf(lama?.pertanyaan.orEmpty()) }
    var jawaban by rememberSaveable { mutableStateOf(lama?.jawaban.orEmpty()) }
    var menyimpan by remember { mutableStateOf(false) }
    var tanyaHapus by remember { mutableStateOf(false) }
    val bisaSimpan = pertanyaan.isNotBlank() && jawaban.isNotBlank() && !menyimpan

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar(if (modeTambah) "Tambah FAQ" else "Kelola FAQ", onBack) },
        bottomBar = {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(24.dp)) {
                SigapPrimaryButton(
                    if (modeTambah) "Simpan FAQ" else "Simpan perubahan",
                    {
                        menyimpan = true
                        AdminData.simpanFaq(id, pertanyaan.trim(), jawaban.trim()) { berhasil ->
                            menyimpan = false
                            if (berhasil) onBack()
                            else Toast.makeText(context, "Gagal menyimpan FAQ. Coba lagi.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    Modifier.fillMaxWidth(),
                    enabled = bisaSimpan
                )
                if (!modeTambah) {
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, SigapError, RoundedCornerShape(12.dp))
                            .clickable { tanyaHapus = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Hapus", color = SigapError, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)
        ) {
            if (modeTambah) {
                Text(
                    "Buat pertanyaan dan jawaban yang membantu pengguna memahami aplikasi SIGAP.",
                    fontSize = 15.sp, color = SigapTextMuted, lineHeight = 22.sp
                )
            }
            LabelIsian("Pertanyaan")
            IsianTeks(pertanyaan, { pertanyaan = it.take(150) }, "Tulis pertanyaan")
            LabelIsian("Jawaban")
            IsianTeks(jawaban, { jawaban = it.take(600) }, "Tulis jawaban", modifier = Modifier.height(220.dp), satuBaris = false)
            Spacer(Modifier.height(12.dp))
            Text("FAQ yang disimpan akan ditampilkan di halaman FAQ pengguna.", fontSize = 14.sp, color = SigapTextMuted)
        }
    }

    if (tanyaHapus) {
        LembarHapus(
            judul = "Hapus FAQ ini?",
            pesan = "FAQ tidak akan tampil lagi di halaman FAQ pengguna. Tindakan ini tidak dapat dibatalkan.",
            onHapus = {
                tanyaHapus = false
                AdminData.hapusFaq(id) { berhasil ->
                    if (berhasil) onBack()
                    else Toast.makeText(context, "Gagal menghapus FAQ", Toast.LENGTH_SHORT).show()
                }
            },
            onBatal = { tanyaHapus = false }
        )
    }
    SigapLoadingDialog(tampil = menyimpan, judul = "Menyimpan FAQ...")
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun FormFaqScreenPreview() {
    SigapTheme { FaqFormScreen("", {}) }
}