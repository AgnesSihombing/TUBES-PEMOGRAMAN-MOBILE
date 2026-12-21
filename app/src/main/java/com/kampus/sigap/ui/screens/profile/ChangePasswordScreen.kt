package com.kampus.sigap.ui.screens.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.model.UserData
import com.kampus.sigap.ui.components.BottomTab
import com.kampus.sigap.ui.components.PasswordRequirements
import com.kampus.sigap.ui.components.SigapBottomBar
import com.kampus.sigap.ui.components.SigapLoadingDialog
import com.kampus.sigap.ui.components.SigapPrimaryButton
import com.kampus.sigap.ui.components.SigapTextField
import com.kampus.sigap.ui.components.SigapKonfirmasiDialog
import com.kampus.sigap.ui.components.SigapTopBar
import com.kampus.sigap.ui.components.isStrongPassword
import com.kampus.sigap.ui.theme.*

@Composable
fun ChangePasswordScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onTabClick: (BottomTab) -> Unit,
    onAddClick: () -> Unit
) {
    var lama by rememberSaveable { mutableStateOf("") }
    var baru by rememberSaveable { mutableStateOf("") }
    var konfirmasi by rememberSaveable { mutableStateOf("") }
    var errorLama by remember { mutableStateOf<String?>(null) }
    var errorSimpan by remember { mutableStateOf<String?>(null) }
    var menyimpan by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val akunGoogle = !LocalInspectionMode.current && UserData.akunGoogle()

    val errorBaru = when {
        baru.isEmpty() -> null
        !isStrongPassword(baru) -> "Belum memenuhi ketentuan kata sandi"
        !akunGoogle && baru == lama -> "Kata sandi baru harus berbeda dari kata sandi saat ini"
        else -> null
    }
    val errorKonfirmasi = if (konfirmasi.isNotEmpty() && konfirmasi != baru) "Kata sandi tidak sama" else null
    val bisaSimpan = (akunGoogle || (lama.isNotBlank() && baru != lama)) &&
            isStrongPassword(baru) && baru == konfirmasi && !menyimpan

    var sandiTersimpan by remember { mutableStateOf(false) }

    fun simpan() {
        menyimpan = true
        errorLama = null
        errorSimpan = null
        val selesai: (String?) -> Unit = { pesanError ->
            menyimpan = false
            if (pesanError == null) {
                sandiTersimpan = true
            } else if (akunGoogle) {
                errorSimpan = pesanError
            } else {
                errorLama = pesanError
            }
        }
        if (akunGoogle) UserData.buatKataSandi(baru, selesai)
        else UserData.ubahKataSandi(lama, baru, selesai)
    }

    if (sandiTersimpan) {
        SigapKonfirmasiDialog(
            judul = "Kata Sandi Berhasil Diubah",
            isi = "Kata sandi baru sudah aktif. Gunakan kata sandi baru saat masuk berikutnya.",
            teksYa = "OK",
            onYa = { sandiTersimpan = false; onSaved() },
            onTutup = { sandiTersimpan = false; onSaved() },
            teksBatal = null
        )
    }

    Scaffold(
        containerColor = SigapBackground,
        topBar = { SigapTopBar("Ubah Kata Sandi", onBack) },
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
            Text(
                "Jaga keamanan akun Anda dengan mengganti kata sandi secara berkala.",
                fontSize = 15.sp,
                color = SigapTextMuted,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(20.dp))

            if (akunGoogle) {
                KotakInfo(
                    "Akunmu masuk dengan Google. Buat kata sandi supaya kamu juga bisa masuk " +
                            "dengan email dan kata sandi."
                )
                Spacer(Modifier.height(20.dp))
            } else {
                LabelIsian("Kata Sandi Saat Ini")
                SigapTextField(
                    value = lama,
                    onValueChange = { lama = it; errorLama = null },
                    placeholder = "Masukkan kata sandi saat ini",
                    isPassword = true,
                    errorText = errorLama
                )
                Spacer(Modifier.height(16.dp))
            }

            LabelIsian("Kata Sandi Baru")
            SigapTextField(
                value = baru,
                onValueChange = { baru = it; errorSimpan = null },
                placeholder = "Masukkan kata sandi baru",
                isPassword = true,
                errorText = errorBaru
            )
            if (baru.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                PasswordRequirements(baru)
            }
            Spacer(Modifier.height(16.dp))

            LabelIsian("Konfirmasi Kata Sandi Baru")
            SigapTextField(
                value = konfirmasi,
                onValueChange = { konfirmasi = it; errorSimpan = null },
                placeholder = "Ulangi kata sandi baru",
                isPassword = true,
                errorText = errorKonfirmasi
            )
            Spacer(Modifier.height(20.dp))

            KotakInfo("Gunakan minimal 8 karakter dengan kombinasi huruf besar, huruf kecil, angka, dan simbol.")

            if (errorSimpan != null) {
                Spacer(Modifier.height(12.dp))
                Text(errorSimpan.orEmpty(), fontSize = 14.sp, color = SigapError)
            }
            Spacer(Modifier.height(24.dp))

            SigapPrimaryButton("Simpan Perubahan", { simpan() }, Modifier.fillMaxWidth(), enabled = bisaSimpan)
            Spacer(Modifier.height(16.dp))
        }
    }

    SigapLoadingDialog(tampil = menyimpan, judul = "Menyimpan kata sandi...")
}

@Composable
private fun LabelIsian(teks: String) {
    Text(teks, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = SigapText)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun KotakInfo(teks: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(SigapTint, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Outlined.Info, null, tint = SigapPrimary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(teks, fontSize = 13.sp, color = SigapTextMuted, lineHeight = 19.sp)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ChangePasswordScreenPreview() {
    SigapTheme { ChangePasswordScreen({}, {}, {}, {}) }
}