package com.kampus.sigap.ui.screens.profile

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.kampus.sigap.model.UserData
import com.kampus.sigap.notification.LocalNotification
import com.kampus.sigap.ui.components.BottomTab
import com.kampus.sigap.ui.components.SigapBottomBar
import com.kampus.sigap.ui.components.SigapKonfirmasiDialog
import com.kampus.sigap.ui.components.SigapLoadingDialog
import com.kampus.sigap.ui.components.SigapTextField
import com.kampus.sigap.ui.components.sigapSwitchColors
import com.sigap.mobile.data.rememberBase64Bitmap
import com.sigap.mobile.data.uriKeBase64
import com.kampus.sigap.ui.theme.*

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onChangePassword: () -> Unit,
    onFaq: () -> Unit,
    onAbout: () -> Unit,
    onLogout: () -> Unit,
    onTabClick: (BottomTab) -> Unit,
    onAddClick: () -> Unit,
    onSuggestion: () -> Unit = {},
    onChangeEmail: () -> Unit = {}
) {
    var showLogout by remember { mutableStateOf(false) }
    var showEditProfil by remember { mutableStateOf(false) }
    var menyimpanFoto by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val mintaIzinNotif = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        UserData.aturNotifikasi(diizinkan)
        if (!diizinkan) {
            Toast.makeText(
                context,
                "Izin notifikasi ditolak. Aktifkan lewat Pengaturan HP > Aplikasi > SIGAP.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun ubahNotifikasi(aktif: Boolean) {
        if (aktif && !LocalNotification.izinDiberikan(context) &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            mintaIzinNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            UserData.aturNotifikasi(aktif)
            Toast.makeText(
                context,
                if (aktif) "Notifikasi dinyalakan" else "Notifikasi dimatikan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val pilihFoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            menyimpanFoto = true
            val foto = uriKeBase64(context, uri).orEmpty()
            UserData.gantiFotoProfil(foto) { berhasil ->
                menyimpanFoto = false
                Toast.makeText(
                    context,
                    if (berhasil) "Foto profil berhasil diganti" else "Gagal mengganti foto profil",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    val fotoProfil = rememberBase64Bitmap(UserData.fotoProfil)

    if (showLogout) {
        SigapKonfirmasiDialog(
            judul = "Keluar dari akun?",
            isi = "Kamu perlu masuk lagi untuk menggunakan SIGAP.",
            teksYa = "Keluar",
            onYa = { showLogout = false; onLogout() },
            onTutup = { showLogout = false },
            berbahaya = true
        )
    }

    if (showEditProfil) {
        EditProfilDialog(
            onGantiFoto = { showEditProfil = false; pilihFoto.launch("image/*") },
            onTutup = { showEditProfil = false }
        )
    }

    Scaffold(
        containerColor = SigapBackground,
        bottomBar = { SigapBottomBar(BottomTab.Profile, onTabClick, onAddClick) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali", tint = SigapText)
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.size(120.dp)) {
                Box(
                    Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .clickable { pilihFoto.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (fotoProfil != null) {
                        Image(
                            bitmap = fotoProfil,
                            contentDescription = "Foto profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            Modifier.fillMaxSize().background(SigapGradientVertical),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                inisial(UserData.userName),
                                fontSize = 40.sp,
                                color = Color.White
                            )
                        }
                    }
                }
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(SigapPrimary)
                        .clickable { pilihFoto.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Edit, "Edit foto profil", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Edit Profil",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = SigapPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showEditProfil = true }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(UserData.userName, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
            Spacer(Modifier.height(4.dp))
            Text("${UserData.userId} - ${UserData.userEmail}", fontSize = 14.sp, color = SigapTextMuted)
            Spacer(Modifier.height(24.dp))

            ProfileMenuItem(Icons.Outlined.Lock, "Ubah Kata Sandi", onChangePassword)
            if (!UserData.akunGoogle()) {
                ProfileMenuItem(Icons.Outlined.Email, "Ubah Email", onChangeEmail)
            }
            ProfileMenuItem(
                Icons.Outlined.Notifications,
                "Pengaturan Notifikasi",
                { ubahNotifikasi(!UserData.notifikasiAktif) }
            ) {
                Switch(
                    checked = UserData.notifikasiAktif,
                    onCheckedChange = { ubahNotifikasi(it) },
                    colors = sigapSwitchColors()
                )
            }
            ProfileMenuItem(Icons.Outlined.ChatBubbleOutline, "Kritik & Saran", onSuggestion)
            ProfileMenuItem(Icons.Outlined.HelpOutline, "FAQ", onFaq)
            ProfileMenuItem(Icons.Outlined.Info, "Tentang SIGAP", onAbout)
            ProfileMenuItem(
                icon = Icons.AutoMirrored.Outlined.Logout,
                title = "Keluar",
                onClick = { showLogout = true },
                iconTint = SigapError,
                titleColor = SigapError,
                trailing = {}
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    SigapLoadingDialog(tampil = menyimpanFoto, judul = "Menyimpan foto profil...")
}

@Composable
private fun EditProfilDialog(onGantiFoto: () -> Unit, onTutup: () -> Unit) {
    val context = LocalContext.current
    var nama by remember { mutableStateOf(UserData.userName) }
    var nomor by remember { mutableStateOf(UserData.userId) }
    var menyimpan by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = SigapSurface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Edit Profil", fontWeight = FontWeight.ExtraBold, color = SigapText) },
        text = {
            Column {
                TextButton(onClick = onGantiFoto, contentPadding = PaddingValues(0.dp)) {
                    Icon(Icons.Filled.Edit, null, tint = SigapPrimaryDark, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ganti foto profil", color = SigapPrimaryDark, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text("Nama lengkap", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SigapText)
                Spacer(Modifier.height(6.dp))
                SigapTextField(
                    nama, { nama = it.take(60) }, "Masukkan nama lengkap",
                    errorText = if (nama.isBlank()) "Nama wajib diisi" else null
                )
                Spacer(Modifier.height(12.dp))
                Text("NIM / NIP", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SigapText)
                Spacer(Modifier.height(6.dp))
                SigapTextField(
                    nomor, { nomor = it.filter { c -> c.isLetterOrDigit() }.take(25) }, "Masukkan NIM atau NIP",
                    errorText = if (nomor.isBlank()) "NIM/NIP wajib diisi" else null
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = nama.isNotBlank() && nomor.isNotBlank() && !menyimpan,
                onClick = {
                    menyimpan = true
                    UserData.ubahProfil(nama.trim(), nomor.trim()) { berhasil ->
                        menyimpan = false
                        Toast.makeText(
                            context,
                            if (berhasil) "Profil berhasil diubah" else "Gagal mengubah profil",
                            Toast.LENGTH_SHORT
                        ).show()
                        if (berhasil) onTutup()
                    }
                }
            ) { Text("Simpan", color = SigapPrimaryDark, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onTutup) { Text("Batal", color = SigapTextMuted, fontWeight = FontWeight.SemiBold) }
        }
    )
}

private fun inisial(nama: String): String =
    nama.trim().split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    iconTint: Color = SigapPrimaryDark,
    titleColor: Color = SigapText,
    trailing: @Composable RowScope.() -> Unit = {
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = SigapPrimary)
    }
) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(16.dp))
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.Medium, color = titleColor, modifier = Modifier.weight(1f))
            trailing()
        }
        HorizontalDivider(color = SigapBorder)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ProfileScreenPreview() {
    SigapTheme { ProfileScreen({}, {}, {}, {}, {}, {}, {}) }
}