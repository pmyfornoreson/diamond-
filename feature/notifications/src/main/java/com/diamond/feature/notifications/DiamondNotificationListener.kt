package com.diamond.feature.notifications

import android.content.Context
import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.diamond.core.data.db.NotificationDao
import com.diamond.core.data.db.NotificationEntity
import com.diamond.core.ui.PillState
import com.diamond.core.ui.PillStateHolder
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
        val app = appName(sbn.packageName)
        PillStateHolder.notificationCount += 1
        PillStateHolder.update(PillState.Notification(
            app = app,
            title = title,
            text = text,
            count = PillStateHolder.notificationCount
        ))
        scope.launch {
            dao.insert(NotificationEntity(
                packageName = sbn.packageName,
                title = title,
                text = text,
                postedAt = System.currentTimeMillis()
            ))
        }
    }

    private fun appName(pkg: String): String = try {
        val pm = packageManager
        val info = pm.getApplicationInfo(pkg, 0)
        pm.getApplicationLabel(info).toString()
    } catch (e: PackageManager.NameNotFoundException) {
        pkg.substringAfterLast('.')
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) { /* history kept */ }
}