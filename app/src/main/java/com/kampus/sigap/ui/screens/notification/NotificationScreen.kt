package com.kampus.sigap.ui.screens.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.kampus.sigap.ui.components.BottomTab
import com.kampus.sigap.ui.components.SigapBottomBar
import com.kampus.sigap.ui.components.SigapFilterChip
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.KOLEKSI_NOTIFIKASI
import com.sigap.mobile.data.Notifikasi
import com.sigap.mobile.data.UNTUK_SEMUA
import com.sigap.mobile.data.formatWaktu
import com.sigap.mobile.data.keNotifikasi

// Filter di bagian atas: tipe = null berarti tampilkan semua
private enum class FilterNotifikasi(val label: String, val tipe: String?) {
    Semua("Semua", null),
    Laporan("Laporan", "Laporan"),
    Sistem("Sistem", "Sistem")
}

@Composable
fun NotificationScreen(
    onBack: () -> Unit,
    onReportClick: (String) -> Unit,
    onTabClick: (BottomTab) -> Unit,
    onAddClick: () -> Unit
) {
    var filter by rememberSaveable { mutableStateOf(FilterNotifikasi.Semua) }
    var memuat by remember { mutableStateOf(true) }
    // Notifikasi milik user ini dan notifikasi untuk semua user, digabung berdasarkan id dokumen
    val untukSaya = remember { mutableStateMapOf<String, Notifikasi>() }
    val untukSemua = remember { mutableStateMapOf<String, Notifikasi>() }

    // Dengarkan Firestore selama layar ini terbuka
    if (!LocalInspectionMode.current) {
        DisposableEffect(Unit) {
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            val akunDibuat = FirebaseAuth.getInstance().currentUser?.metadata?.creationTimestamp ?: 0L
            val db = FirebaseFirestore.getInstance()
            val pendengar = mutableListOf<ListenerRegistration>()
            if (uid == null) {
                memuat = false
            } else {
                pendengar += db.collection(KOLEKSI_NOTIFIKASI)
                    .whereEqualTo("idPenerima", uid)
                    .addSnapshotListener { snap, _ ->
                        memuat = false
                        if (snap == null) return@addSnapshotListener
                        untukSaya.clear()
                        snap.documents.forEach { untukSaya[it.id] = it.keNotifikasi() }
                    }
                pendengar += db.collection(KOLEKSI_NOTIFIKASI)
                    .whereEqualTo("idPenerima", UNTUK_SEMUA)
                    .addSnapshotListener { snap, _ ->
                        if (snap == null) return@addSnapshotListener
                        untukSemua.clear()
                        snap.documents
                            .map { it.keNotifikasi() }
                            .filter { it.tanggal >= akunDibuat }
                            .forEach { untukSemua[it.id] = it }
                    }
            }
            onDispose { pendengar.forEach { it.remove() } }
        }
    }

    // Gabungkan, urutkan dari yang terbaru, lalu saring sesuai filter
    val daftar = (untukSaya.values + untukSemua.values)
        .sortedByDescending { it.tanggal }
        .filter { filter.tipe == null || it.tipe == filter.tipe }

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Notifikasi", onBack) },
        bottomBar = { SigapBottomBar(BottomTab.Notifications, onTabClick, onAddClick) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterNotifikasi.entries.forEach { item ->
                    SigapFilterChip(item.label, filter == item, { filter = item })
                }
            }

            when {
                memuat -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SigapPrimary)
                }
                daftar.isEmpty() -> NotifikasiKosong()
                else -> LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(daftar, key = { it.id }) { item ->
                        KartuNotifikasi(item, onReportClick)
                    }
                }
            }
        }
    }
}

// Tampilan saat belum ada notifikasi (misalnya akun baru)
@Composable
private fun NotifikasiKosong() {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(SigapTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.NotificationsNone, null, tint = SigapPrimary, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("Belum ada notifikasi", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SigapText)
        Spacer(Modifier.height(6.dp))
        Text(
            "Notifikasi tentang laporanmu dan informasi sistem akan muncul di sini.",
            fontSize = 14.sp,
            color = SigapTextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun KartuNotifikasi(item: Notifikasi, onReportClick: (String) -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val adaLaporan = item.idLaporan.isNotBlank()
    // Ikon sesuai desain: info untuk Sistem, catatan untuk laporan selesai, papan klip untuk status lain
    val icon: ImageVector = when {
        item.tipe != "Laporan" -> Icons.Outlined.Info
        item.judul.contains("Selesai", true) || item.judul.contains("Diterima", true) -> Icons.Outlined.EditNote
        else -> Icons.AutoMirrored.Outlined.Assignment
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(enabled = adaLaporan) { onReportClick(item.idLaporan) },
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = SigapSurface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(16.dp)) {
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(SigapTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = SigapPrimary, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(item.judul, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = SigapText)
                Spacer(Modifier.height(2.dp))
                Text(item.isi, fontSize = 15.sp, color = SigapTextMuted, lineHeight = 22.sp)
                Spacer(Modifier.height(6.dp))
                Text(formatWaktu(item.tanggal), fontSize = 13.sp, color = SigapTextMuted)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NotificationScreenPreview() {
    SigapTheme { NotificationScreen({}, {}, {}, {}) }
}