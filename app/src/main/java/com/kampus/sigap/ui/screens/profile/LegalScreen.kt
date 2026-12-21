package com.kampus.sigap.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.theme.*

// Informasi dokumen, sama untuk kedua halaman. Ganti "Universitas XX" dengan nama kampusmu.
private const val INFO_DOKUMEN =
    "Pengelola: Universitas XX\nBerlaku mulai: 1 Desember 2026\nVersi dokumen: 1.0"

private val bagianSyarat = listOf(
    "1. Tentang layanan" to
            "SIGAP membantu pelaporan, pemantauan, dan penanganan gangguan sarana dan prasarana di lingkungan kampus.",
    "2. Penggunaan akun" to
            "Gunakan akun secara bertanggung jawab. Jaga kerahasiaan kredensial dan jangan menggunakan akun milik orang lain.",
    "3. Ketentuan pelaporan" to
            "Sampaikan informasi yang benar, jelas, dan relevan. Hindari laporan palsu, konten yang melanggar hukum, " +
            "serta data pribadi pihak lain yang tidak diperlukan.",
    "4. Pemantauan laporan" to
            "Perkembangan laporan dapat dilihat melalui detail laporan dan riwayat penanganan. " +
            "Lengkapi keterangan agar gangguan lebih mudah ditindaklanjuti.",
    "5. Perubahan ketentuan" to
            "Pengelola berhak memperbarui syarat dan ketentuan sewaktu-waktu sesuai kebutuhan layanan. " +
            "Setiap perubahan akan diinformasikan melalui aplikasi atau media komunikasi resmi.",
    "6. Pertanyaan dan bantuan" to
            "Untuk pertanyaan mengenai ketentuan ini, hubungi +12 3456 7890."
)

private val bagianPrivasi = listOf(
    "1. Ruang lingkup" to
            "Rancangan kebijakan ini membahas penggunaan data dalam layanan pelaporan gangguan sarana dan prasarana SIGAP.",
    "2. Informasi dalam laporan" to
            "Laporan dapat memuat uraian gangguan, foto, dan lokasi sarana atau prasarana. " +
            "Hindari menyertakan data pribadi yang tidak diperlukan.",
    "3. Tujuan penggunaan data" to
            "Data laporan digunakan untuk menerima, memverifikasi, menangani, dan memantau laporan gangguan.",
    "4. Akses dan pengungkapan" to
            "Data pengguna hanya dapat diakses oleh pihak yang memiliki kewenangan sesuai tugasnya. " +
            "Informasi laporan dapat diteruskan kepada petugas teknis atau vendor yang bertanggung jawab " +
            "untuk keperluan penanganan kerusakan.",
    "5. Penyimpanan dan keamanan" to
            "SIGAP menerapkan langkah-langkah pengamanan untuk melindungi data pengguna dari akses, perubahan, " +
            "pengungkapan, atau penyalahgunaan yang tidak sah. Data disimpan selama diperlukan untuk mendukung " +
            "operasional layanan dan memenuhi ketentuan yang berlaku.",
    "6. Perubahan Kebijakan" to
            "Kebijakan privasi dapat diperbarui sewaktu-waktu. Pengguna disarankan untuk memeriksa halaman ini " +
            "secara berkala agar mengetahui perubahan yang berlaku."
)

@Composable
fun TermsScreen(onBack: () -> Unit) {
    IsiDokumen("Syarat & Ketentuan", bagianSyarat, onBack)
}

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    IsiDokumen("Kebijakan Privasi", bagianPrivasi, onBack)
}

@Composable
private fun IsiDokumen(judul: String, bagian: List<Pair<String, String>>, onBack: () -> Unit) {
    Scaffold(containerColor = SigapBackground, topBar = { SigapTopBar(judul, onBack) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            BagianDokumen("Informasi dokumen", INFO_DOKUMEN)
            bagian.forEach { (judulBagian, isi) -> BagianDokumen(judulBagian, isi) }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun BagianDokumen(judul: String, isi: String) {
    Column {
        Text(judul, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SigapText)
        Spacer(Modifier.height(6.dp))
        Text(isi, fontSize = 15.sp, color = SigapTextMuted, lineHeight = 23.sp)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun TermsScreenPreview() {
    SigapTheme { TermsScreen({}) }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PrivacyScreenPreview() {
    SigapTheme { PrivacyScreen({}) }
}