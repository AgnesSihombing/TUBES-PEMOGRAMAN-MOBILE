package com.sigap.mobile

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.kampus.sigap.notification.LocalNotification
import com.sigap.mobile.data.Preferensi
import com.sigap.mobile.navigation.AppNavGraph
import com.sigap.mobile.ui.theme.SIGAPTheme

class MainActivity : ComponentActivity() {

    private val mintaIzinNotif =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        Preferensi.siapkan(this)
        LocalNotification.siapkan(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !LocalNotification.izinDiberikan(this)
        ) {
            mintaIzinNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            SIGAPTheme {
                AppNavGraph()
            }
        }
    }
}