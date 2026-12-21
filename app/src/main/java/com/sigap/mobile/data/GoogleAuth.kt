package com.sigap.mobile.data

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.sigap.mobile.R
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val TAG = "SIGAP_FIREBASE"

// Error khusus: akun Google belum pernah mendaftar di SIGAP
class AkunBelumTerdaftarException : Exception("Akun belum terdaftar")

// Dipakai di layar Masuk dan layar Daftar.
// harusSudahTerdaftar = true  -> layar Masuk: akun yang belum daftar ditolak
// harusSudahTerdaftar = false -> layar Daftar: boleh membuat akun baru
// jenisPengguna dan nomorIdentitas hanya dipakai saat akun dibuat pertama kali.
suspend fun masukDenganGoogle(
    context: Context,
    jenisPengguna: String = "",
    nomorIdentitas: String = "",
    harusSudahTerdaftar: Boolean = false
): Result<FirebaseUser> = runCatching {
    // 1. Tampilkan pilihan akun Google yang ada di HP
    val opsiGoogle = GetSignInWithGoogleOption
        .Builder(context.getString(R.string.default_web_client_id))
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(opsiGoogle)
        .build()
    val hasil = CredentialManager.create(context).getCredential(context, request)

    val credential = hasil.credential
    if (credential !is CustomCredential ||
        credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        error("Akun Google tidak dikenali")
    }
    val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken

    // 2. Masuk ke Firebase Authentication dengan akun Google tersebut
    val hasilMasuk = FirebaseAuth.getInstance()
        .signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
        .tunggu()
    val user = hasilMasuk.user ?: error("Gagal masuk")
    val akunBaru = hasilMasuk.additionalUserInfo?.isNewUser == true
    Log.d(TAG, "GOOGLE: berhasil masuk sebagai ${user.email}, akun baru = $akunBaru")

    // 3. Cek apakah akun ini sudah punya profil di koleksi "users"
    val dokumen = FirebaseFirestore.getInstance().collection("users").document(user.uid)
    val sudahTerdaftar = dokumen.get().tunggu().exists()

    // Layar Masuk: akun yang belum daftar ditolak
    if (harusSudahTerdaftar && !sudahTerdaftar) {
        if (akunBaru) {
            // Hapus akun yang baru saja dibuat otomatis oleh Firebase
            runCatching { user.delete().tunggu() }
        }
        FirebaseAuth.getInstance().signOut()
        Log.d(TAG, "GOOGLE: ditolak, ${user.email} belum terdaftar")
        throw AkunBelumTerdaftarException()
    }

    // Layar Daftar: kalau akun ini baru, buat profilnya di koleksi "users"
    if (!sudahTerdaftar) {
        dokumen.set(
            mapOf(
                "nama" to (user.displayName ?: ""),
                "email" to (user.email ?: ""),
                "jenisPengguna" to jenisPengguna.ifBlank { "Mahasiswa" },
                "nomorIdentitas" to nomorIdentitas.trim()
            )
        ).tunggu()
        Log.d(TAG, "GOOGLE: profil baru dibuat di users/${user.uid}")
    }
    user
}.onFailure { Log.e(TAG, "GOOGLE: gagal masuk", it) }

// Pesan error yang ditampilkan ke pengguna
fun pesanErrorGoogle(e: Throwable): String = when (e) {
    is AkunBelumTerdaftarException -> "Akun belum terdaftar. Silakan daftar terlebih dahulu."
    is GetCredentialCancellationException -> "Masuk dengan Google dibatalkan"
    is NoCredentialException -> "Belum ada akun Google di HP ini"
    else -> "Gagal masuk dengan Google. Coba lagi."
}

// Menunggu tugas Firebase selesai di dalam coroutine
private suspend fun <T> Task<T>.tunggu(): T = suspendCancellableCoroutine { lanjut ->
    addOnSuccessListener { lanjut.resume(it) }
    addOnFailureListener { lanjut.resumeWithException(it) }
}