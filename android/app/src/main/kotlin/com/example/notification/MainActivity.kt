package com.example.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    companion object {
        private const val CHANNEL_NAME = "Notifikasyon lokal"
        private const val CHANNEL_DESCRIPTION = "Chanèl pou notifikasyon lokal"
        private const val METHOD_CHANNEL = "com.example.notification/native_notifications"
        private const val REQUEST_PERMISSION_CODE = 1001

        private const val IMMEDIATE_NOTIFICATION_ID = 11
        private const val BIG_TEXT_NOTIFICATION_ID = 12
        private const val SCHEDULED_NOTIFICATION_ID = 13
        private const val REPEATING_NOTIFICATION_ID = 14

        private const val SCHEDULED_REQUEST_CODE = 201
        private const val REPEATING_REQUEST_CODE = 202
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        createNotificationChannel()

        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, METHOD_CHANNEL)
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "requestPermission" -> result.success(requestNotificationPermission())
                    "showImmediate" -> {
                        if (!ensurePermission(result)) {
                            return@setMethodCallHandler
                        }
                        showImmediateNotification()
                        result.success(null)
                    }

                    "scheduleNotification" -> {
                        if (!ensurePermission(result)) {
                            return@setMethodCallHandler
                        }
                        scheduleOneTimeNotification()
                        result.success(null)
                    }

                    "scheduleRepeatingNotification" -> {
                        if (!ensurePermission(result)) {
                            return@setMethodCallHandler
                        }
                        scheduleRepeatingNotification()
                        result.success(null)
                    }

                    "showBigTextNotification" -> {
                        if (!ensurePermission(result)) {
                            return@setMethodCallHandler
                        }
                        showBigTextNotification()
                        result.success(null)
                    }

                    "cancelRepeatingNotification" -> {
                        cancelRepeatingNotification()
                        result.success(null)
                    }

                    else -> result.notImplemented()
                }
            }
    }

    private fun ensurePermission(result: MethodChannel.Result): Boolean {
        if (hasNotificationPermission()) {
            return true
        }
        requestNotificationPermission()
        result.error(
            "permission_denied",
            "Notification permission is required to send notifications.",
            null,
        )
        return false
    }

    private fun requestNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true
        }

        if (hasNotificationPermission()) {
            return true
        }

        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            REQUEST_PERMISSION_CODE,
        )
        return false
    }

    private fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true
        }

        return ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    private fun showImmediateNotification() {
        val notification = NotificationCompat.Builder(this, NotificationReceiver.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle("Notifikasyon rapid")
            .setContentText("Voye touswit apre ou fin klike sou bouton an.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this).notify(IMMEDIATE_NOTIFICATION_ID, notification)
    }

    @SuppressLint("MissingPermission")
    private fun showBigTextNotification() {
        val longMessage =
            "Sa a se yon notifikasyon ak teks long. Li itil le ou bezwen bay plis detay, " +
                "tankou rezime yon nouvel, yon rapo aktivite, oswa enfomasyon enpotan sou " +
                "pwochen aksyon yo."

        val notification = NotificationCompat.Builder(this, NotificationReceiver.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Mesaj detaye")
            .setContentText("Louvri notifikasyon an pou we tout mesaj la.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle("Mesaj detaye")
                    .bigText(longMessage),
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this).notify(BIG_TEXT_NOTIFICATION_ID, notification)
    }

    private fun scheduleOneTimeNotification() {
        val intent = Intent(this, NotificationReceiver::class.java).apply {
            putExtra(NotificationReceiver.EXTRA_NOTIFICATION_ID, SCHEDULED_NOTIFICATION_ID)
            putExtra(NotificationReceiver.EXTRA_TITLE, "Notifikasyon pwograme")
            putExtra(
                NotificationReceiver.EXTRA_BODY,
                "Apre 10 segonn: notifikasyon pwograme a rive.",
            )
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            SCHEDULED_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val triggerAtMillis = System.currentTimeMillis() + 10_000L
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun scheduleRepeatingNotification() {
        val intent = Intent(this, NotificationReceiver::class.java).apply {
            putExtra(NotificationReceiver.EXTRA_NOTIFICATION_ID, REPEATING_NOTIFICATION_ID)
            putExtra(NotificationReceiver.EXTRA_TITLE, "Notifikasyon repete")
            putExtra(
                NotificationReceiver.EXTRA_BODY,
                "Sa a se notifikasyon ki repete chak 15 minit.",
            )
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            REPEATING_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)

        val intervalMillis = AlarmManager.INTERVAL_FIFTEEN_MINUTES
        val triggerAtMillis = System.currentTimeMillis() + intervalMillis
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            intervalMillis,
            pendingIntent,
        )
    }

    @SuppressLint("MissingPermission")
    private fun cancelRepeatingNotification() {
        val intent = Intent(this, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            REPEATING_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
        NotificationManagerCompat.from(this).cancel(REPEATING_NOTIFICATION_ID)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return
        }

        val channel = NotificationChannel(
            NotificationReceiver.CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = CHANNEL_DESCRIPTION
        }

        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}
