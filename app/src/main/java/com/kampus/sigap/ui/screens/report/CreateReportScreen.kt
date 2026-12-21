package com.kampus.sigap.ui.screens.report

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.model.UserData
import com.sigap.mobile.data.LocationData
import com.kampus.sigap.model.Report
import com.kampus.sigap.model.ReportStatus
import com.kampus.sigap.ui.components.*
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.uriKeBase64
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val MAKS_FOTO = 3
const val KATEGORI_LAIN = "Lainnya"
const val LOKASI_LAIN = "Lokasi lain (di luar fakultas)"

@Composable
fun CreateReportScreen(onBack: () -> Unit, onSubmitted: (String) -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val photoUris = remember { mutableStateListOf<Uri>() }
    var category by rememberSaveable { mutableStateOf("") }
    var kategoriLain by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var faculty by rememberSaveable { mutableStateOf("") }
    var building by rememberSaveable { mutableStateOf("") }
    var floor by rememberSaveable { mutableStateOf("") }
    var room by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var showCamera by rememberSaveable { mutableStateOf(false) }
    var mengirim by remember { mutableStateOf(false) }

    if (showCamera) {
        CameraScreen(
            onBack = { showCamera = false },
            onPhotoTaken = { uri ->
                if (photoUris.size < MAKS_FOTO) photoUris.add(uri)
                showCamera = false
            }
        )
        return
    }

    BackHandler(enabled = step > 0) { step -= 1 }

    val kategoriAkhir = if (category == KATEGORI_LAIN) kategoriLain.trim() else category
    val canNext = when (step) {
        0 -> photoUris.isNotEmpty() && kategoriAkhir.isNotBlank() && title.isNotBlank()
        1 -> if (faculty == LOKASI_LAIN) building.isNotBlank()
        else faculty.isNotBlank() && building.isNotBlank() && floor.isNotBlank() && room.isNotBlank()
        else -> true
    }
    val context = LocalContext.current
    val fakultasDipilih = LocationData.fakultasSiap().firstOrNull { it.nama == faculty }
    val gedungDipilih = fakultasDipilih?.let { f -> LocationData.gedungSiap(f.id).firstOrNull { it.nama == building } }
    val lantaiDipilih = floor.removePrefix("Lantai ").toIntOrNull()
    val ruanganDipilih = if (gedungDipilih != null && lantaiDipilih != null)
        LocationData.ruanganDi(gedungDipilih.id, lantaiDipilih).firstOrNull { it.nama == room } else null
    val lokasiLengkap = if (fakultasDipilih != null && gedungDipilih != null && lantaiDipilih != null && ruanganDipilih != null)
        LocationData.teksLokasi(fakultasDipilih, gedungDipilih, lantaiDipilih, ruanganDipilih)
    else listOf(building.trim(), room.trim()).filter { it.isNotBlank() }.joinToString(", ")

    Scaffold(
        containerColor = SigapBackground,
        topBar = {
            SigapTopBar("Buat Laporan", onBack = { if (step > 0) step -= 1 else onBack() }, centerTitle = true)
        },
        bottomBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    SigapOutlinedButton("Kembali", { step -= 1 }, Modifier.weight(1f))
                }
                SigapPrimaryButton(
                    text = if (step == 2) "Kirim Laporan" else "Lanjut",
                    onClick = {
                        if (step < 2) {
                            step += 1
                        } else {
                            val number = "LP-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.getDefault()).format(Date())
                            mengirim = true
                            UserData.addReport(
                                Report(
                                    id = number,
                                    title = title.trim(),
                                    building = building.trim(),
                                    floor = floor,
                                    room = room.trim(),
                                    lokasiLengkap = lokasiLengkap,
                                    category = kategoriAkhir,
                                    description = note.ifBlank { "Tidak ada keterangan tambahan." },
                                    status = ReportStatus.Waiting,
                                    photoUris = photoUris.toList(),
                                    fotoList = photoUris.mapNotNull { uriKeBase64(context, it) }
                                )
                            ) { berhasil ->
                                mengirim = false
                                if (berhasil) {
                                    onSubmitted(number)
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Gagal mengirim laporan. Cek koneksi internet lalu coba lagi.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = canNext && !mengirim
                )
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            StepIndicator(step)
            Spacer(Modifier.height(20.dp))
            AnimatedContent(
                targetState = step,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                    } else {
                        slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                    }
                },
                label = "stepContent"
            ) { current ->
                when (current) {
                    0 -> StepData(
                        photoUris = photoUris,
                        onOpenCamera = { showCamera = true },
                        onHapusFoto = { photoUris.removeAt(it) },
                        category = category,
                        onCategory = { category = it },
                        kategoriLain = kategoriLain,
                        onKategoriLain = { kategoriLain = it },
                        title = title,
                        onTitle = { title = it }
                    )
                    1 -> StepLocation(
                        faculty = faculty,
                        building = building,
                        floor = floor,
                        room = room,
                        note = note,
                        onFaculty = { faculty = it; building = ""; floor = ""; room = "" },
                        onBuilding = { building = it; if (faculty != LOKASI_LAIN) { floor = ""; room = "" } },
                        onFloor = { floor = it; room = "" },
                        onRoom = { room = it },
                        onNote = { note = it }
                    )
                    else -> StepConfirm(kategoriAkhir, title, lokasiLengkap, note)
                }
            }
        }
    }

    SigapLoadingDialog(tampil = mengirim, judul = "Mengirim laporan...")
}

@Composable
private fun StepIndicator(current: Int) {
    val labels = listOf("Data", "Lokasi", "Konfirmasi")
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        labels.forEachIndexed { index, label ->
            Column(Modifier.width(76.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val done = index < current
                val active = index == current
                val circleColor by animateColorAsState(
                    when {
                        active -> SigapPrimary
                        done -> SigapSecondary
                        else -> Color(0xFFDDE6E8)
                    },
                    label = "circle"
                )
                Box(
                    Modifier.size(36.dp).clip(CircleShape).background(circleColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Text(
                            "${index + 1}",
                            color = if (active) Color.White else SigapTextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    label,
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) SigapPrimary else SigapTextMuted
                )
            }
            if (index < labels.lastIndex) {
                val lineColor by animateColorAsState(
                    if (index < current) SigapPrimary else SigapBorder,
                    label = "line"
                )
                Box(
                    Modifier
                        .weight(1f)
                        .padding(top = 17.dp)
                        .height(2.dp)
                        .background(lineColor)
                )
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String, required: Boolean = false) {
    Text(
        text = buildAnnotatedString {
            append(text)
            if (required) withStyle(SpanStyle(color = SigapError)) { append(" *") }
        },
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        color = SigapText
    )
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun StepData(
    photoUris: List<Uri>,
    onOpenCamera: () -> Unit,
    onHapusFoto: (Int) -> Unit,
    category: String,
    onCategory: (String) -> Unit,
    kategoriLain: String,
    onKategoriLain: (String) -> Unit,
    title: String,
    onTitle: (String) -> Unit
) {
    val shape = RoundedCornerShape(16.dp)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        FieldLabel("Foto Kerusakan", required = true)
        Text(
            "Maksimal $MAKS_FOTO foto. Ketuk tanda silang untuk menghapus.",
            fontSize = 13.sp, color = SigapTextMuted
        )
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            photoUris.forEachIndexed { indeks, uri ->
                val bitmap = rememberUriBitmap(uri)
                Box(Modifier.size(width = 150.dp, height = 120.dp).clip(shape).background(Color(0xFFEFF5F5))) {
                    if (bitmap != null) {
                        Image(bitmap, "Foto ${indeks + 1}", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    }
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0x99000000))
                            .clickable { onHapusFoto(indeks) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Close, "Hapus foto", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
            if (photoUris.size < MAKS_FOTO) {
                Box(
                    Modifier
                        .size(width = 150.dp, height = 120.dp)
                        .clip(shape)
                        .background(Color(0xFFEFF5F5))
                        .border(1.dp, SigapBorder, shape)
                        .clickable(onClick = onOpenCamera),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.PhotoCamera, null, tint = SigapPrimaryDark, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("Tambah Foto", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SigapText)
                        Text("${photoUris.size}/$MAKS_FOTO", fontSize = 12.sp, color = SigapTextMuted)
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        FieldLabel("Kategori", required = true)
        SigapDropdown(category, UserData.categories, onCategory, "Pilih kategori")
        if (category == KATEGORI_LAIN) {
            Spacer(Modifier.height(10.dp))
            SigapTextField(
                kategoriLain, { onKategoriLain(it.take(30)) },
                "Tulis kategori kerusakan, contoh: Pintu",
                errorText = if (kategoriLain.isBlank()) "Kategori wajib diisi" else null
            )
        }
        Spacer(Modifier.height(20.dp))
        FieldLabel("Judul Laporan", required = true)
        SigapTextField(title, onTitle, "Contoh: AC tidak dingin")
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun StepLocation(
    faculty: String,
    building: String,
    floor: String,
    room: String,
    note: String,
    onFaculty: (String) -> Unit,
    onBuilding: (String) -> Unit,
    onFloor: (String) -> Unit,
    onRoom: (String) -> Unit,
    onNote: (String) -> Unit
) {
    val daftarFakultas = LocationData.fakultasSiap()
    val fakultas = daftarFakultas.firstOrNull { it.nama == faculty }
    val daftarGedung = fakultas?.let { LocationData.gedungSiap(it.id) }.orEmpty()
    val gedung = daftarGedung.firstOrNull { it.nama == building }
    val daftarLantai = gedung?.let { LocationData.lantaiSiap(it.id) }.orEmpty()
    val lantai = floor.removePrefix("Lantai ").toIntOrNull()
    val daftarRuangan = if (gedung != null && lantai != null) LocationData.ruanganDi(gedung.id, lantai) else emptyList()

    val lokasiLain = faculty == LOKASI_LAIN

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        FieldLabel("Lokasi", required = true)
        Text("Fakultas / Area", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SigapText)
        Spacer(Modifier.height(6.dp))
        SigapDropdown(faculty, daftarFakultas.map { it.nama } + LOKASI_LAIN, onFaculty, "Pilih fakultas atau area")
        Spacer(Modifier.height(14.dp))
        if (lokasiLain) {
            Text("Nama Tempat *", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SigapText)
            Spacer(Modifier.height(6.dp))
            SigapTextField(building, { onBuilding(it.take(60)) }, "Contoh: Lapangan, Masjid kampus, Halte Linus")
            Spacer(Modifier.height(14.dp))
            Text("Detail Lantai / Ruang (Opsional)", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SigapText)
            Spacer(Modifier.height(6.dp))
            SigapTextField(room, { onRoom(it.take(60)) }, "Contoh: Lantai 2, toilet pria")
            Spacer(Modifier.height(14.dp))
            Text("Keterangan (Opsional)", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SigapText)
            Spacer(Modifier.height(6.dp))
            SigapTextField(note, onNote, "Contoh: dekat pintu masuk utama")
            Spacer(Modifier.height(16.dp))
            return@Column
        }

        Text("Gedung", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SigapText)
        Spacer(Modifier.height(6.dp))
        SigapDropdown(building, daftarGedung.map { it.nama }, onBuilding, if (fakultas == null) "Pilih fakultas dulu" else "Pilih gedung")
        Spacer(Modifier.height(14.dp))
        LaunchedEffect(gedung?.id, daftarLantai.size) {
            if (gedung != null && daftarLantai.size == 1 && floor.isBlank()) onFloor("Lantai ${daftarLantai[0]}")
        }
        LaunchedEffect(gedung?.id, lantai, daftarRuangan.size) {
            if (daftarRuangan.size == 1 && room.isBlank()) onRoom(daftarRuangan[0].nama)
        }
        if (gedung == null || daftarLantai.size > 1) {
            Text("Lantai", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SigapText)
            Spacer(Modifier.height(6.dp))
            SigapDropdown(floor, daftarLantai.map { "Lantai $it" }, onFloor, if (gedung == null) "Pilih gedung dulu" else "Pilih lantai")
            Spacer(Modifier.height(14.dp))
        }
        if (gedung == null || daftarRuangan.size != 1) {
            Text("Ruangan", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SigapText)
            Spacer(Modifier.height(6.dp))
            SigapDropdown(room, daftarRuangan.map { it.nama }, onRoom, if (lantai == null) "Pilih lantai dulu" else "Pilih ruangan")
            Spacer(Modifier.height(14.dp))
        }
        Text("Keterangan (Opsional)", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SigapText)
        Spacer(Modifier.height(6.dp))
        SigapTextField(note, onNote, "Contoh: sisi kiri ruang, dekat jendela")
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun StepConfirm(
    category: String,
    title: String,
    lokasi: String,
    note: String
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Konfirmasi Laporan", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
        Spacer(Modifier.height(12.dp))
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SigapSurface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                ConfirmRow(Icons.Outlined.Category, "Kategori") { ConfirmValue(category) }
                ConfirmRow(Icons.Outlined.EditNote, "Judul") { ConfirmValue(title) }
                ConfirmRow(Icons.Outlined.LocationOn, "Lokasi") {
                    ConfirmValue(lokasi)
                    if (note.isNotBlank()) ConfirmValue("Keterangan: $note")
                }
            }
        }
    }
}

@Composable
private fun ConfirmRow(icon: ImageVector, label: String, content: @Composable ColumnScope.() -> Unit) {
    Row {
        Icon(icon, null, tint = SigapPrimaryDark, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(16.dp))
        Column {
            Text(label, fontSize = 14.sp, color = SigapTextMuted)
            Spacer(Modifier.height(2.dp))
            content()
        }
    }
}

@Composable
private fun ConfirmValue(text: String) {
    Text(text, fontSize = 17.sp, color = SigapText)
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CreateReportScreenPreview() {
    SigapTheme { CreateReportScreen({}, {}) }
}