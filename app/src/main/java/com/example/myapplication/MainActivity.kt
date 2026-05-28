package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val timeHandler = Handler(Looper.getMainLooper())
    private lateinit var timeText: TextView
    private lateinit var dateText: TextView
    private lateinit var actionButtons: List<View>

    // Demo 状态栏使用本地时间，每分钟刷新一次即可。
    private val clockRunnable = object : Runnable {
        override fun run() {
            updateClock()
            timeHandler.postDelayed(this, ONE_MINUTE)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        hideSystemBars()

        timeText = findViewById(R.id.tvTime)
        dateText = findViewById(R.id.tvDate)
        actionButtons = listOf(
            findViewById(R.id.btnKeystone),
            findViewById(R.id.btnMiracast),
            findViewById(R.id.btnSignalSource),
            findViewById(R.id.btnMyApps),
            findViewById(R.id.btnSettings)
        )

        setupAppClicks()
        setupActionClicks()
        updateClock()
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        timeHandler.post(clockRunnable)
    }

    override fun onPause() {
        timeHandler.removeCallbacks(clockRunnable)
        super.onPause()
    }

    private fun setupAppClicks() {
        bindAppClick(findViewById(R.id.appNetflix))
        bindAppClick(findViewById(R.id.appYoutube))
        bindAppClick(findViewById(R.id.appGooglePlay))
        bindAppClick(findViewById(R.id.appChrome))
    }

    private fun bindAppClick(view: View) {
        view.setTouchScaleFeedback { DEFAULT_SCALE }
        view.setOnClickListener {
            openAppList()
        }
    }

    private fun setupActionClicks() {
        actionButtons.forEach { button ->
            button.setTouchScaleFeedback {
                if (button.isSelected) SELECTED_SCALE else DEFAULT_SCALE
            }
            button.setOnClickListener {
                selectActionButton(button)
                button.postDelayed({
                    openAppList()
                }, ANIMATION_DURATION)
            }
        }
    }

    private fun selectActionButton(selectedButton: View) {
        // 底部功能按钮保持单选：只有当前点击项 selected=true。
        actionButtons.forEach { button ->
            val selected = button == selectedButton
            button.isSelected = selected
            button.animate()
                .scaleX(if (selected) SELECTED_SCALE else DEFAULT_SCALE)
                .scaleY(if (selected) SELECTED_SCALE else DEFAULT_SCALE)
                .setDuration(ANIMATION_DURATION)
                .start()
        }
    }

    private fun View.setTouchScaleFeedback(targetScale: () -> Float) {
        // 所有触屏控件按下缩小，松手恢复到默认或选中态目标缩放。
        setOnTouchListener { touchedView, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    touchedView.animate()
                        .scaleX(PRESSED_SCALE)
                        .scaleY(PRESSED_SCALE)
                        .setDuration(ANIMATION_DURATION)
                        .start()
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    val scale = targetScale()
                    touchedView.animate()
                        .scaleX(scale)
                        .scaleY(scale)
                        .setDuration(ANIMATION_DURATION)
                        .start()
                }
            }
            false
        }
    }

    private fun updateClock() {
        val now = Date()
        timeText.text = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(now)
        dateText.text = SimpleDateFormat("EEEE,MMMM dd", Locale.ENGLISH).format(now)
    }

    private fun openAppList() {
        startActivity(Intent(this, AppListActivity::class.java))
    }

    private fun hideSystemBars() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private companion object {
        const val PRESSED_SCALE = 0.95f
        const val DEFAULT_SCALE = 1.0f
        const val SELECTED_SCALE = 1.05f
        const val ANIMATION_DURATION = 120L
        const val ONE_MINUTE = 60_000L
    }
}
