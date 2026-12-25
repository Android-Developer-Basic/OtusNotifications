package com.example.otusnotifications

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailRoot)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "Данные не переданы"
        findViewById<TextView>(R.id.detailMessageText).text = message

        findViewById<Button>(R.id.btnCloseDetail).setOnClickListener {
            finish()
        }
    }

    companion object {
        const val EXTRA_MESSAGE = "extra_message"

        fun newIntent(context: Context, message: String): Intent {
            return Intent(context, DetailActivity::class.java).apply {
                putExtra(EXTRA_MESSAGE, message)
            }
        }
    }
}
