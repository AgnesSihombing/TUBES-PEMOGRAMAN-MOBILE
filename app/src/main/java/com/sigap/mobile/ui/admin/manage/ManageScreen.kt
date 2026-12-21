package com.sigap.mobile.ui.admin.manage

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Domain
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.AdminData
import com.sigap.mobile.ui.admin.AdminBottomBar
import com.sigap.mobile.ui.admin.AdminTab

@Composable
fun ManageScreen(
    onTabSelected: (AdminTab) -> Unit,
    onPengguna: () -> Unit,
    onVendor: () -> Unit,
    onGedung: () -> Unit,
    onSuggestion: () -> Unit,
    onFaq: () -> Unit,
    onPengumuman: () -> Unit = {}
) {
    val belumDibaca = AdminData.kritikSaran.count { !it.sudahDibaca }
    Scaffold(
        containerColor = SigapBackground,
        bottomBar = { AdminBottomBar(AdminTab.Kelola, onTabSelected) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            Text("Kelola", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
            Spacer(Modifier.height(6.dp))
            Text("Atur data master aplikasi SIGAP", fontSize = 15.sp, color = SigapTextMuted)
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                MenuKelola(Icons.Outlined.Person, "Pengguna", "Mahasiswa, dosen, dan staff", onPengguna)
                MenuKelola(Icons.Outlined.Storefront, "Vendor", "Mitra perbaikan dan nomor WhatsApp", onVendor)
                MenuKelola(Icons.Outlined.Domain, "Gedung", "Fakultas, gedung, dan ruangan", onGedung)
                MenuKelola(
                    Icons.Outlined.Campaign,
                    "Pengumuman",
                    "Kirim pemberitahuan ke semua pengguna",
                    onPengumuman
                )
                MenuKelola(
                    Icons.Outlined.ChatBubbleOutline,
                    "Masukan Pengguna",
                    if (belumDibaca > 0) "$belumDibaca masukan belum dibaca" else "Kritik, saran, dan kendala aplikasi",
                    onSuggestion
                )
                MenuKelola(Icons.AutoMirrored.Filled.HelpOutline, "FAQ", "Pertanyaan dan jawaban untuk pengguna", onFaq)
            }
        }
    }
}

@Composable
private fun MenuKelola(ikon: ImageVector, judul: String, keterangan: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SigapSurface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(48.dp).clip(CircleShape).background(SigapTint), contentAlignment = Alignment.Center) {
            Icon(ikon, null, tint = SigapPrimary)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(judul, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Text(keterangan, fontSize = 13.sp, color = SigapTextMuted)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SigapText)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun KelolaScreenPreview() {
    SigapTheme { ManageScreen({}, {}, {}, {}, {}, {}) }
}