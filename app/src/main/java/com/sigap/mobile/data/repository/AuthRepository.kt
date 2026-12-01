package com.sigap.mobile.data.repository

import android.content.Context
import android.net.Uri
import com.sigap.mobile.data.model.PenggunaDto
import com.sigap.mobile.data.model.Peran

interface AuthRepository {
    fun sudahLogin(): Boolean

    suspend fun register(
        nama: String,
        email: String,
        password: String,
        peran: Peran,
        nomorId: String
    ): Result<PenggunaDto>

    suspend fun login(email: String, password: String, wajibAdmin: Boolean = false): Result<PenggunaDto>
    suspend fun cekPeran(): Result<Peran>
    suspend fun editProfil(nama: String, nomorId: String? = null): Result<Unit>
    suspend fun ubahFotoProfil(context: Context, uri: Uri): Result<String>
    fun logout()
}