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

Свои поля ключ-значение можно добавить в консоли на шаге 5 (Additional options → Custom data). На открытом экране они придут в `message.data` внутри `onMessageReceived`. В фоне этот метод не вызывается: система передаст поля в `intent.extras` стартовой `MainActivity`, только когда пользователь нажмёт на уведомление.

## Локальная проверка пушей через adb

На эмуляторе с образом Google APIs входящие пуши можно проверить без Firebase Console и бэкенда. Ресивер `FirebaseInstanceIdReceiver` принимает интенты только с системным разрешением `com.google.android.c2dm.permission.SEND`, поэтому команду нужно запускать через `su 0` (на образе Google Play без root этот способ не сработает). На Android 13+ сначала выдайте разрешение `POST_NOTIFICATIONS` кнопкой 1 в приложении.

Notification-пуш с флагом `gcm.notification.e=1` повторяет отправку из Firebase Console. На открытом экране он попадёт в `onMessageReceived`, а на свёрнутом приложении FCM покажет карточку сам:

```bash
adb shell "su 0 am broadcast \
  -a com.google.android.c2dm.intent.RECEIVE \
  -n com.example.otusnotifications/com.google.firebase.iid.FirebaseInstanceIdReceiver \
  --es from 123456789 \
  --es google.message_id msg_notif_1 \
  --es gcm.notification.e 1 \
  --es gcm.notification.title 'Тест Notification' \
  --es gcm.notification.body 'Проверка notification-пуша'"
```

Data-пуш без полей `gcm.notification.*` передаёт пары ключ-значение в `message.data`. [DemoFirebaseMessagingService.kt](app/src/main/java/com/example/otusnotifications/DemoFirebaseMessagingService.kt) читает ключи `title` и `body`: `onMessageReceived` сработает и на открытом экране, и в фоне (проверьте запись по тегу `FCM_DEMO` в Logcat):

```bash
adb shell "su 0 am broadcast \
  -a com.google.android.c2dm.intent.RECEIVE \
  -n com.example.otusnotifications/com.google.firebase.iid.FirebaseInstanceIdReceiver \
  --es from 123456789 \
  --es google.message_id msg_data_1 \
  --es title 'Data-пуш в фоне' \
  --es body 'onMessageReceived сработал в фоне'"
```

Чтобы передать свои поля, добавьте флаги `--es`, например `--es orderId '42'`: значение придёт в `message.data["orderId"]`. Используйте именно строковый флаг `--es` (не `--ei`): FCM SDK сохраняет в `message.data` только строки и пропускает служебные префиксы `google.*`, `gcm.*` и ключи `from`, `message_type`, `collapse_key`.

При повторной отправке меняйте значение `google.message_id`, иначе FCM пропустит сообщение как дубликат. Значения с пробелами оставляйте в одинарных кавычках внутри двойных.
