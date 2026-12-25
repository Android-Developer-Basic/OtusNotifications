package com.example.otusnotifications

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Часть 3: Сервис приёма облачных Push-уведомлений от Firebase Cloud Messaging (FCM).
 */
class DemoFirebaseMessagingService : FirebaseMessagingService() {

    /**
     * Вызывается при первой регистрации устройства в FCM или при смене токена.
     * В реальном проекте этот токен отправляют на свой бэкенд-сервер.
     */
    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Новый FCM-токен устройства: $token")
    }

    /**
     * Вызывается при получении data-пуша, а также любого пуша из Firebase Console,
     * когда приложение открыто на экране (Foreground).
     * Показываем карточку в шторке через тот же самый локальный NotificationHelper.
     */
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "Push из Firebase Console"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "Сообщение доставлено через FCM"

        Log.d(TAG, "Получен FCM-пуш: title=$title, body=$body")
        NotificationHelper.showPushNotification(
            context = applicationContext,
            title = title,
            body = body
        )
    }

    companion object {
        const val TAG = "FCM_DEMO"
    }
}
