package com.kampus.sigap.ui.screens.profile

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.model.UserData
import com.kampus.sigap.ui.components.*
import com.kampus.sigap.ui.theme.*

@Composable
fun ChangeEmailScreen(
    onBack: () -> Unit,
    onTabClick: (BottomTab) -> Unit,
    onAddClick: () -> Unit
) {
    var emailBaru by remember { mutableStateOf("") }
    var sandi by remember { mutableStateOf("") }
    var menyimpan by remember { mutableStateOf(false) }
    var pesanError by remember { mutableStateOf<String?>(null) }
    var terkirimKe by remember { mutableStateOf<String?>(null) }

    val emailValid = Patterns.EMAIL_ADDRESS.matcher(emailBaru.trim()).matches()
    val errorEmail = when {
        emailBaru.isEmpty() -> null
        !emailValid -> "Format email belum benar, contoh: nama@gmail.com"
        emailBaru.trim().equals(UserData.userEmail, ignoreCase = true) -> "Email baru sama dengan email sekarang"
        else -> null
    }
    val bisaKirim = emailValid && errorEmail == null && sandi.isNotBlank() && !menyimpan

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Ubah Email", onBack) },
        bottomBar = { SigapBottomBar(BottomTab.Profile, onTabClick, onAddClick) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            val terkirim = terkirimKe
            if (terkirim != null) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(24.dp))
                    Icon(Icons.Outlined.MarkEmailRead, null, tint = SigapPrimary, modifier = Modifier.size(72.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("Cek email barumu", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Tautan verifikasi sudah dikirim ke $terkirim. Buka email itu lalu ketuk tautannya. " +
                                "Setelah itu, keluar lalu masuk lagi memakai email baru.",
                        fontSize = 15.sp, color = SigapTextMuted, textAlign = TextAlign.Center, lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(24.dp))
                    SigapPrimaryButton("Kembali ke Profil", onBack, Modifier.fillMaxWidth())
                }
                return@Column
            }

            Text(
                "Email sekarang: ${UserData.userEmail}",
                fontSize = 15.sp, color = SigapTextMuted
            )
            Spacer(Modifier.height(20.dp))
            Text("Email Baru", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = SigapText)
            Spacer(Modifier.height(8.dp))
            SigapTextField(
                emailBaru, { emailBaru = it.trim(); pesanError = null }, "Masukkan email baru",
                keyboardType = KeyboardType.Email, errorText = errorEmail
            )
            Spacer(Modifier.height(16.dp))
            Text("Kata Sandi Saat Ini", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = SigapText)
            Spacer(Modifier.height(8.dp))
            SigapTextField(
                sandi, { sandi = it; pesanError = null }, "Masukkan kata sandi",
                isPassword = true, errorText = pesanError
            )
            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth().background(SigapTint, RoundedCornerShape(12.dp)).padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Outlined.Info, null, tint = SigapPrimary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "Email akun baru berganti setelah kamu mengetuk tautan yang dikirim ke email baru.",
                    fontSize = 13.sp, color = SigapTextMuted, lineHeight = 19.sp
                )
            }
            Spacer(Modifier.height(24.dp))
            SigapPrimaryButton(
                "Kirim Tautan Verifikasi",
                {
                    menyimpan = true
                    val tujuan = emailBaru.trim()
                    UserData.ubahEmail(sandi, tujuan) { error ->
                        menyimpan = false
                        if (error == null) terkirimKe = tujuan else pesanError = error
                    }
                },
                Modifier.fillMaxWidth(),
                enabled = bisaKirim
            )
        }
    }
    SigapLoadingDialog(tampil = menyimpan, judul = "Mengirim tautan...")
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ChangeEmailScreenPreview() {
    SigapTheme { ChangeEmailScreen({}, {}, {}) }
}