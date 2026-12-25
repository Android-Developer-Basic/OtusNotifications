# Уведомления в Android

Примеры к занятию OTUS Android Developer. Экраны на View и Jetpack Compose по-разному запрашивают разрешение, но показывают уведомления через общий `NotificationHelper`.

## Запуск без Firebase

Откройте проект в Android Studio и запустите `app` на устройстве или эмуляторе с Android 7.0 и выше. На Android 13+ нажмите кнопку 1 и разрешите приложению показывать уведомления (`POST_NOTIFICATIONS`).

1. Нажмите кнопку 2 дважды. В шторке останется одна карточка: Android обновит счётчик, потому что `notificationId` не изменился
2. Нажмите кнопку 3, затем откройте уведомление «Нажми на меня». `PendingIntent` откроет `DetailActivity`, а `setAutoCancel(true)` уберёт карточку из шторки
3. Нажмите кнопку 4 и разверните уведомление. `NotificationCompat.BigTextStyle` покажет сообщение целиком
4. Нажмите «Скрыть базовое уведомление». `cancel(ID_BASIC)` уберёт счётчик, но оставит длинный текст. Кнопка «Скрыть все уведомления» вызывает `cancelAll()`

Внизу экрана нажмите «Перейти к примеру на Jetpack Compose» и повторите те же действия.

## Где смотреть код

Сравните запрос разрешения на двух экранах. В [MainActivity.kt](app/src/main/java/com/example/otusnotifications/MainActivity.kt) для этого служит `registerForActivityResult`, в [ComposeNotificationActivity.kt](app/src/main/java/com/example/otusnotifications/ComposeNotificationActivity.kt) используется `rememberLauncherForActivityResult`.

При запуске [MainApplication.kt](app/src/main/java/com/example/otusnotifications/MainApplication.kt) вызывает `NotificationHelper.createChannels()`. На Android 8.0+ метод создаёт два канала с разной важностью. В [NotificationHelper.kt](app/src/main/java/com/example/otusnotifications/NotificationHelper.kt) посмотрите, какой канал использует каждый пример: обычный (`IMPORTANCE_DEFAULT`) или важный (`IMPORTANCE_HIGH`).

## Тестовый пуш из Firebase Console

Для Firebase Cloud Messaging (FCM) нужны интернет и сервисы Google Play. На эмуляторе выберите образ Google Play или Google APIs. Платный аккаунт Google Play Developer не нужен.

1. Создайте проект в [Firebase Console](https://console.firebase.google.com/) и добавьте Android-приложение с именем пакета `com.example.otusnotifications`
2. Скачайте `google-services.json` в папку `app/` и заново запустите приложение из Android Studio. При сборке [Gradle](app/build.gradle.kts) подключит плагин `com.google.gms.google-services`, если найдёт файл
3. Нажмите «5. Получить FCM-токен». В Logcat отфильтруйте записи по тегу `FCM_DEMO` и скопируйте токен после `FCM_TOKEN для Firebase Console:`
4. В консоли откройте DevOps & Engagement → Messaging. Для первой отправки выберите Create your first campaign → Firebase Notification messages → Create. Если кампании уже есть, выберите New campaign → Notifications
5. Введите текст уведомления и нажмите Send test message. Вставьте токен, нажмите «+», выберите устройство и нажмите Test. Публиковать кампанию не нужно

Отправьте пуш дважды: сначала с открытым приложением, затем со свёрнутым. В первом случае [DemoFirebaseMessagingService.kt](app/src/main/java/com/example/otusnotifications/DemoFirebaseMessagingService.kt) получит сообщение в `onMessageReceived` и вызовет `NotificationHelper.showPushNotification(...)`. В фоне FCM покажет уведомление из консоли без вызова этого метода.
