package com.kampus.sigap.ui.screens.auth

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import com.kampus.sigap.model.UserData
import com.kampus.sigap.ui.components.SigapAuthTopBar
import com.kampus.sigap.ui.components.SigapDropdown
import com.kampus.sigap.ui.components.SigapGoogleButton
import com.kampus.sigap.ui.components.PasswordRequirements
import com.kampus.sigap.ui.components.isStrongPassword
import com.kampus.sigap.ui.components.SigapLoadingDialog
import com.kampus.sigap.ui.components.SigapOrDivider
import com.kampus.sigap.ui.components.SigapPrimaryButton
import com.kampus.sigap.ui.components.SigapTextField
import com.kampus.sigap.ui.theme.*
import com.sigap.mobile.data.masukDenganGoogle
import com.sigap.mobile.data.pesanErrorGoogle
import kotlinx.coroutines.launch

private val ErrorColor = Color(0xFFE5484D)

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegistered: () -> Unit,
    onGoogleSignedIn: () -> Unit = {}
) {
    var name by rememberSaveable { mutableStateOf("") }
    var userType by rememberSaveable { mutableStateOf("") }
    var idNumber by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    var loading by remember { mutableStateOf(false) }
    var serverError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val nameError = if (name.isBlank() && submitted) "Nama lengkap wajib diisi" else null
    val userTypeError = if (userType.isBlank() && submitted) "Pilih jenis pengguna" else null
    val idError = if (idNumber.isBlank() && submitted) "NIM / NIP / ID Pegawai wajib diisi" else null
    val emailError = when {
        email.isBlank() && submitted -> "Email wajib diisi"
        email.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
            "Email harus berisi @ dan domain yang benar, contoh: nama@gmail.com"
        else -> null
    }
    val passwordError = when {
        password.isBlank() && submitted -> "Kata sandi wajib diisi"
        submitted && !isStrongPassword(password) -> "Kata sandi belum memenuhi semua syarat di bawah"
        else -> null
    }
    val confirmError = when {
        confirm.isBlank() && submitted -> "Konfirmasi kata sandi wajib diisi"
        confirm.isNotEmpty() && password != confirm -> "Kata sandi tidak sama"
        else -> null
    }

    val isValid = listOf(
        nameError, userTypeError, idError, emailError, passwordError, confirmError
    ).all { it == null } &&
            name.isNotBlank() && userType.isNotBlank() && idNumber.isNotBlank() &&
            email.isNotBlank() && password.isNotBlank() && confirm.isNotBlank() &&
            isStrongPassword(password)

    fun register() {
        val auth = FirebaseAuth.getInstance()
        loading = true
        serverError = null
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val user = result.user
                val uid = user?.uid
                val profile = hashMapOf(
                    "nama" to name.trim(),
                    "jenisPengguna" to userType,
                    "nomorIdentitas" to idNumber.trim(),
                    "email" to email.trim()
                )
                val finish = {
                    user?.sendEmailVerification()
                    loading = false
                    Toast.makeText(
                        context,
                        "Akun berhasil dibuat. Cek email untuk verifikasi.",
                        Toast.LENGTH_LONG
                    ).show()
                    onRegistered()
                }
                if (uid != null) {
                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(uid)
                        .set(profile)
                        .addOnCompleteListener { finish() }
                } else {
                    finish()
                }
            }
            .addOnFailureListener { e ->
                loading = false
                serverError = when (e) {
                    is FirebaseAuthUserCollisionException -> "Email sudah terdaftar"
                    is FirebaseNetworkException -> "Tidak ada koneksi internet"
                    else -> "Pendaftaran gagal. Coba lagi."
                }
            }
    }

    fun registerGoogle() {
        loading = true
        serverError = null
        scope.launch {
            masukDenganGoogle(context, userType, idNumber)
                .onSuccess {
                    loading = false
                    Toast.makeText(context, "Akun berhasil dibuat", Toast.LENGTH_SHORT).show()
                    onGoogleSignedIn()
                }
                .onFailure {
                    loading = false
                    serverError = pesanErrorGoogle(it)
                }
        }
    }

    Scaffold(containerColor = SigapBackground, topBar = { SigapAuthTopBar(onBack) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Text("Buat Akun", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = SigapText)
            Spacer(Modifier.height(20.dp))

            SigapTextField(
                name, { name = it }, "Nama Lengkap",
                leadingIcon = Icons.Outlined.Person,
                errorText = nameError
            )
            Spacer(Modifier.height(16.dp))

            SigapDropdown(
                selected = userType,
                options = UserData.userTypes,
                onSelected = { userType = it },
                placeholder = "Jenis Pengguna",
                leadingIcon = Icons.Outlined.ManageAccounts
            )
            if (userTypeError != null) {
                Spacer(Modifier.height(4.dp))
                Text(userTypeError, fontSize = 13.sp, color = ErrorColor)
            }
            Spacer(Modifier.height(16.dp))

            SigapTextField(
                idNumber, { idNumber = it }, "NIM / NIP / ID Pegawai",
                leadingIcon = Icons.Outlined.Badge,
                errorText = idError
            )
            Spacer(Modifier.height(16.dp))

            SigapTextField(
                email, { email = it }, "Email",
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                errorText = emailError
            )
            Spacer(Modifier.height(16.dp))

            SigapTextField(
                password, { password = it }, "Kata Sandi",
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                errorText = passwordError
            )
            if (password.isNotEmpty() || submitted) {
                Spacer(Modifier.height(8.dp))
                PasswordRequirements(password)
            }
            Spacer(Modifier.height(16.dp))

            SigapTextField(
                confirm, { confirm = it }, "Konfirmasi Kata Sandi",
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                errorText = confirmError
            )
            Spacer(Modifier.height(28.dp))

            serverError?.let {
                Text(it, fontSize = 14.sp, color = ErrorColor)
                Spacer(Modifier.height(8.dp))
            }

            SigapPrimaryButton(
                "Daftar",
                {
                    submitted = true
                    if (isValid) register()
                },
                Modifier.fillMaxWidth(),
                enabled = !loading
            )
            Spacer(Modifier.height(16.dp))
            SigapOrDivider()
            Spacer(Modifier.height(16.dp))
            SigapGoogleButton(
                "Daftar dengan Google",
                { registerGoogle() },
                Modifier.fillMaxWidth(),
                enabled = !loading
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    SigapLoadingDialog(tampil = loading, judul = "Membuat akun...")
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RegisterScreenPreview() {
    SigapTheme { RegisterScreen({}, {}) }
}