package com.example.project

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class NotificationHelper(private val context: Context) {

    companion object {
        private const val CHANNEL_ID = "auth_channel"
        private const val LOGIN_NOTIFICATION_ID = 101
        private const val REGISTER_NOTIFICATION_ID = 102
        private const val WELCOME_NOTIFICATION_ID = 103

        private const val PERMISSION_CODE = 200
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (notificationManager.getNotificationChannel(CHANNEL_ID) == null) {
                val name = context.getString(R.string.channel_name)
                val descriptionText = context.getString(R.string.channel_description)
                val importance = NotificationManager.IMPORTANCE_DEFAULT

                val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                    description = descriptionText
                    enableLights(true)
                    lightColor = android.graphics.Color.parseColor("#C9BDE0") // Ваш цвет из дизайна
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 100, 200, 300)
                }

                notificationManager.createNotificationChannel(channel)
            }
        }
    }

    private fun createNotificationIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    fun showLoginNotification(userName: String = "Пользователь") {
        val pendingIntent = createNotificationIntent()

        // Используем стандартную иконку лаунчера или создаем свою
        val smallIcon = R.drawable.ic_launcher_foreground
        val largeIcon = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.ic_launcher_foreground
        )

        val notificationText = context.getString(R.string.notification_login_text)
        val bigText = context.getString(R.string.notification_login_big_text)
            .replace("%username%", userName)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(smallIcon)
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)
            .setLargeIcon(largeIcon)
            .setContentTitle(context.getString(R.string.notification_login_title))
            .setContentText("$notificationText, $userName!")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(bigText)
                    .setBigContentTitle(context.getString(R.string.notification_login_big_title))
                    .setSummaryText(context.getString(R.string.notification_login_summary))
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setSubText(context.getString(R.string.notification_login_subtext))
            .setNumber(1)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)

        if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            NotificationManagerCompat.from(context).notify(LOGIN_NOTIFICATION_ID, builder.build())
        }
    }

    fun showRegistrationNotification(userName: String = "Пользователь", email: String = "") {
        val pendingIntent = createNotificationIntent()

        val smallIcon = R.drawable.ic_launcher_foreground
        val largeIcon = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.ic_launcher_foreground
        )

        val notificationText = context.getString(R.string.notification_register_text)
        val bigText = if (email.isNotEmpty()) {
            context.getString(R.string.notification_register_big_text)
                .replace("%username%", userName)
                .replace("%email%", email)
        } else {
            context.getString(R.string.notification_register_big_text)
                .replace("%username%", userName)
                .replace("На ваш email отправлено письмо для подтверждения.", "")
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(smallIcon)
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)
            .setLargeIcon(largeIcon)
            .setContentTitle(context.getString(R.string.notification_register_title))
            .setContentText("$notificationText: $userName")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(bigText)
                    .setBigContentTitle(context.getString(R.string.notification_register_big_title))
                    .setSummaryText(context.getString(R.string.notification_register_summary))
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setSubText(context.getString(R.string.notification_register_subtext))
            .setNumber(1)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)

        if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            NotificationManagerCompat.from(context).notify(REGISTER_NOTIFICATION_ID, builder.build())
        }
    }

    fun showWelcomeNotification(userName: String = "Пользователь") {
        val pendingIntent = createNotificationIntent()

        val smallIcon = R.drawable.ic_launcher_foreground
        val largeIcon = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.ic_launcher_foreground
        )

        val notificationText = context.getString(R.string.notification_welcome_text)
        val bigText = context.getString(R.string.notification_welcome_big_text)
            .replace("%username%", userName)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(smallIcon)
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)
            .setLargeIcon(largeIcon)
            .setContentTitle(context.getString(R.string.notification_welcome_title))
            .setContentText("$notificationText, $userName!")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(bigText)
                    .setBigContentTitle(context.getString(R.string.notification_welcome_big_title))
                    .setSummaryText(context.getString(R.string.notification_welcome_summary))
            )
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setSubText(context.getString(R.string.notification_welcome_subtext))
            .setNumber(1)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)

        if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            NotificationManagerCompat.from(context).notify(WELCOME_NOTIFICATION_ID, builder.build())
        }
    }

    fun areNotificationsEnabled(): Boolean {
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
}