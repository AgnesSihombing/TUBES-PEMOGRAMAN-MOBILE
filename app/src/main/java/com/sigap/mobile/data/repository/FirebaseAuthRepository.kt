package com.sigap.mobile.data.repository

import android.content.Context
import android.net.Uri
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.sigap.mobile.data.model.PenggunaDto
import com.sigap.mobile.data.model.Peran
import com.sigap.mobile.data.model.peranEnum
import com.sigap.mobile.data.util.awaitTask

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val fotoRepo: FotoRepository = FirestoreFotoRepository(db)
) : AuthRepository {

    private val users = db.collection("pengguna")

    override fun sudahLogin() = auth.currentUser != null

    // ---------- REGISTER ----------
    override suspend fun register(
        nama: String,
        email: String,
        password: String,
        peran: Peran,
        nomorId: String
    ): Result<PenggunaDto> = runCatching {
        require(peran != Peran.Admin) { "Akun admin tidak bisa dibuat lewat pendaftaran." }
        require(nama.isNotBlank()) { "Nama wajib diisi." }

        val emailBersih = email.trim().lowercase()
        val user = auth.createUserWithEmailAndPassword(emailBersih, password).awaitTask().user
            ?: error("Gagal membuat akun.")

        val sekarang = System.currentTimeMillis()
        val dto = PenggunaDto(
            id = user.uid,
            nama = nama.trim(),
            email = emailBersih,
            peran = peran.name,
            nomorId = nomorId.trim(),
            aktif = true,
            bergabung = sekarang,
            terakhirMasuk = sekarang
        )

        try {
            users.document(user.uid).set(dto).awaitTask()
        } catch (e: Exception) {
            runCatching { user.delete().awaitTask() }   // batalkan akun kalau profil gagal tersimpan
            throw e
        }
        dto
    }.pesanRamah()

    // ---------- LOGIN ----------
    override suspend fun login(
        email: String,
        password: String,
        wajibAdmin: Boolean
    ): Result<PenggunaDto> = runCatching {
        val user = auth.signInWithEmailAndPassword(email.trim().lowercase(), password).awaitTask().user
            ?: error("Login gagal.")

        val profil = users.document(user.uid).get().awaitTask().toObject(PenggunaDto::class.java)
        if (profil == null) {
            auth.signOut()
            error("Profil akun tidak ditemukan. Hubungi admin.")
        }
        if (!profil.aktif) {
            auth.signOut()
            error("Akun kamu dinonaktifkan. Hubungi admin.")
        }
        if (wajibAdmin && profil.peranEnum() != Peran.Admin) {
            auth.signOut()
            error("Akun ini bukan akun admin.")
        }

        runCatching { users.document(user.uid).update("terakhirMasuk", System.currentTimeMillis()).awaitTask() }
        profil.copy(id = user.uid)
    }.pesanRamah()

    // ---------- CEK ROLE ----------
    override suspend fun cekPeran(): Result<Peran> = runCatching {
        val uid = auth.currentUser?.uid ?: error("Kamu belum login.")
        val profil = users.document(uid).get().awaitTask().toObject(PenggunaDto::class.java)
            ?: error("Profil akun tidak ditemukan.")
        profil.peranEnum()
    }.pesanRamah()

    // ---------- EDIT PROFIL ----------
    override suspend fun editProfil(nama: String, nomorId: String?): Result<Unit> = runCatching {
        require(nama.isNotBlank()) { "Nama wajib diisi." }
        val uid = auth.currentUser?.uid ?: error("Kamu belum login.")

        val data = mutableMapOf<String, Any>("nama" to nama.trim())
        if (nomorId != null) data["nomorId"] = nomorId.trim()
        users.document(uid).update(data).awaitTask()
        Unit
    }.pesanRamah()

    override suspend fun ubahFotoProfil(context: Context, uri: Uri): Result<String> = runCatching {
        val uid = auth.currentUser?.uid ?: error("Kamu belum login.")
        val fotoLama = users.document(uid).get().awaitTask().getString("fotoId").orEmpty()

        val idBaru = fotoRepo.upload(context, uri, uid, sisiMaks = 400, kualitas = 80).getOrThrow()
        users.document(uid).update("fotoId", idBaru).awaitTask()

        if (fotoLama.isNotBlank()) fotoRepo.hapus(fotoLama)
        idBaru
    }.pesanRamah()

    // ---------- LOGOUT ----------
    override fun logout() = auth.signOut()
}

private fun <T> Result<T>.pesanRamah(): Result<T> = fold(
    onSuccess = { Result.success(it) },
    onFailure = { Result.failure(Exception(terjemahkanError(it), it)) }
)

private fun terjemahkanError(e: Throwable): String = when (e) {
    is FirebaseAuthWeakPasswordException -> "Kata sandi terlalu lemah (minimal 6 karakter)."
    is FirebaseAuthUserCollisionException -> "Email ini sudah terdaftar."
    is FirebaseAuthInvalidUserException,
    is FirebaseAuthInvalidCredentialsException -> "Email atau kata sandi salah."
    is FirebaseTooManyRequestsException -> "Terlalu banyak percobaan. Coba lagi beberapa menit lagi."
    is FirebaseNetworkException -> "Tidak ada koneksi internet."
    is FirebaseFirestoreException ->
        if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED)
            "Kamu tidak punya izin untuk aksi ini."
        else e.message ?: "Terjadi kesalahan pada server."
    else -> e.message ?: "Terjadi kesalahan."
}