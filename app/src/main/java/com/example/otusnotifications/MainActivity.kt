package com.example.otusnotifications

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Часть 1: Работа с уведомлениями и разрешением на классических View (XML + AppCompatActivity).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var permissionStatusText: TextView
    private var clickCounter = 0

    // Лаунчер запроса runtime-разрешения регистрируется при создании Activity
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        updatePermissionStatus()
        val message = if (isGranted) {
            "Разрешение на уведомления получено"
        } else {
            "Разрешение отклонено — уведомления заблокированы"
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootScroll)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        permissionStatusText = findViewById(R.id.permissionStatusText)

        findViewById<Button>(R.id.btnRequestPermission).setOnClickListener {
            requestNotificationPermission()
        }

        findViewById<Button>(R.id.btnBasicNotification).setOnClickListener {
            ensurePermissionAndRun {
                clickCounter++
                NotificationHelper.showBasicNotification(this, clickCounter)
            }
        }

        findViewById<Button>(R.id.btnClickableNotification).setOnClickListener {
            ensurePermissionAndRun {
                NotificationHelper.showClickableNotification(this, sourceScreen = "Main Activity")
            }
        }

        findViewById<Button>(R.id.btnBigTextNotification).setOnClickListener {
            ensurePermissionAndRun {
                NotificationHelper.showBigTextNotification(this)
            }
        }

        findViewById<Button>(R.id.btnCopyFcmToken).setOnClickListener {
            NotificationHelper.fetchAndCopyFcmToken(this)
        }

        findViewById<Button>(R.id.btnCancelBasic).setOnClickListener {
            NotificationHelper.cancelBasicNotification(this)
        }

        findViewById<Button>(R.id.btnCancelAll).setOnClickListener {
            NotificationHelper.cancelAll(this)
        }

        findViewById<Button>(R.id.btnOpenSettings).setOnClickListener {
            NotificationHelper.openSystemNotificationSettings(this)
        }

        findViewById<Button>(R.id.btnOpenCompose).setOnClickListener {
            startActivity(Intent(this, ComposeNotificationActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        updatePermissionStatus()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            Toast.makeText(this, "До Android 13 диалог разрешения не требуется", Toast.LENGTH_SHORT).show()
        }
    }

    private fun ensurePermissionAndRun(action: () -> Unit) {
        if (NotificationHelper.hasNotificationPermission(this)) {
            action()
        } else {
            requestNotificationPermission()
        }
    }

    private fun updatePermissionStatus() {
        val granted = NotificationHelper.hasNotificationPermission(this)
        permissionStatusText.text = if (granted) {
            "Статус разрешения: разрешено"
        } else {
            "Статус разрешения: не выдано (нажмите кнопку 1)"
        }
    }
}
