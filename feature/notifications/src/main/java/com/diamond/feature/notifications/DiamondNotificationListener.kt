package com.diamond.feature.notifications

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.diamond.core.data.db.NotificationDao
import com.diamond.core.data.db.NotificationEntity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DiamondNotificationListener : NotificationListenerService() {
    @Inject lateinit var dao: NotificationDao
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val n = sbn.notification
        val title = n.extras.getString("android.title").orEmpty()
        val text = n.extras.getCharSequence("android.text")?.toString().orEmpty()
        scope.launch {
            dao.insert(NotificationEntity(
                packageName = sbn.packageName,
                title = title,
                text = text,
                postedAt = System.currentTimeMillis()
            ))
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) { /* history kept */ }
}