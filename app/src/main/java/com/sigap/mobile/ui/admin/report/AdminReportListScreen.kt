package com.sigap.mobile.ui.admin.report

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.ui.components.SigapFilterChip
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.AdminData
import com.sigap.mobile.data.model.Laporan
import com.sigap.mobile.data.model.LaporanStatus
import com.sigap.mobile.ui.admin.AdminBottomBar
import com.sigap.mobile.ui.admin.AdminTab
import com.sigap.mobile.ui.admin.ChipStatus
import com.sigap.mobile.ui.admin.KotakCari

// Pilihan filter: null = Semua
private val PilihanFilter = listOf<Pair<String, LaporanStatus?>>(
    "Semua" to null,
    "Menunggu" to LaporanStatus.MenungguVerifikasi,
    "Diproses" to LaporanStatus.Diproses,
    "Selesai" to LaporanStatus.Selesai,
    "Ditolak" to LaporanStatus.Ditolak,
    "Dibatalkan" to LaporanStatus.Dibatalkan
)

@Composable
fun AdminReportListScreen(
    filterAwal: LaporanStatus?,
    onTabSelected: (AdminTab) -> Unit,
    onLaporanClick: (String) -> Unit
) {
    var cari by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(filterAwal?.name.orEmpty()) }

    val kataKunci = cari.trim().lowercase()
    val daftar = AdminData.laporan.filter { l ->
        (filter.isEmpty() || l.status.name == filter) &&
                (kataKunci.isEmpty() || l.id.lowercase().contains(kataKunci) ||
                        l.judul.lowercase().contains(kataKunci) || l.lokasi.lowercase().contains(kataKunci))
    }

    Scaffold(
        containerColor = SigapBackground,
        bottomBar = { AdminBottomBar(AdminTab.Laporan, onTabSelected) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(20.dp))
                Text("Daftar Laporan", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
                Spacer(Modifier.height(16.dp))
                KotakCari(cari, { cari = it }, "Cari nomor laporan, judul, atau lokasi...")
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PilihanFilter.forEach { (label, status) ->
                    val kunci = status?.name.orEmpty()
                    SigapFilterChip(label, filter == kunci, { filter = kunci })
                }
            }
            if (daftar.isEmpty()) {
                Text(
                    "Belum ada laporan.",
                    color = SigapTextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(daftar, key = { it.id }) { KartuLaporan(it) { onLaporanClick(it.id) } }
                }
            }
        }
    }
}

@Composable
private fun KartuLaporan(l: Laporan, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SigapSurface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("#${l.id}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Text(l.judul, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SigapText)
            Text(l.lokasiSingkat, fontSize = 14.sp, color = SigapTextMuted)
        }
        Spacer(Modifier.width(8.dp))
        ChipStatus(l.status)
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SigapText)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DaftarLaporanScreenPreview() {
    SigapTheme { AdminReportListScreen(null, {}, {}) }
}