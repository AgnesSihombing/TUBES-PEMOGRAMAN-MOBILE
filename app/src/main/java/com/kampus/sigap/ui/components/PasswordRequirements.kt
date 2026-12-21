// [USER] Aturan kata sandi kuat, dipakai di Daftar dan Ubah Kata Sandi
package com.kampus.sigap.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kampus.sigap.ui.theme.SigapPrimary
import com.kampus.sigap.ui.theme.SigapTextMuted

// Daftar syarat kata sandi: (teks, sudah terpenuhi atau belum)
fun passwordRequirements(p: String): List<Pair<String, Boolean>> = listOf(
    "Minimal 8 karakter" to (p.length >= 8),
    "Huruf besar (A-Z)" to p.any { it.isUpperCase() },
    "Huruf kecil (a-z)" to p.any { it.isLowerCase() },
    "Angka (0-9)" to p.any { it.isDigit() },
    "Simbol (contoh: # @ ! \$ %)" to p.any { !it.isLetterOrDigit() && !it.isWhitespace() }
)

// true kalau semua syarat terpenuhi
fun isStrongPassword(p: String): Boolean = passwordRequirements(p).all { it.second }

// Daftar centang syarat kata sandi yang berubah hijau saat terpenuhi
@Composable
fun PasswordRequirements(password: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        passwordRequirements(password).forEach { (teks, terpenuhi) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (terpenuhi) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (terpenuhi) SigapPrimary else SigapTextMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    teks,
                    fontSize = 13.sp,
                    color = if (terpenuhi) SigapPrimary else SigapTextMuted
                )
            }
        }
    }
}