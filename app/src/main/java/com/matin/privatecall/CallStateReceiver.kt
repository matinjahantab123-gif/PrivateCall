package com.matin.privatecall

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.TelephonyManager

class CallStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return
        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (state == TelephonyManager.EXTRA_STATE_IDLE) {
            manager.cancel(NOTIFICATION_ID)
            return
        }
        if (state != TelephonyManager.EXTRA_STATE_RINGING) return
        if (context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) return

        val incoming = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER) ?: return
        val prefs = context.getSharedPreferences("privatecall", Context.MODE_PRIVATE)
        val target = prefs.getString("number", "").orEmpty()
        if (target.isBlank() || !sameNumber(incoming, target)) return

        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                CHANNEL_ID, "قفل تماس ورودی", NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "نمایش صفحه رمز هنگام تماس شماره انتخاب‌شده"
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setSound(null, null)
                enableVibration(false)
            }
            manager.createNotificationChannel(channel)
        }

        val open = Intent(context, CallLockActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pending = PendingIntent.getActivity(
            context, 77, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }.setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("تماس خصوصی")
            .setContentText("برای مشاهده صفحه تماس، رمز را وارد کنید")
            .setCategory(Notification.CATEGORY_CALL)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setPriority(Notification.PRIORITY_MAX)
            .setOngoing(true)
            .setContentIntent(pending)
            .setFullScreenIntent(pending, true)
            .build()

        if (Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            manager.notify(NOTIFICATION_ID, notification)
        }
    }

    private fun sameNumber(a: String, b: String): Boolean {
        val x = a.filter(Char::isDigit)
        val y = b.filter(Char::isDigit)
        if (x.isEmpty() || y.isEmpty()) return false
        return x == y || (x.length >= 10 && y.length >= 10 && x.takeLast(10) == y.takeLast(10))
    }

    companion object {
        const val CHANNEL_ID = "private_call_lock"
        const val NOTIFICATION_ID = 7701
    }
}
