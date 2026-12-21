package com.kampus.sigap.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.rememberBase64Bitmap

@Composable
fun sigapSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = Color.White,
    checkedTrackColor = SigapPrimaryDark,
    checkedBorderColor = Color.Transparent,
    uncheckedThumbColor = Color.White,
    uncheckedTrackColor = Color(0xFFCBD5DC),
    uncheckedBorderColor = Color.Transparent
)

@Composable
fun SigapKonfirmasiDialog(
    judul: String,
    isi: String,
    teksYa: String,
    onYa: () -> Unit,
    onTutup: () -> Unit,
    berbahaya: Boolean = false,
    teksBatal: String? = "Batal"
) {
    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = SigapSurface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(20.dp),
        title = { Text(judul, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = SigapText) },
        text = { Text(isi, fontSize = 15.sp, color = SigapTextMuted, lineHeight = 21.sp) },
        confirmButton = {
            TextButton(onClick = onYa) {
                Text(teksYa, color = if (berbahaya) SigapError else SigapPrimaryDark, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            if (teksBatal != null) {
                TextButton(onClick = onTutup) { Text(teksBatal, color = SigapTextMuted, fontWeight = FontWeight.SemiBold) }
            }
        }
    )
}

@Composable
fun BarisFoto(fotoBase64: List<String>, modifier: Modifier = Modifier) {
    var dibuka by remember { mutableStateOf<Int?>(null) }
    val gambar = fotoBase64.map { rememberBase64Bitmap(it) }
    if (gambar.none { it != null }) {
        Text("Tidak ada foto", fontSize = 15.sp, color = SigapTextMuted, modifier = modifier)
        return
    }
    Row(
        modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        gambar.forEachIndexed { indeks, bitmap ->
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Foto ${indeks + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 144.dp, height = 96.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { dibuka = indeks }
                )
            }
        }
    }
    val awal = dibuka
    if (awal != null) {
        FotoLayarPenuh(gambar.filterNotNull(), awal.coerceAtMost(gambar.filterNotNull().lastIndex)) { dibuka = null }
    }
}

@Composable
fun FotoLayarPenuh(foto: List<ImageBitmap>, mulai: Int, onTutup: () -> Unit) {
    Dialog(onDismissRequest = onTutup, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            val pager = rememberPagerState(initialPage = mulai) { foto.size }
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { halaman ->
                var skala by remember { mutableFloatStateOf(1f) }
                var geser by remember { mutableStateOf(Offset.Zero) }
                Image(
                    bitmap = foto[halaman],
                    contentDescription = "Foto ${halaman + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = { skala = 1f; geser = Offset.Zero })
                        }
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                skala = (skala * zoom).coerceIn(1f, 4f)
                                geser = if (skala == 1f) Offset.Zero else geser + pan
                            }
                        }
                        .graphicsLayer(
                            scaleX = skala, scaleY = skala,
                            translationX = geser.x, translationY = geser.y
                        )
                )
            }
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(onClick = onTutup),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Close, "Tutup", tint = Color.White)
            }
            if (foto.size > 1) {
                Text(
                    "${pager.currentPage + 1} / ${foto.size}",
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(24.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}