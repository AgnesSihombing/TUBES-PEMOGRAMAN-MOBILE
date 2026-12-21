package com.kampus.sigap.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kampus.sigap.ui.theme.SigapTheme
import com.sigap.mobile.R

// Warna sesuai desain
private val LatarAtas = Color(0xFF0E5E53)
private val LatarBawah = Color(0xFF5FAE9C)
private val Kuning = Color(0xFFF6C343)
private val Lintasan = Color(0x4DFFFFFF)          // abu transparan di belakang garis kuning

// Cara pakai di layar mana saja:
//   SigapLoadingDialog(tampil = sedangMengirim, judul = "Mengirim laporan...")
// Selama tampil = true, layar loading menutupi seluruh layar dan tombol di belakangnya tidak bisa ditekan.
@Composable
fun SigapLoadingDialog(
    tampil: Boolean,
    judul: String = "Memuat...",
    keterangan: String = "Mohon tunggu sebentar"
) {
    if (!tampil) return
    Dialog(
        onDismissRequest = {},                       // tidak bisa ditutup dengan tombol kembali
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false          // supaya bisa layar penuh
        )
    ) {
        SigapLoadingContent(judul, keterangan)
    }
}

// Isi tampilan loading (dipisah supaya bisa dilihat di Preview)
@Composable
fun SigapLoadingContent(
    judul: String = "Memuat...",
    keterangan: String = "Mohon tunggu sebentar"
) {
    val ulang = rememberInfiniteTransition(label = "loading")
    // Ilustrasi naik-turun pelan
    val melayang by ulang.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "melayang"
    )
    // Garis kuning bergerak bolak-balik
    val geser by ulang.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "geser"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(LatarAtas, LatarBawah)))
            .systemBarsPadding()
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(56.dp))

            // Logo dan nama lengkap aplikasi
            Image(
                painter = painterResource(R.drawable.logo_sigap_putih),
                contentDescription = "Logo SIGAP",
                modifier = Modifier.width(190.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "Sistem Informasi Gangguan\ndan Aduan Prasarana",
                color = Color.White,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(40.dp))

            // Kartu transparan berisi ilustrasi
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.25f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.img_loading_ilustrasi),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                        .graphicsLayer { translationY = melayang }
                )
            }

            Spacer(Modifier.height(36.dp))

            Text(judul, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            Text(keterangan, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
            Spacer(Modifier.height(20.dp))

            // Garis loading kuning yang bergerak
            BoxWithConstraints(
                Modifier
                    .width(160.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Lintasan)
            ) {
                val lebarPotongan = maxWidth * 0.4f
                Box(
                    Modifier
                        .fillMaxHeight()
                        .width(lebarPotongan)
                        .offset(x = (maxWidth - lebarPotongan) * geser)
                        .clip(RoundedCornerShape(50))
                        .background(Kuning)
                )
            }

            Spacer(Modifier.weight(1f))

            // Garis tipis dan versi aplikasi di bagian bawah
            HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
            Text(
                "Versi 1.0.0",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 20.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SigapLoadingPreview() {
    SigapTheme { SigapLoadingContent("Mengirim laporan...") }
}