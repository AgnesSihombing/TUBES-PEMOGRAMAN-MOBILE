package com.kampus.sigap.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.sigap.mobile.MainActivity
import com.sigap.mobile.R

object LocalNotification {

    private const val ID_SALURAN = "sigap_laporan"

    // Konteks aplikasi (applicationContext), diisi sekali dari MainActivity. Aman, tidak bocor.
    @SuppressLint("StaticFieldLeak")
    private var konteks: Context? = null

    fun siapkan(context: Context) {
        konteks = context.applicationContext
        // Saluran notifikasi wajib ada sejak Android 8
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val saluran = NotificationChannel(
                ID_SALURAN,
                "Notifikasi SIGAP",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Pemberitahuan status laporan dan informasi sistem" }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(saluran)
        }
    }

    // Cek apakah izin notifikasi sudah diberikan (Android 13 ke atas wajib izin)
    fun izinDiberikan(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

    // Izin sudah dicek lewat izinDiberikan() di bawah
    @SuppressLint("MissingPermission")
    fun tampilkan(idUnik: String, judul: String, isi: String) {
        val context = konteks ?: return
        if (!izinDiberikan(context)) return

        // Ketuk pemberitahuan: buka aplikasi
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, ID_SALURAN)
            .setSmallIcon(R.drawable.ic_nav_notification)
            .setContentTitle(judul)
            .setContentText(isi)
            .setStyle(NotificationCompat.BigTextStyle().bigText(isi))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(idUnik.hashCode(), notif)
        } catch (_: SecurityException) {
            // Izin dicabut saat aplikasi berjalan, abaikan
        }
    }
}