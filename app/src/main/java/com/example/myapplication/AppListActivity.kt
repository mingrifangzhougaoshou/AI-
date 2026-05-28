package com.example.myapplication

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.util.concurrent.Executors

class AppListActivity : AppCompatActivity() {
    private lateinit var countText: TextView
    private lateinit var appListContainer: LinearLayout
    private val mainHandler = Handler(Looper.getMainLooper())
    private val appLoadExecutor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_app_list)
        hideSystemBars()

        countText = findViewById(R.id.tvCount)
        appListContainer = findViewById(R.id.appListContainer)

        findViewById<TextView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        loadInstalledApps()
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
    }

    override fun onDestroy() {
        appLoadExecutor.shutdownNow()
        super.onDestroy()
    }

    private fun loadInstalledApps() {
        appListContainer.removeAllViews()
        countText.text = getString(R.string.installed_apps_count, 0)

        appLoadExecutor.execute {
            val installedApps = getInstalledApplications()
                .asSequence()
                .take(MAX_DISPLAYED_APPS)
                .map { appInfo ->
                    InstalledAppUiModel(
                        name = appInfo.loadLabel(packageManager).toString(),
                        packageName = appInfo.packageName,
                        icon = appInfo
                    )
                }
                .toList()

            mainHandler.post {
                if (isFinishing || isDestroyed) return@post
                showInstalledApps(installedApps)
            }
        }
    }

    private fun showInstalledApps(installedApps: List<InstalledAppUiModel>) {
        countText.text = getString(R.string.installed_apps_count, installedApps.size)
        appListContainer.removeAllViews()
        if (installedApps.isEmpty()) {
            appListContainer.addView(createEmptyView())
            return
        }
        installedApps.forEach { app ->
            appListContainer.addView(createAppRow(app))
        }
    }

    private fun getInstalledApplications(): List<ApplicationInfo> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getInstalledApplications(
                PackageManager.ApplicationInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.getInstalledApplications(0)
        }
    }

    private fun createAppRow(app: InstalledAppUiModel): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = getDrawable(R.drawable.bg_app_list_item)
            setPadding(dp(12), dp(7), dp(12), dp(7))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(42)
            ).apply {
                bottomMargin = dp(5)
            }
        }

        val iconView = ImageView(this).apply {
            setImageDrawable(app.icon.loadIcon(packageManager))
            layoutParams = LinearLayout.LayoutParams(dp(28), dp(28))
        }
        row.addView(iconView)

        val textColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                1f
            ).apply {
                marginStart = dp(10)
            }
        }

        val nameText = TextView(this).apply {
            text = app.name
            setTextColor(getColor(android.R.color.white))
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            includeFontPadding = false
            maxLines = 1
        }
        textColumn.addView(nameText)

        val packageText = TextView(this).apply {
            text = app.packageName
            setTextColor(0xCCFFFFFF.toInt())
            textSize = 9f
            includeFontPadding = false
            maxLines = 1
        }
        textColumn.addView(packageText)
        row.addView(textColumn)

        return row
    }

    private fun createEmptyView(): TextView {
        return TextView(this).apply {
            text = getString(R.string.installed_apps_empty)
            gravity = Gravity.CENTER
            setTextColor(getColor(android.R.color.white))
            textSize = 16f
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(160)
            )
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun hideSystemBars() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private data class InstalledAppUiModel(
        val name: String,
        val packageName: String,
        val icon: ApplicationInfo
    )

    private companion object {
        const val MAX_DISPLAYED_APPS = 32
    }
}
