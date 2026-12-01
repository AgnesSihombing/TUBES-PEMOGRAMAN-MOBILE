package com.sigap.mobile.data.model

data class PenggunaDto(
    val id: String = "",
    val nama: String = "",
    val email: String = "",
    val peran: String = Peran.Mahasiswa.name,
    val nomorId: String = "",
    val aktif: Boolean = true,
    val fotoId: String = "",
    val bergabung: Long = 0L,
    val terakhirMasuk: Long = 0L
)

fun PenggunaDto.peranEnum(): Peran =
    runCatching { Peran.valueOf(peran) }.getOrDefault(Peran.Mahasiswa)