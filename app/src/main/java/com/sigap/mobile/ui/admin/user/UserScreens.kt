package com.sigap.mobile.ui.admin.user

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material3.*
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
import com.kampus.sigap.ui.components.SigapFilterChip
import com.kampus.sigap.ui.components.SigapLoadingDialog
import com.kampus.sigap.ui.components.SigapOutlinedButton
import com.kampus.sigap.ui.components.SigapTextField
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.components.PasswordRequirements
import com.kampus.sigap.ui.components.isStrongPassword
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.AdminData
import com.sigap.mobile.data.model.LaporanStatus
import com.sigap.mobile.data.model.Pengguna
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.kampus.sigap.ui.components.sigapSwitchColors
import com.sigap.mobile.data.model.Peran
import com.sigap.mobile.ui.admin.*

@Composable
fun ManageUsersScreen(
    onBack: () -> Unit,
    onTabSelected: (AdminTab) -> Unit,
    onTambah: () -> Unit,
    onPenggunaClick: (String) -> Unit
) {
    var cari by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("") }
    val kunci = cari.trim().lowercase()
    val daftar = AdminData.pengguna.filter { p ->
        (filter.isEmpty() || p.peran.name == filter) &&
                (kunci.isEmpty() || p.nama.lowercase().contains(kunci) || p.nomorIdentitas.contains(kunci))
    }

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Kelola Pengguna", onBack) },
        bottomBar = { AdminBottomBar(AdminTab.Kelola, onTabSelected) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                KotakCari(cari, { cari = it }, "Cari nama, NIM, atau NIP...", Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                TombolTambah(onTambah)
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SigapFilterChip("Semua", filter.isEmpty(), { filter = "" })
                Peran.entries.forEach { p -> SigapFilterChip(p.label, filter == p.name, { filter = p.name }) }
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (daftar.isEmpty()) {
                    item {
                        Text(
                            "Belum ada pengguna.", color = SigapTextMuted, textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                        )
                    }
                }
                items(daftar, key = { it.uid }) { KartuPengguna(it) { onPenggunaClick(it.uid) } }
                item {
                    Text("Total pengguna: ${daftar.size}", fontSize = 13.sp, color = SigapTextMuted)
                }
            }
        }
    }
}

@Composable
private fun KartuPengguna(p: Pengguna, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SigapSurface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarInisial(p.nama, 52)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(p.nama, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Text("${p.peran.idLabel} ${p.nomorIdentitas}", fontSize = 13.sp, color = SigapTextMuted)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (p.aktif) ChipLabel(p.peran.label, SigapTint, SigapPrimaryDark)
                else ChipLabel(p.peran.label, Color(0xFFE5E7EB), SigapTextMuted)
                Spacer(Modifier.width(8.dp))
                Text(if (p.aktif) "Aktif" else "Non-Aktif", fontSize = 13.sp, color = SigapTextMuted)
            }
            val jumlah = AdminData.laporan.count { it.idPelapor == p.uid }
            Text("$jumlah laporan", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SigapPrimaryDark,
                modifier = Modifier.padding(top = 4.dp))
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SigapText)
    }
}

@Composable
fun UserFormScreen(
    uid: String,
    onBack: () -> Unit,
    onTabSelected: (AdminTab) -> Unit,
    onSelesai: () -> Unit
) {
    val lama = AdminData.cariPengguna(uid)
    val modeTambah = uid.isBlank()
    val context = LocalContext.current

    var nama by rememberSaveable { mutableStateOf(lama?.nama.orEmpty()) }
    var nomor by rememberSaveable { mutableStateOf(lama?.nomorIdentitas.orEmpty()) }
    var email by rememberSaveable { mutableStateOf(lama?.email.orEmpty()) }
    var sandi by rememberSaveable { mutableStateOf("") }
    var peran by rememberSaveable { mutableStateOf(lama?.peran ?: Peran.Mahasiswa) }
    var aktif by rememberSaveable { mutableStateOf(lama?.aktif ?: true) }
    var menyimpan by remember { mutableStateOf(false) }
    var pesanError by remember { mutableStateOf<String?>(null) }
    var cobaSimpan by remember { mutableStateOf(false) }
    var tampilHapus by remember { mutableStateOf(false) }

    val emailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val errorNama = if (cobaSimpan && nama.isBlank()) "Nama lengkap wajib diisi" else null
    val errorNomor = if (cobaSimpan && nomor.isBlank()) "NIM / NIP / ID wajib diisi" else null
    val errorEmail = when {
        !modeTambah -> null
        email.isEmpty() && cobaSimpan -> "Email wajib diisi"
        email.isNotEmpty() && !emailValid -> "Email harus berisi @ dan domain yang benar, contoh: nama@gmail.com"
        else -> null
    }
    val errorSandi = when {
        !modeTambah -> null
        sandi.isEmpty() && cobaSimpan -> "Kata sandi wajib diisi"
        cobaSimpan && !isStrongPassword(sandi) -> "Kata sandi belum memenuhi syarat di bawah"
        else -> null
    }
    val dataLengkap = nama.isNotBlank() && nomor.isNotBlank() &&
            (!modeTambah || (emailValid && isStrongPassword(sandi)))
    val bisaSimpan = !menyimpan

    fun simpan() {
        cobaSimpan = true
        if (!dataLengkap) return
        menyimpan = true
        pesanError = null
        if (modeTambah) {
            AdminData.buatPengguna(context, nama.trim(), nomor.trim(), email.trim(), sandi, peran, aktif) { error ->
                menyimpan = false
                if (error == null) {
                    Toast.makeText(context, "Pengguna ditambahkan. Tautan verifikasi dikirim ke email.", Toast.LENGTH_LONG).show()
                    onSelesai()
                } else pesanError = error
            }
        } else {
            AdminData.ubahPengguna(uid, nama.trim(), nomor.trim(), peran, aktif) { berhasil ->
                menyimpan = false
                if (berhasil) {
                    Toast.makeText(context, "Perubahan disimpan", Toast.LENGTH_SHORT).show()
                    onSelesai()
                } else pesanError = "Gagal menyimpan perubahan. Coba lagi."
            }
        }
    }

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar(if (modeTambah) "Tambah Pengguna" else "Detail Pengguna", onBack) },
        bottomBar = { AdminBottomBar(AdminTab.Kelola, onTabSelected) }
    ) { padding ->
        if (!modeTambah && lama == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Pengguna tidak ditemukan", color = SigapTextMuted)
            }
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Text(
                if (modeTambah) "Lengkapi data untuk membuat akun kampus baru." else "Ubah data pengguna sesuai dengan keperluan.",
                fontSize = 14.sp, color = SigapTextMuted
            )
            Spacer(Modifier.height(14.dp))

            KartuForm {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Badge, null, tint = SigapPrimaryDark)
                    Spacer(Modifier.width(10.dp))
                    Text("Identitas pengguna", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SigapText)
                }
                LabelKecil("Nama lengkap", wajib = true)
                IsianTeks(nama, { nama = it.take(60) }, "Masukkan nama lengkap")
                TeksError(errorNama)
                LabelKecil("NIM / NIP / ID", wajib = true)
                IsianTeks(nomor, { nomor = it.filter { c -> c.isLetterOrDigit() }.take(25) }, "Masukkan NIM, NIP, atau ID", angka = true)
                TeksError(errorNomor)
            }

            if (!modeTambah) {
                Spacer(Modifier.height(14.dp))
                RingkasanLaporan(uid)
            }
            Spacer(Modifier.height(14.dp))

            KartuForm {
                Text("Akun dan akses", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SigapText)
                LabelKecil("Email", wajib = modeTambah)
                IsianTeks(email, { email = it.trim() }, "Masukkan email", aktif = modeTambah)
                TeksError(errorEmail)
                if (!modeTambah) TeksBantuan(
                    "Email akun hanya bisa diganti oleh pengguna sendiri lewat Profil > Ubah Email, " +
                            "karena perlu verifikasi dari email baru."
                )

                LabelKecil("Kata Sandi", wajib = modeTambah)
                if (modeTambah) {
                    SigapTextField(sandi, { sandi = it }, "Buat kata sandi", isPassword = true, errorText = errorSandi)
                    if (sandi.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        PasswordRequirements(sandi)
                    }
                } else {
                    SigapOutlinedButton(
                        "Kirim email reset kata sandi",
                        {
                            AdminData.kirimResetSandi(email) { berhasil ->
                                Toast.makeText(
                                    context,
                                    if (berhasil) "Tautan reset dikirim ke $email" else "Gagal mengirim email reset",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text("Peran pengguna", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SigapText)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Peran.entries.forEach { p -> ChipPeran(p.label, peran == p) { peran = p } }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Aktifkan akun", fontSize = 15.sp, color = SigapText, modifier = Modifier.weight(1f))
                    Switch(checked = aktif, onCheckedChange = { aktif = it }, colors = sigapSwitchColors())
                }
                if (!aktif) TeksBantuan("Akun nonaktif tidak bisa masuk ke aplikasi.")
            }

            if (pesanError != null) {
                Spacer(Modifier.height(12.dp))
                Text(pesanError.orEmpty(), color = SigapError, fontSize = 14.sp)
            }
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (bisaSimpan) SigapGradient else androidx.compose.ui.graphics.SolidColor(SigapDisabled))
                    .clickable(enabled = bisaSimpan) { simpan() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (modeTambah) {
                    Icon(Icons.Filled.Add, null, tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    if (modeTambah) "Tambah Pengguna" else "Simpan Perubahan",
                    color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
            }
            if (!modeTambah) {
                Spacer(Modifier.height(12.dp))
                TombolMerah("Hapus Pengguna", { tampilHapus = true }, Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(20.dp))
        }
    }
    if (tampilHapus) {
        LembarHapus(
            judul = "Hapus pengguna ini?",
            pesan = "Profil ${lama?.nama.orEmpty()} dihapus dan akun ini tidak bisa masuk lagi. " +
                    "Laporan yang pernah dibuat tetap tersimpan.",
            onHapus = {
                tampilHapus = false
                menyimpan = true
                AdminData.hapusPengguna(uid) { berhasil ->
                    menyimpan = false
                    if (berhasil) {
                        Toast.makeText(context, "Pengguna dihapus", Toast.LENGTH_SHORT).show()
                        onSelesai()
                    } else {
                        Toast.makeText(context, "Gagal menghapus pengguna. Coba lagi.", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onBatal = { tampilHapus = false }
        )
    }
    SigapLoadingDialog(tampil = menyimpan, judul = if (modeTambah) "Membuat akun..." else "Menyimpan perubahan...")
}

@Composable
private fun KartuForm(isi: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SigapSurface).padding(16.dp),
        content = isi
    )
}

@Composable
private fun LabelKecil(teks: String, wajib: Boolean = false) {
    Spacer(Modifier.height(12.dp))
    Text(
        buildAnnotatedString {
            append(teks)
            if (wajib) withStyle(SpanStyle(color = SigapError)) { append(" *") }
        },
        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SigapText
    )
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun TeksError(pesan: String?) {
    if (pesan == null) return
    Text(pesan, fontSize = 12.sp, color = SigapError, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun RingkasanLaporan(uid: String) {
    val milik = AdminData.laporan.filter { it.idPelapor == uid }
    KartuForm {
        Text("Laporan pengguna (${milik.size})", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SigapText)
        Spacer(Modifier.height(10.dp))
        LaporanStatus.entries.chunked(3).forEach { baris ->
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                baris.forEach { st ->
                    val warna = st.keReportStatus()
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(warna.background).padding(10.dp)
                    ) {
                        Text("${milik.count { it.status == st }}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = warna.foreground)
                        Text(st.label, fontSize = 11.sp, color = warna.foreground, lineHeight = 14.sp)
                    }
                }
                repeat(3 - baris.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ChipPeran(label: String, dipilih: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (dipilih) SigapPrimary else Color(0xFFE8EEEF))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dipilih) {
            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (dipilih) Color.White else SigapText)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun FormPenggunaScreenPreview() {
    SigapTheme { UserFormScreen("", {}, {}, {}) }
}