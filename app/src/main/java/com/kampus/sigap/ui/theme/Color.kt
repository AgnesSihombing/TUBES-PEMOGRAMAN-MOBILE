package com.kampus.sigap.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Warna utama aplikasi SIGAP

// Hijau utama, dipakai di tombol, ikon, dan teks yang aktif
val SigapPrimary = Color(0xFF178A78)

// Hijau lebih gelap, dipakai di toggle yang nyala dan teks penting
val SigapPrimaryDark = Color(0xFF0B5E52)

// Hijau kebiruan, untuk tanda langkah yang sudah selesai di form buat laporan
val SigapSecondary = Color(0xFF4CA6A4)

// Kuning untuk aksen, belum dipakai di halaman mana pun
val SigapAccent = Color(0xFFF6C343)

// Warna latar belakang halaman
val SigapBackground = Color(0xFFF6FAFA)

// Putih untuk kartu, dialog, dan navigasi bawah
val SigapSurface = Color(0xFFFFFFFF)

// Warna teks utama dan judul
val SigapText = Color(0xFF1F2937)

// Abu untuk teks keterangan, tanggal, dan placeholder
val SigapTextMuted = Color(0xFF6B7280)

// Warna garis pinggir kolom isian, dropdown, dan kartu
val SigapBorder = Color(0xFFD6E4E4)

// Latar kolom isian dan dropdown
val SigapFieldBg = Color(0xFFF4F8F8)

// Hijau muda untuk latar kotak info, ikon bulat, dan balasan admin
val SigapTint = Color(0xFFE5F3F0)

// Merah untuk pesan error, tombol hapus, tolak, dan keluar
val SigapError = Color(0xFFE5484D)

// Abu muda untuk tombol yang belum bisa diklik
val SigapDisabled = Color(0xFFBDBDBD)

// Gradasi hijau dari kiri ke kanan, untuk tombol utama seperti Masuk dan Kirim
val SigapGradient = Brush.horizontalGradient(listOf(Color(0xFF26A096), Color(0xFF087760)))

// Gradasi hijau miring, untuk header beranda, tombol tambah laporan, dan halaman laporan berhasil
val SigapGradientDiagonal = Brush.linearGradient(listOf(Color(0xFF26A096), Color(0xFF087760)))

// Gradasi hijau dari atas ke bawah, untuk latar splash dan header profil
val SigapGradientVertical = Brush.verticalGradient(listOf(Color(0xFF26A096), Color(0xFF0A7D66)))