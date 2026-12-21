package com.kampus.sigap.ui.screens.report

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.model.ReportStatus
import com.kampus.sigap.model.UserData
import com.kampus.sigap.ui.components.*
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.LocationData
import com.sigap.mobile.data.rememberBase64Bitmap
import com.sigap.mobile.data.uriKeBase64

private sealed class FotoEdit {
    data class Lama(val base64: String) : FotoEdit()
    data class Baru(val uri: Uri) : FotoEdit()
}

@Composable
fun EditReportScreen(
    reportId: String,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val report = UserData.findReport(reportId)
    val context = LocalContext.current

    val kategoriAwal = report?.category.orEmpty()
    val diDaftar = kategoriAwal.isEmpty() || kategoriAwal in UserData.categories
    var kategori by rememberSaveable { mutableStateOf(if (diDaftar) kategoriAwal else KATEGORI_LAIN) }
    var kategoriLain by rememberSaveable { mutableStateOf(if (diDaftar) "" else kategoriAwal) }
    var judul by rememberSaveable { mutableStateOf(report?.title.orEmpty()) }
    val lokasiAwal = report?.fullLocation.orEmpty()
    val lokasiDiDaftar = lokasiAwal.isEmpty() || lokasiAwal in LocationData.semuaTeksLokasi()
    var lokasiPilihan by rememberSaveable { mutableStateOf(if (lokasiDiDaftar) lokasiAwal else LOKASI_LAIN) }
    var lokasiLain by rememberSaveable { mutableStateOf(if (lokasiDiDaftar) "" else lokasiAwal) }
    val lokasi = if (lokasiPilihan == LOKASI_LAIN) lokasiLain.trim() else lokasiPilihan
    var keterangan by rememberSaveable { mutableStateOf(report?.description.orEmpty()) }
    val foto = remember { mutableStateListOf<FotoEdit>().apply { addAll(report?.fotoList.orEmpty().map { FotoEdit.Lama(it) }) } }
    var fotoDiubah by remember { mutableStateOf(false) }
    var menyimpan by remember { mutableStateOf(false) }

    val pilihFoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null && foto.size < MAKS_FOTO) {
            foto.add(FotoEdit.Baru(uri))
            fotoDiubah = true
        }
    }

    val kategoriAkhir = if (kategori == KATEGORI_LAIN) kategoriLain.trim() else kategori
    val bisaSimpan = kategoriAkhir.isNotBlank() && judul.isNotBlank() && lokasi.isNotBlank() &&
            foto.isNotEmpty() && !menyimpan

    fun simpan() {
        val id = report?.id ?: return
        menyimpan = true
        val daftarFoto = if (!fotoDiubah) emptyList() else foto.mapNotNull {
            when (it) {
                is FotoEdit.Lama -> it.base64
                is FotoEdit.Baru -> uriKeBase64(context, it.uri)
            }
        }
        UserData.editLaporan(
            id = id,
            judul = judul.trim(),
            kategori = kategoriAkhir,
            lokasi = lokasi,
            deskripsi = keterangan.trim(),
            fotoList = daftarFoto
        ) { berhasil ->
            menyimpan = false
            if (berhasil) {
                Toast.makeText(context, "Perubahan laporan berhasil disimpan", Toast.LENGTH_SHORT).show()
                onSaved()
            } else {
                Toast.makeText(context, "Gagal menyimpan perubahan. Coba lagi.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Edit Laporan", onBack, centerTitle = true) },
        bottomBar = {
            if (report != null && report.status == ReportStatus.Waiting) {
                Box(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(24.dp)) {
                    SigapPrimaryButton("Simpan Perubahan", { simpan() }, Modifier.fillMaxWidth(), enabled = bisaSimpan)
                }
            }
        }
    ) { padding ->
        if (report == null || report.status != ReportStatus.Waiting) {
            Box(Modifier.fillMaxSize().padding(padding).padding(32.dp), contentAlignment = Alignment.Center) {
                Text("Laporan ini sudah tidak dapat diubah.", color = SigapTextMuted, fontSize = 15.sp)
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
            LabelWajib("Foto Kerusakan", wajib = true)
            Text("Maksimal $MAKS_FOTO foto. Ketuk tanda silang untuk menghapus.", fontSize = 12.sp, color = SigapTextMuted)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                foto.forEachIndexed { indeks, item ->
                    val bitmap: ImageBitmap? = when (item) {
                        is FotoEdit.Lama -> rememberBase64Bitmap(item.base64)
                        is FotoEdit.Baru -> rememberUriBitmap(item.uri)
                    }
                    Box(
                        Modifier
                            .size(width = 140.dp, height = 96.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SigapFieldBg)
                    ) {
                        if (bitmap != null) {
                            Image(bitmap, "Foto ${indeks + 1}", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(5.dp)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(0x99000000))
                                .clickable { foto.removeAt(indeks); fotoDiubah = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Close, "Hapus foto", tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                    }
                }
                if (foto.size < MAKS_FOTO) {
                    Box(
                        Modifier
                            .size(width = 140.dp, height = 96.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SigapFieldBg)
                            .border(1.dp, SigapBorder, RoundedCornerShape(8.dp))
                            .clickable { pilihFoto.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.AddAPhoto, "Tambah foto", tint = SigapPrimary)
                            Text("${foto.size}/$MAKS_FOTO", fontSize = 12.sp, color = SigapTextMuted)
                        }
                    }
                }
            }
            if (foto.isEmpty()) {
                Text("Minimal 1 foto", fontSize = 12.sp, color = SigapError, modifier = Modifier.padding(top = 6.dp))
            }

            LabelWajib("Kategori", wajib = true)
            SigapDropdown(kategori, UserData.categories, { kategori = it }, "Pilih kategori")
            if (kategori == KATEGORI_LAIN) {
                Spacer(Modifier.height(10.dp))
                SigapTextField(
                    kategoriLain, { kategoriLain = it.take(30) },
                    "Tulis kategori kerusakan, contoh: Pintu",
                    errorText = if (kategoriLain.isBlank()) "Kategori wajib diisi" else null
                )
            }

            LabelWajib("Judul Laporan", wajib = true)
            SigapTextField(judul, { judul = it.take(60) }, "Contoh: AC tidak dingin")

            LabelWajib("Lokasi", wajib = true)
            SigapDropdown(lokasiPilihan, LocationData.semuaTeksLokasi() + LOKASI_LAIN, { lokasiPilihan = it }, "Pilih lokasi")
            if (lokasiPilihan == LOKASI_LAIN) {
                Spacer(Modifier.height(8.dp))
                SigapTextField(
                    lokasiLain, { lokasiLain = it.take(80) },
                    "Contoh: Lapangan, dekat pintu masuk"
                )
            }

            LabelWajib("Keterangan (Opsional)", wajib = false)
            SigapTextField(
                keterangan,
                { keterangan = it.take(300) },
                "Jelaskan kerusakan secara singkat",
                modifier = Modifier.heightIn(min = 56.dp),
                singleLine = false
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    SigapLoadingDialog(tampil = menyimpan, judul = "Menyimpan perubahan...")
}

@Composable
private fun LabelWajib(teks: String, wajib: Boolean) {
    Spacer(Modifier.height(18.dp))
    Text(
        buildAnnotatedString {
            append(teks)
            if (wajib) withStyle(SpanStyle(color = SigapError)) { append(" *") }
        },
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = SigapText
    )
    Spacer(Modifier.height(10.dp))
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun EditReportScreenPreview() {
    SigapTheme { EditReportScreen("", {}, {}) }
}