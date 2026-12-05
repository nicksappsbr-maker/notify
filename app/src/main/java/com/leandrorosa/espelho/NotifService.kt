package com.leandrorosa.espelho

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotifService : NotificationListenerService() {
    private val last = LinkedHashMap<String, String>()

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val config = Config(this)
        if (!config.enabled || sbn.packageName == packageName) return
        if (sbn.packageName !in config.apps) return

        val n = sbn.notification
        if (sbn.isOngoing || n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val title = n.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = (n.extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: n.extras.getCharSequence(Notification.EXTRA_TEXT))?.toString().orEmpty()
        if (title.isEmpty() && text.isEmpty()) return

        // Apps costumam republicar a mesma notificação várias vezes.
        val content = "$title\n$text"
        if (last[sbn.key] == content) return
        last[sbn.key] = content
        if (last.size > 100) last.remove(last.keys.first())

        val label = try {
            packageManager.getApplicationLabel(
                packageManager.getApplicationInfo(sbn.packageName, 0)
            ).toString()
        } catch (e: Exception) {
            sbn.packageName
        }
        Sender.send(config, label, title, text)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        last.remove(sbn.key)
    }
}
