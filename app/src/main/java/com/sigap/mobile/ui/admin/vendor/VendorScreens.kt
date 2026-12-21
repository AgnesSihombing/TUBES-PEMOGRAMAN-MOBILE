package com.sigap.mobile.ui.admin.vendor

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.ui.graphics.Color
import com.kampus.sigap.ui.components.sigapSwitchColors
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
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.AdminData
import com.sigap.mobile.data.Vendor
import com.sigap.mobile.ui.admin.*

fun formatWa(wa: String): String {
    val d = wa.filter { it.isDigit() }
    return when {
        d.length <= 3 -> d
        d.length <= 7 -> "${d.take(3)}-${d.drop(3)}"
        else -> "${d.take(3)}-${d.drop(3).take(4)}-${d.drop(7)}"
    }
}

@Composable
fun ManageVendorScreen(
    onBack: () -> Unit,
    onTabSelected: (AdminTab) -> Unit,
    onTambah: () -> Unit,
    onVendorClick: (String) -> Unit
) {
    var cari by rememberSaveable { mutableStateOf("") }
    val kunci = cari.trim().lowercase()
    val daftar = AdminData.vendor.filter { kunci.isEmpty() || it.nama.lowercase().contains(kunci) || it.wa.contains(kunci) }

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Kelola Vendor", onBack) },
        bottomBar = { AdminBottomBar(AdminTab.Kelola, onTabSelected) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                KotakCari(cari, { cari = it }, "Cari nama vendor...", Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                TombolTambah(onTambah)
            }
            LazyColumn(
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (daftar.isEmpty()) {
                    item {
                        Text(
                            "Belum ada vendor.", color = SigapTextMuted, textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                        )
                    }
                }
                items(daftar, key = { it.id }) { KartuVendor(it) { onVendorClick(it.id) } }
                item { Text("Total vendor: ${daftar.size}", fontSize = 13.sp, color = SigapTextMuted) }
            }
        }
    }
}

@Composable
private fun KartuVendor(v: Vendor, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SigapSurface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarInisial(v.nama, 48)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(v.nama, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Text("WA +62 ${formatWa(v.wa)}", fontSize = 13.sp, color = SigapTextMuted)
            Spacer(Modifier.height(4.dp))
            if (v.aktif) ChipLabel("Aktif", SigapTint, SigapPrimaryDark)
            else ChipLabel("Nonaktif", Color(0xFFE5E7EB), SigapTextMuted)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SigapText)
    }
}

@Composable
fun VendorFormScreen(
    id: String,
    onBack: () -> Unit,
    onTabSelected: (AdminTab) -> Unit
) {
    val lama = AdminData.cariVendor(id)
    val modeTambah = id.isBlank()
    val context = LocalContext.current
    var nama by rememberSaveable { mutableStateOf(lama?.nama.orEmpty()) }
    var alamat by rememberSaveable { mutableStateOf(lama?.alamat.orEmpty()) }
    var wa by rememberSaveable { mutableStateOf(lama?.wa.orEmpty()) }
    var aktif by rememberSaveable { mutableStateOf(lama?.aktif ?: true) }
    var menyimpan by remember { mutableStateOf(false) }
    var tampilHapus by remember { mutableStateOf(false) }
    val jumlahDipakai = AdminData.laporan.count { it.idVendor == id && id.isNotBlank() }
    val bisaSimpan = nama.isNotBlank() && alamat.isNotBlank() && wa.length >= 9 && !menyimpan

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar(if (modeTambah) "Tambah Vendor" else "Edit Vendor", onBack) },
        bottomBar = {
            Column {
                TombolBatalSimpan(
                    onBatal = onBack,
                    onSimpan = {
                        menyimpan = true
                        AdminData.simpanVendor(id, nama.trim(), alamat.trim(), wa, aktif) { berhasil ->
                            menyimpan = false
                            if (berhasil) onBack()
                            else Toast.makeText(context, "Gagal menyimpan vendor. Coba lagi.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    aktif = bisaSimpan,
                    teksSimpan = if (modeTambah) "Simpan" else "Simpan Perubahan"
                )
                AdminBottomBar(AdminTab.Kelola, onTabSelected)
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
        ) {
            LabelIsian("Nama Vendor", wajib = true)
            IsianTeks(nama, { nama = it.take(60) }, "Contoh: CV Sejuk Teknik")
            LabelIsian("Alamat", wajib = true)
            IsianTeks(alamat, { alamat = it.take(120) }, "Masukkan alamat")
            LabelIsian("Nomor WhatsApp", wajib = true)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.height(56.dp).clip(RoundedCornerShape(12.dp)).background(Ab).padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+62", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SigapText)
                }
                Spacer(Modifier.width(10.dp))
                IsianTeks(
                    wa,
                    { wa = it.filter { c -> c.isDigit() }.trimStart('0').take(13) },
                    "81234567890",
                    angka = true
                )
            }
            TeksBantuan("Tanpa angka 0 di depan. Nomor ini dipakai untuk mengirim pesan penugasan otomatis lewat WhatsApp.")
            if (!modeTambah && jumlahDipakai > 0) {
                TeksBantuan("Perubahan nama dan nomor WA ikut diperbarui di $jumlahDipakai laporan yang memakai vendor ini.")
            }

            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(SigapSurface).padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Status Vendor", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SigapText)
                    Text(
                        if (aktif) "Aktif, bisa dipilih saat menugaskan laporan" else "Nonaktif, tidak bisa dipilih saat menugaskan laporan",
                        fontSize = 13.sp, color = SigapTextMuted
                    )
                }
                Switch(checked = aktif, onCheckedChange = { aktif = it }, colors = sigapSwitchColors())
            }

            if (!modeTambah) {
                Spacer(Modifier.height(20.dp))
                TombolMerah("Hapus Vendor", { tampilHapus = true }, Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(20.dp))
        }
    }
    if (tampilHapus) {
        LembarHapus(
            judul = "Hapus vendor ini?",
            pesan = "Vendor \"${lama?.nama.orEmpty()}\" akan dihapus. Laporan lama tetap menyimpan nama vendor ini.",
            onHapus = {
                tampilHapus = false
                menyimpan = true
                AdminData.hapusVendor(id) { berhasil ->
                    menyimpan = false
                    if (berhasil) {
                        Toast.makeText(context, "Vendor dihapus", Toast.LENGTH_SHORT).show()
                        onBack()
                    } else {
                        Toast.makeText(context, "Gagal menghapus vendor. Coba lagi.", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onBatal = { tampilHapus = false }
        )
    }
    SigapLoadingDialog(tampil = menyimpan, judul = "Menyimpan vendor...")
}

private val Ab = androidx.compose.ui.graphics.Color(0xFFE8EEEF)

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun FormVendorScreenPreview() {
    SigapTheme { VendorFormScreen("", {}, {}) }
}