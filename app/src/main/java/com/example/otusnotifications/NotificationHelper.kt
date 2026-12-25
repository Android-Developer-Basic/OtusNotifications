package com.example.otusnotifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging

/**
 * Общий код работы с уведомлениями.
 * Не зависит от того, на чём написан экран — на классических View или на Jetpack Compose.
 */
object NotificationHelper {

    const val CHANNEL_GENERAL = "general_notifications"
    const val CHANNEL_IMPORTANT = "important_notifications"

    private const val ID_BASIC = 1001
    private const val ID_CLICKABLE = 1002
    private const val ID_BIG_TEXT = 1003
    private const val ID_PUSH = 1004

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // До Android 13 (API 33) runtime-разрешение запрашивать не нужно
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    /**
     * С Android 8.0 (API 26) каждое уведомление обязано принадлежать каналу.
     */
    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL,
                "Обычные уведомления",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Обычные напоминания в шторке уведомлений"
            }

            val importantChannel = NotificationChannel(
                CHANNEL_IMPORTANT,
                "Важные уведомления",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Срочные события со звуком и всплывающим баннером (Heads-up)"
            }

            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannels(listOf(generalChannel, importantChannel))
        }
    }

    /**
     * Пример 1: Базовое уведомление.
     * Повторная отправка с тем же ID_BASIC обновит текст существующей карточки, а не создаст дубликат.
     */
    fun showBasicNotification(context: Context, counter: Int): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_GENERAL)
            .setSmallIcon(R.drawable.ic_notification) // Обязательна монохромная иконка
            .setContentTitle("Базовое уведомление")
            .setContentText("Отправлено или обновлено раз: $counter")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT) // Для Android 7.1 и ниже
            .build()

        NotificationManagerCompat.from(context).notify(ID_BASIC, notification)
        return true
    }

    /**
     * Пример 2: Уведомление с переходом на экран приложения через PendingIntent.
     */
    fun showClickableNotification(context: Context, sourceScreen: String): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val detailIntent = DetailActivity.newIntent(
            context = context,
            message = "Вы открыли этот экран из уведомления (отправлено с экрана: $sourceScreen)"
        )

        // PendingIntent даёт системной шторке право запустить наш экран от имени приложения
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            detailIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_IMPORTANT)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Нажми на меня")
            .setContentText("Откроется DetailActivity с переданными данными")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // Скрыть уведомление из шторки после нажатия
            .build()

        NotificationManagerCompat.from(context).notify(ID_CLICKABLE, notification)
        return true
    }

    /**
     * Пример 3: Разворачиваемое уведомление с длинным текстом (BigTextStyle).
     */
    fun showBigTextNotification(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val longText = "В обычном свёрнутом уведомлении текст обрезается в одну строку. " +
            "С помощью BigTextStyle пользователь может развернуть карточку в шторке " +
            "и прочитать всё сообщение целиком без перехода в приложение."

        val notification = NotificationCompat.Builder(context, CHANNEL_GENERAL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Пример длинного текста")
            .setContentText(longText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(longText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(ID_BIG_TEXT, notification)
        return true
    }

    /**
     * Пример 4: Показ облачного пуша, пришедшего в DemoFirebaseMessagingService.
     * Использует точно тот же локальный NotificationCompat.Builder!
     */
    fun showPushNotification(context: Context, title: String, body: String): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val detailIntent = DetailActivity.newIntent(
            context = context,
            message = "Открыто из FCM Push:\n$title — $body"
        )
        val pendingIntent = PendingIntent.getActivity(
            context,
            ID_PUSH,
            detailIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_IMPORTANT)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(ID_PUSH, notification)
        return true
    }

    /**
     * Выводит FCM-токен в Logcat (тег FCM_DEMO) и копирует в буфер обмена для вставки в Firebase Console.
     */
    @Suppress("DEPRECATION")
    fun fetchAndCopyFcmToken(context: Context) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            val hint = "Добавьте app/google-services.json из Firebase Console и пересоберите проект"
            Log.w(DemoFirebaseMessagingService.TAG, hint)
            Toast.makeText(context, hint, Toast.LENGTH_LONG).show()
            return
        }

        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                val err = "Не удалось получить FCM-токен: ${task.exception?.localizedMessage}"
                Log.e(DemoFirebaseMessagingService.TAG, err, task.exception)
                Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                return@addOnCompleteListener
            }

            val token = task.result
            Log.d(DemoFirebaseMessagingService.TAG, "FCM_TOKEN для Firebase Console: $token")
            val clipboard = context.getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(ClipData.newPlainText("fcm_token", token))
            Toast.makeText(
                context,
                "FCM-токен скопирован и выведен в Logcat (тег FCM_DEMO)",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun cancelBasicNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(ID_BASIC)
    }

    fun cancelAll(context: Context) {
        NotificationManagerCompat.from(context).cancelAll()
    }

    fun openSystemNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = android.net.Uri.parse("package:${context.packageName}")
            }
        }
        context.startActivity(intent)
    }
}
