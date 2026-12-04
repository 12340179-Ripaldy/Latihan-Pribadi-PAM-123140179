package id.ac.itera.laporkampus.platform

import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter

class PemberitahuIos : Pemberitahu {
    override fun tampilkan(judul: String, isi: String) {
        val content = UNMutableNotificationContent().apply {
            setTitle(judul)
            setBody(isi)
        }
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = judul.hashCode().toString(),
            content = content,
            trigger = null,
        )
        UNUserNotificationCenter.currentNotificationCenter().addNotificationRequest(request, null)
    }
}
