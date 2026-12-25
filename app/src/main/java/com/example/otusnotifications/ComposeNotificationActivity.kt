package com.example.otusnotifications

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Часть 2: Работа с уведомлениями и разрешением в Jetpack Compose.
 * Сам код NotificationHelper остаётся тем же самым — меняется только получение Context
 * (через LocalContext.current) и запрос разрешения (через rememberLauncherForActivityResult).
 */
class ComposeNotificationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                ComposeNotificationScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
fun ComposeNotificationScreen(onBack: () -> Unit) {
    // 1. Внутри Composable получаем Context через LocalContext.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }
    var counter by remember { mutableIntStateOf(0) }

    // Обновляем статус при возврате из системных настроек
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = NotificationHelper.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // 2. Лаунчер разрешения создаётся прямо в Composable через rememberLauncherForActivityResult
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        val msg = if (isGranted) "Разрешение получено" else "Разрешение отклонено"
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun requestPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            Toast.makeText(context, "До Android 13 диалог разрешения не требуется", Toast.LENGTH_SHORT).show()
        }
    }

    fun ensurePermissionAndRun(block: () -> Unit) {
        if (NotificationHelper.hasNotificationPermission(context)) {
            hasPermission = true
            block()
        } else {
            requestPermissionIfNeeded()
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Уведомления в Jetpack Compose",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (hasPermission) {
                    "Статус разрешения: разрешено"
                } else {
                    "Статус разрешения: не выдано (нажмите кнопку 1)"
                },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Button(
                onClick = { requestPermissionIfNeeded() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("1. Запросить разрешение (Android 13+)")
            }

            Button(
                onClick = {
                    ensurePermissionAndRun {
                        counter++
                        NotificationHelper.showBasicNotification(context, counter)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("2. Базовое уведомление (обновление по ID)")
            }

            Button(
                onClick = {
                    ensurePermissionAndRun {
                        NotificationHelper.showClickableNotification(
                            context = context,
                            sourceScreen = "Compose Screen"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("3. Уведомление с переходом на экран")
            }

            Button(
                onClick = {
                    ensurePermissionAndRun {
                        NotificationHelper.showBigTextNotification(context)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("4. Длинный текст (BigTextStyle)")
            }

            Button(
                onClick = { NotificationHelper.fetchAndCopyFcmToken(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("5. Получить FCM-токен (Logcat: FCM_DEMO)")
            }

            OutlinedButton(
                onClick = { NotificationHelper.cancelBasicNotification(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Скрыть базовое уведомление (ID_BASIC)")
            }

            OutlinedButton(
                onClick = { NotificationHelper.cancelAll(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Скрыть все уведомления")
            }

            OutlinedButton(
                onClick = { NotificationHelper.openSystemNotificationSettings(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Открыть настройки каналов в системе")
            }

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text("← Вернуться к примеру на View")
            }
        }
    }
}
