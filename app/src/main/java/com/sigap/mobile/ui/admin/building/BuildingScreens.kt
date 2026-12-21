package com.sigap.mobile.ui.admin.building

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.ui.components.SigapDropdown
import com.kampus.sigap.ui.components.SigapLoadingDialog
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.LocationData
import com.sigap.mobile.ui.admin.*

@Composable
private fun KerangkaDaftar(
    judulAtas: String,
    judulDaftar: String,
    keterangan: String?,
    onBack: () -> Unit,
    onTambah: () -> Unit,
    kosong: Boolean,
    teksKosong: String,
    cari: (@Composable () -> Unit)? = null,
    isi: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    Scaffold(containerColor = SigapBackground, topBar = { SigapTopBar(judulAtas, onBack, centerTitle = true) }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    if (keterangan != null && cari == null) {
                        Text(keterangan, fontSize = 15.sp, color = SigapTextMuted)
                        Spacer(Modifier.height(12.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(judulDaftar, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = SigapText, modifier = Modifier.weight(1f))
                        TombolTambah(onTambah)
                    }
                    if (keterangan != null && cari != null) {
                        Spacer(Modifier.height(12.dp))
                        Text(keterangan, fontSize = 15.sp, color = SigapTextMuted)
                    }
                    if (cari != null) {
                        Spacer(Modifier.height(12.dp))
                        cari()
                    }
                }
            }
            if (kosong) {
                item {
                    Text(
                        teksKosong, color = SigapTextMuted, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                    )
                }
            }
            isi()
        }
    }
}

@Composable
fun FacultyListScreen(
    onBack: () -> Unit,
    onBuka: (String) -> Unit,
    onTambah: () -> Unit,
    onUbah: (String) -> Unit
) {
    val context = LocalContext.current
    var cari by rememberSaveable { mutableStateOf("") }
    var hapusId by remember { mutableStateOf<String?>(null) }
    val kunci = cari.trim().lowercase()
    val daftar = LocationData.fakultas.filter { kunci.isEmpty() || it.nama.lowercase().contains(kunci) || it.kode.lowercase().contains(kunci) }

    KerangkaDaftar(
        judulAtas = "Kelola Gedung",
        judulDaftar = "Daftar Fakultas",
        keterangan = "Pilih fakultas untuk melihat daftar gedungnya.",
        onBack = onBack,
        onTambah = onTambah,
        kosong = daftar.isEmpty(),
        teksKosong = "Belum ada fakultas. Ketuk Tambah untuk membuat fakultas pertama.",
        cari = { KotakCari(cari, { cari = it }, "Cari nama fakultas...") }
    ) {
        items(daftar, key = { it.id }) { f ->
            KartuData(
                judul = f.nama,
                keterangan = keteranganFakultas(f.id, f.kode),
                onUbah = { onUbah(f.id) },
                onHapus = { hapusId = f.id },
                onBuka = { onBuka(f.id) }
            )
        }
    }

    val f = hapusId?.let { LocationData.cariFakultas(it) }
    if (f != null) {
        LembarHapus(
            judul = "Hapus ${f.nama}?",
            pesan = "Semua gedung dan ruangan di dalam fakultas ini akan ikut terhapus. Tindakan ini tidak dapat dibatalkan.",
            onHapus = {
                hapusId = null
                LocationData.hapusFakultas(f.id) { if (!it) Toast.makeText(context, "Gagal menghapus fakultas", Toast.LENGTH_SHORT).show() }
            },
            onBatal = { hapusId = null }
        )
    }
}

private fun keteranganFakultas(id: String, kode: String): String {
    val gedung = LocationData.gedungDi(id)
    val ruangan = LocationData.ruangan.count { it.idFakultas == id }
    return when {
        gedung.isEmpty() -> "ID: $kode · belum ada gedung, belum bisa dipilih pengguna"
        ruangan == 0 -> "ID: $kode · ${gedung.size} gedung · belum ada ruangan, belum bisa dipilih pengguna"
        else -> "ID: $kode · ${gedung.size} gedung · $ruangan ruangan"
    }
}

@Composable
fun BuildingListScreen(
    idFakultas: String,
    onBack: () -> Unit,
    onBuka: (String) -> Unit,
    onTambah: () -> Unit,
    onUbah: (String) -> Unit
) {
    val context = LocalContext.current
    var hapusId by remember { mutableStateOf<String?>(null) }
    val fakultas = LocationData.cariFakultas(idFakultas)
    val daftar = LocationData.gedungDi(idFakultas)

    KerangkaDaftar(
        judulAtas = fakultas?.nama ?: "Gedung",
        judulDaftar = "Daftar gedung",
        keterangan = "Pilih gedung untuk melihat ruangannya.",
        onBack = onBack,
        onTambah = onTambah,
        kosong = daftar.isEmpty(),
        teksKosong = "Belum ada gedung di fakultas ini."
    ) {
        items(daftar, key = { it.id }) { g ->
            KartuData(
                judul = g.nama,
                keterangan = "ID: ${g.kode} · ${g.jumlahLantai} lantai · " +
                        LocationData.ruanganDi(g.id).size.let { if (it == 0) "belum ada ruangan, belum bisa dipilih pengguna" else "$it ruangan" },
                onUbah = { onUbah(g.id) },
                onHapus = { hapusId = g.id },
                onBuka = { onBuka(g.id) }
            )
        }
    }

    val g = hapusId?.let { LocationData.cariGedung(it) }
    if (g != null) {
        LembarHapus(
            judul = "Hapus ${g.nama}?",
            pesan = "Semua ruangan di gedung ini akan ikut terhapus. Tindakan ini tidak dapat dibatalkan.",
            onHapus = {
                hapusId = null
                LocationData.hapusGedung(g.id) { if (!it) Toast.makeText(context, "Gagal menghapus gedung", Toast.LENGTH_SHORT).show() }
            },
            onBatal = { hapusId = null }
        )
    }
}

@Composable
fun RoomListScreen(
    idGedung: String,
    onBack: () -> Unit,
    onTambah: () -> Unit,
    onUbah: (String) -> Unit
) {
    val context = LocalContext.current
    var hapusId by remember { mutableStateOf<String?>(null) }
    val gedung = LocationData.cariGedung(idGedung)
    val daftar = LocationData.ruanganDi(idGedung)

    KerangkaDaftar(
        judulAtas = gedung?.nama ?: "Ruangan",
        judulDaftar = "Daftar ruangan",
        keterangan = null,
        onBack = onBack,
        onTambah = onTambah,
        kosong = daftar.isEmpty(),
        teksKosong = "Belum ada ruangan di gedung ini."
    ) {
        items(daftar, key = { it.id }) { r ->
            KartuData(
                judul = r.nama,
                keterangan = "ID: ${r.kode} · Lantai ${r.lantai}",
                onUbah = { onUbah(r.id) },
                onHapus = { hapusId = r.id }
            )
        }
    }

    val r = hapusId?.let { id -> LocationData.ruangan.firstOrNull { it.id == id } }
    if (r != null) {
        LembarHapus(
            judul = "Hapus ${r.nama}?",
            pesan = "Ruangan ini tidak akan tampil lagi pada pilihan lokasi pengguna. Tindakan ini tidak dapat dibatalkan.",
            onHapus = {
                hapusId = null
                LocationData.hapusRuangan(r.id) { if (!it) Toast.makeText(context, "Gagal menghapus ruangan", Toast.LENGTH_SHORT).show() }
            },
            onBatal = { hapusId = null }
        )
    }
}

@Composable
private fun KerangkaForm(
    judulAtas: String,
    judul: String,
    keterangan: String,
    catatanBawah: String,
    bisaSimpan: Boolean,
    menyimpan: Boolean,
    onBack: () -> Unit,
    onSimpan: () -> Unit,
    isi: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar(judulAtas, onBack, centerTitle = true) },
        bottomBar = { TombolBatalSimpan(onBatal = onBack, onSimpan = onSimpan, aktif = bisaSimpan && !menyimpan) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)
        ) {
            Text(judul, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
            Spacer(Modifier.height(4.dp))
            Text(keterangan, fontSize = 14.sp, color = SigapTextMuted)
            isi()
            TeksBantuan(catatanBawah)
        }
    }
    SigapLoadingDialog(tampil = menyimpan, judul = "Menyimpan...")
}

private fun selesaiSimpan(context: android.content.Context, berhasil: Boolean, onBack: () -> Unit) {
    if (berhasil) onBack()
    else Toast.makeText(context, "Gagal menyimpan. Periksa koneksi internet.", Toast.LENGTH_SHORT).show()
}

private fun gagalSimpan(context: android.content.Context) =
    Toast.makeText(context, "Gagal menyimpan. Periksa koneksi internet.", Toast.LENGTH_SHORT).show()

@Composable
fun FacultyFormScreen(id: String, onBack: () -> Unit, onLanjut: (String) -> Unit = {}) {
    val lama = LocationData.cariFakultas(id)
    val context = LocalContext.current
    var nama by rememberSaveable { mutableStateOf(lama?.nama.orEmpty()) }
    var kode by rememberSaveable { mutableStateOf(lama?.kode.orEmpty()) }
    var menyimpan by remember { mutableStateOf(false) }

    KerangkaForm(
        judulAtas = if (id.isBlank()) "Tambah Fakultas" else "Edit Fakultas",
        judul = if (id.isBlank()) "Fakultas baru" else "Ubah data fakultas",
        keterangan = if (id.isBlank()) "Tambahkan fakultas sebelum membuat gedung dan ruangan di dalamnya."
        else "Perbarui nama atau ID fakultas.",
        catatanBawah = if (id.isBlank()) "Setelah disimpan, kamu langsung diarahkan ke Tambah Gedung. Fakultas baru tampil " +
                "di pilihan lokasi pengguna setelah punya minimal satu gedung dan satu ruangan."
        else "Perubahan nama akan tampil pada pilihan lokasi pengguna.",
        bisaSimpan = nama.isNotBlank() && kode.isNotBlank(),
        menyimpan = menyimpan,
        onBack = onBack,
        onSimpan = {
            menyimpan = true
            LocationData.simpanFakultas(id, nama.trim(), kode.trim().uppercase()) { idBaru ->
                menyimpan = false
                when {
                    idBaru == null -> gagalSimpan(context)
                    id.isBlank() -> {
                        Toast.makeText(context, "Fakultas disimpan. Sekarang tambahkan gedungnya.", Toast.LENGTH_LONG).show()
                        onLanjut(idBaru)
                    }
                    else -> onBack()
                }
            }
        }
    ) {
        LabelIsian("Nama fakultas", wajib = true)
        IsianTeks(nama, { nama = it.take(60) }, "Masukkan nama fakultas")
        LabelIsian("ID fakultas", wajib = true)
        IsianTeks(kode, { kode = it.take(10) }, "Contoh: FT")
    }
}

@Composable
fun BuildingFormScreen(id: String, idFakultasAwal: String, onBack: () -> Unit, onLanjut: (String) -> Unit = {}) {
    val lama = LocationData.cariGedung(id)
    val context = LocalContext.current
    var idFakultas by rememberSaveable { mutableStateOf(lama?.idFakultas ?: idFakultasAwal) }
    var nama by rememberSaveable { mutableStateOf(lama?.nama.orEmpty()) }
    var kode by rememberSaveable { mutableStateOf(lama?.kode.orEmpty()) }
    var lantai by rememberSaveable { mutableStateOf(lama?.jumlahLantai?.toString().orEmpty()) }
    var menyimpan by remember { mutableStateOf(false) }
    val jumlahLantai = lantai.toIntOrNull() ?: 0

    KerangkaForm(
        judulAtas = if (id.isBlank()) "Tambah Gedung" else "Edit Gedung",
        judul = if (id.isBlank()) "Gedung baru" else "Ubah data gedung",
        keterangan = if (id.isBlank()) "Tentukan fakultas yang menggunakan gedung ini."
        else "Perbarui fakultas, nama, ID, atau jumlah lantai.",
        catatanBawah = if (id.isBlank()) "Setelah disimpan, kamu langsung diarahkan ke Tambah Ruangan. Gedung tampil di " +
                "pilihan lokasi pengguna setelah punya minimal satu ruangan."
        else "Perubahan akan memengaruhi pilihan lokasi pengguna.",
        bisaSimpan = idFakultas.isNotBlank() && nama.isNotBlank() && kode.isNotBlank() && jumlahLantai in 1..50,
        menyimpan = menyimpan,
        onBack = onBack,
        onSimpan = {
            menyimpan = true
            LocationData.simpanGedung(id, idFakultas, nama.trim(), kode.trim().uppercase(), jumlahLantai) { idBaru ->
                menyimpan = false
                when {
                    idBaru == null -> gagalSimpan(context)
                    id.isBlank() -> {
                        Toast.makeText(context, "Gedung disimpan. Sekarang tambahkan ruangannya.", Toast.LENGTH_LONG).show()
                        onLanjut(idBaru)
                    }
                    else -> onBack()
                }
            }
        }
    ) {
        LabelIsian("Fakultas", wajib = true)
        SigapDropdown(
            LocationData.cariFakultas(idFakultas)?.nama.orEmpty(),
            LocationData.fakultas.map { it.nama },
            { pilih -> idFakultas = LocationData.fakultas.firstOrNull { it.nama == pilih }?.id.orEmpty() },
            "Pilih fakultas"
        )
        LabelIsian("Nama gedung", wajib = true)
        IsianTeks(nama, { nama = it.take(40) }, "Masukkan nama gedung")
        LabelIsian("ID gedung", wajib = true)
        IsianTeks(kode, { kode = it.take(10) }, "Contoh: GA")
        LabelIsian("Jumlah lantai", wajib = true)
        IsianTeks(lantai, { lantai = it.filter { c -> c.isDigit() }.take(2) }, "Contoh: 2", angka = true)
    }
}

@Composable
fun RoomFormScreen(id: String, idGedungAwal: String, onBack: () -> Unit) {
    val lama = LocationData.ruangan.firstOrNull { it.id == id }
    val gedungAwal = LocationData.cariGedung(lama?.idGedung ?: idGedungAwal)
    val context = LocalContext.current
    var idFakultas by rememberSaveable { mutableStateOf(gedungAwal?.idFakultas.orEmpty()) }
    var idGedung by rememberSaveable { mutableStateOf(gedungAwal?.id.orEmpty()) }
    var lantai by rememberSaveable { mutableStateOf(lama?.lantai ?: 1) }
    var nama by rememberSaveable { mutableStateOf(lama?.nama.orEmpty()) }
    var kode by rememberSaveable { mutableStateOf(lama?.kode.orEmpty()) }
    var menyimpan by remember { mutableStateOf(false) }
    val gedung = LocationData.cariGedung(idGedung)
    val jumlahLantai = gedung?.jumlahLantai ?: 0

    KerangkaForm(
        judulAtas = if (id.isBlank()) "Tambah Ruangan" else "Edit Ruangan",
        judul = if (id.isBlank()) "Ruang kelas baru" else "Ubah data ruangan",
        keterangan = if (id.isBlank()) "Tempatkan ruang kelas pada gedung dan lantai yang sesuai."
        else "Perbarui lantai, nama, atau ID ruangan.",
        catatanBawah = if (id.isBlank()) "Contoh nama ruangan: Ruang A202."
        else "Perubahan akan memengaruhi pilihan lokasi pengguna.",
        bisaSimpan = idFakultas.isNotBlank() && gedung != null && lantai in 1..jumlahLantai &&
                nama.isNotBlank() && kode.isNotBlank(),
        menyimpan = menyimpan,
        onBack = onBack,
        onSimpan = {
            menyimpan = true
            LocationData.simpanRuangan(id, idFakultas, idGedung, lantai, nama.trim(), kode.trim().uppercase()) {
                menyimpan = false
                selesaiSimpan(context, it, onBack)
            }
        }
    ) {
        LabelIsian("Fakultas", wajib = true)
        SigapDropdown(
            LocationData.cariFakultas(idFakultas)?.nama.orEmpty(),
            LocationData.fakultas.map { it.nama },
            { pilih ->
                idFakultas = LocationData.fakultas.firstOrNull { it.nama == pilih }?.id.orEmpty()
                idGedung = ""
            },
            "Pilih fakultas"
        )
        LabelIsian("Gedung", wajib = true)
        val pilihanGedung = LocationData.gedungDi(idFakultas)
        SigapDropdown(
            gedung?.nama.orEmpty(),
            pilihanGedung.map { it.nama },
            { pilih ->
                idGedung = pilihanGedung.firstOrNull { it.nama == pilih }?.id.orEmpty()
                lantai = 1
            },
            "Pilih gedung"
        )
        LabelIsian("Lantai", wajib = true)
        SigapDropdown(
            if (jumlahLantai > 0) "Lantai $lantai" else "",
            (1..jumlahLantai).map { "Lantai $it" },
            { pilih -> lantai = pilih.removePrefix("Lantai ").toIntOrNull() ?: 1 },
            "Pilih lantai"
        )
        LabelIsian("Nama ruangan", wajib = true)
        IsianTeks(nama, { nama = it.take(40) }, "Masukkan nama ruangan")
        LabelIsian("ID ruangan", wajib = true)
        IsianTeks(kode, { kode = it.take(10) }, "Contoh: RA202")
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DaftarFakultasScreenPreview() {
    SigapTheme { FacultyListScreen({}, {}, {}, {}) }
}