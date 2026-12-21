package com.kampus.sigap.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.Faq
import com.sigap.mobile.data.KOLEKSI_FAQ
import com.sigap.mobile.data.keFaq

@Composable
fun FaqScreen(onBack: () -> Unit) {
    val semuaFaq = remember { mutableStateListOf<Faq>() }
    var memuat by remember { mutableStateOf(true) }
    val inspection = LocalInspectionMode.current

    // Dengarkan koleksi "faq" selama layar ini terbuka
    if (!inspection) {
        DisposableEffect(Unit) {
            val pendengar = FirebaseFirestore.getInstance().collection(KOLEKSI_FAQ)
                .addSnapshotListener { snap, _ ->
                    memuat = false
                    if (snap == null) return@addSnapshotListener
                    semuaFaq.clear()
                    semuaFaq.addAll(snap.documents.map { it.keFaq() })
                }
            onDispose { pendengar.remove() }
        }
    }

    // Hanya FAQ yang sudah ada jawabannya, diurutkan sesuai field "urutan"
    val daftar = semuaFaq
        .filter { it.jawaban.isNotBlank() }
        .sortedWith(compareBy<Faq> { it.urutan }.thenBy { it.tanggal })

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("FAQ", onBack) }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    "Temukan jawaban dari admin seputar penggunaan SIGAP.",
                    fontSize = 15.sp,
                    color = SigapTextMuted,
                    lineHeight = 22.sp
                )
            }

            when {
                memuat -> item {
                    Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SigapPrimary)
                    }
                }
                daftar.isEmpty() -> item {
                    Text(
                        "Belum ada FAQ.",
                        color = SigapTextMuted,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
                    )
                }
                else -> items(daftar, key = { it.id }) { faq ->
                    FaqItem(faq.pertanyaan, faq.jawaban)
                }
            }
        }
    }
}

@Composable
private fun FaqItem(pertanyaan: String, jawaban: String) {
    var terbuka by remember { mutableStateOf(false) }
    val putar by animateFloatAsState(if (terbuka) 180f else 0f, label = "panahFaq")
    val shape = RoundedCornerShape(12.dp)

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, SigapBorder, shape)
            .clickable { terbuka = !terbuka }
            .animateContentSize()
            .padding(horizontal = 16.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                pertanyaan,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = SigapText,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Filled.KeyboardArrowDown,
                null,
                tint = SigapText,
                modifier = Modifier.rotate(putar)
            )
        }
        AnimatedVisibility(visible = terbuka) {
            Text(
                jawaban,
                fontSize = 15.sp,
                color = SigapTextMuted,
                lineHeight = 22.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun FaqScreenPreview() {
    SigapTheme { FaqScreen({}) }
}