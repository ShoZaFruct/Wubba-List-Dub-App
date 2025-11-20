package com.example.wubbalistdubapp.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.wubbalistdubapp.MainActivity
import com.example.wubbalistdubapp.R
import com.example.wubbalistdubapp.notifications.NotificationUtils.CHANNEL_ID

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val owner = intent.getStringExtra(EXTRA_OWNER).orEmpty()

        // гарантируем, что канал есть
        NotificationUtils.ensureChannel(context)

        val pending = NotificationUtils.mainActivityPendingIntent(context)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Сработало напоминание")
            .setContentText("Пора на пару, $owner!")
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val EXTRA_OWNER = "extra_owner"
        const val NOTIFICATION_ID = 777
    }
}
