package com.kampus.sigap.ui.screens.auth

import android.content.Intent
import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.kampus.sigap.ui.components.SigapAuthTopBar
import com.kampus.sigap.ui.components.SigapLoadingDialog
import com.kampus.sigap.ui.components.SigapOutlinedButton
import com.kampus.sigap.ui.components.SigapPrimaryButton
import com.kampus.sigap.ui.components.SigapTextField
import com.kampus.sigap.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit, onKembaliKeMasuk: () -> Unit) {
    val context = LocalContext.current
    var email by rememberSaveable { mutableStateOf("") }
    var terkirim by rememberSaveable { mutableStateOf(false) }
    var mengirim by remember { mutableStateOf(false) }
    var pesanError by remember { mutableStateOf<String?>(null) }
    var detik by remember { mutableIntStateOf(0) }
    var hitungUlang by remember { mutableIntStateOf(0) }

    val emailValid = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val errorFormat = if (email.isNotEmpty() && !emailValid) "Email harus berisi @ dan domain yang benar" else null

    LaunchedEffect(hitungUlang) {
        if (hitungUlang == 0) return@LaunchedEffect
        detik = 60
        while (detik > 0) {
            delay(1000)
            detik -= 1
        }
    }

    fun kirim() {
        mengirim = true
        pesanError = null
        FirebaseAuth.getInstance().setLanguageCode("id")
        FirebaseAuth.getInstance().sendPasswordResetEmail(email.trim())
            .addOnSuccessListener {
                mengirim = false
                terkirim = true
                hitungUlang += 1
            }
            .addOnFailureListener {
                mengirim = false
                pesanError = if (it is FirebaseAuthInvalidUserException) "Email belum terdaftar di SIGAP"
                else "Gagal mengirim email. Periksa koneksi internet."
            }
    }

    Scaffold(containerColor = SigapBackground, topBar = { SigapAuthTopBar(onBack) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier.size(136.dp).clip(CircleShape).background(SigapTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (terkirim) Icons.Outlined.MarkEmailRead else Icons.Filled.Lock,
                    null, tint = SigapPrimary, modifier = Modifier.size(64.dp)
                )
            }
            Spacer(Modifier.height(32.dp))

            if (!terkirim) {
                Text("Lupa Kata Sandi?", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Masukkan email akun SIGAP kamu. Kami akan mengirim tautan untuk membuat kata sandi baru.",
                    fontSize = 16.sp, color = SigapText, textAlign = TextAlign.Center, lineHeight = 23.sp
                )
                Spacer(Modifier.height(24.dp))
                SigapTextField(
                    email, { email = it.trim(); pesanError = null }, "Email",
                    leadingIcon = Icons.Outlined.Email, keyboardType = KeyboardType.Email,
                    errorText = errorFormat ?: pesanError
                )
                Spacer(Modifier.height(32.dp))
                SigapPrimaryButton(
                    "Kirim Tautan Reset", { kirim() }, Modifier.fillMaxWidth(),
                    enabled = emailValid && !mengirim
                )
            } else {
                Text("Cek Email Kamu", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Tautan reset kata sandi sudah dikirim ke ${email.trim()}. Buka email itu (cek juga folder Spam), " +
                            "ketuk tautannya, lalu buat kata sandi baru. Setelah halaman menampilkan pesan berhasil, " +
                            "kembali ke aplikasi dan masuk dengan kata sandi baru.",
                    fontSize = 15.sp, color = SigapText, textAlign = TextAlign.Center, lineHeight = 22.sp
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Gunakan kata sandi yang berbeda dari kata sandi lama.",
                    fontSize = 13.sp, color = SigapTextMuted, textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SigapTint)
                        .padding(12.dp)
                )
                if (pesanError != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(pesanError!!, fontSize = 13.sp, color = SigapError, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(28.dp))
                SigapPrimaryButton(
                    "Buka Aplikasi Email",
                    {
                        val intent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_APP_EMAIL)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                SigapOutlinedButton(
                    text = if (detik > 0) "Kirim Ulang Email (${detik}s)" else "Kirim Ulang Email",
                    onClick = { kirim() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = detik == 0 && !mengirim
                )
                Spacer(Modifier.height(12.dp))
                SigapOutlinedButton(
                    text = "Kembali ke Masuk",
                    onClick = onKembaliKeMasuk,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    SigapLoadingDialog(tampil = mengirim, judul = "Mengirim email...")
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ForgotPasswordScreenPreview() {
    SigapTheme { ForgotPasswordScreen({}, {}) }
}