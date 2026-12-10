package com.swagxrat402

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotifService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val x = sbn.notification.extras
        val title = x.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = x.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        Buffer.append(this, "notif", "${sbn.packageName}|$title|$text")
    }
}
