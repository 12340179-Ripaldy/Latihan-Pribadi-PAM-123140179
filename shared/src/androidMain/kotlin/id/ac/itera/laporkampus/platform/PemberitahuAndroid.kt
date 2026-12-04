package id.ac.itera.laporkampus.platform

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

class PemberitahuAndroid(
    private val context: Context,
) : Pemberitahu {

    override fun tampilkan(judul: String, isi: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val kanal = NotificationChannel(
                CHANNEL_ID,
                "Status Laporan",
                NotificationManager.IMPORTANCE_DEFAULT,
            )
            manager.createNotificationChannel(kanal)
        }
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }
        val notif = builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(judul)
            .setContentText(isi)
            .build()
        manager.notify(judul.hashCode(), notif)
    }

    private companion object {
        const val CHANNEL_ID = "status"
    }
}
