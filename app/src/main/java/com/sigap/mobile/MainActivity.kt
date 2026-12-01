package com.sigap.mobile

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.sigap.mobile.data.repository.FirestoreLaporanRepository
import com.sigap.mobile.navigation.AppNavGraph
import com.sigap.mobile.ui.theme.SIGAPTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            val repo = FirestoreLaporanRepository()
            repo.getSemuaLaporan()
                .onSuccess { list ->
                    Log.d("TESTLAPORAN", "Berhasil, jumlah = ${list.size}, pertama = ${list.firstOrNull()}")
                }
                .onFailure { e ->
                    Log.e("TESTLAPORAN", "Gagal membaca", e)
                }
        }
        enableEdgeToEdge()
        setContent {
            SIGAPTheme {
                AppNavGraph()
            }
        }
    }
}