package com.rifat.shadowmodmenu

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var urlInput: EditText
    private lateinit var tokenInput: EditText
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(42, 70, 42, 42) }
        layout.addView(TextView(this).apply { text = "RIFAT SHADOW MOD MENU"; textSize = 22f; setPadding(0, 0, 0, 20) })
        urlInput = EditText(this).apply {
            hint = "Backend URL (default: http://127.0.0.1:8787)"
            setSingleLine(true)
            setText(getPreferences(MODE_PRIVATE).getString("backend_url", "http://127.0.0.1:8787"))
        }
        layout.addView(urlInput)
        tokenInput = EditText(this).apply { hint = "SHADOW_APK_TOKEN (not saved)"; setSingleLine(true); inputType = 129 }
        layout.addView(tokenInput)
        statusText = TextView(this).apply { text = "Backend: NOT CHECKED"; setPadding(0, 12, 0, 12) }
        layout.addView(statusText)
        layout.addView(Button(this).apply { text = "TEST BACKEND CONNECTION"; setOnClickListener { testBackend() } })
        layout.addView(Button(this).apply { text = "SEND PLAYER STATUS TEST"; setOnClickListener { sendPlayerStatus() } })
        layout.addView(Button(this).apply {
            text = "START FLOATING MENU"
            setOnClickListener { if (checkOverlayPermission()) startFloatingService() else requestOverlayPermission() }
        })
        layout.addView(TextView(this).apply {
            text = "A successful health check confirms only the API is reachable. Minecraft gameplay is not connected yet."
            textSize = 12f; setPadding(0, 18, 0, 0)
        })
        setContentView(layout)
    }

    private fun backendUrl(): String = urlInput.text.toString().trim().ifBlank { "http://127.0.0.1:8787" }

    private fun testBackend() {
        val url = backendUrl()
        statusText.text = "Backend: CHECKING..."
        getPreferences(MODE_PRIVATE).edit().putString("backend_url", url).apply()
        executor.execute {
            try {
                val health = BackendClient.checkHealth(url)
                runOnUiThread {
                    statusText.text = if (health.ok) "Backend: ONLINE (${health.service})" else "Backend: ERROR (${health.message})"
                }
            } catch (e: Exception) {
                runOnUiThread { statusText.text = "Backend: OFFLINE (${e.message ?: "connection error"})" }
            }
        }
    }

    private fun sendPlayerStatus() {
        val url = backendUrl()
        val token = tokenInput.text.toString().trim()
        if (token.isBlank()) { statusText.text = "Enter the APK token generated in Termux."; return }
        statusText.text = "Sending test request..."
        executor.execute {
            try {
                val response = BackendClient.submitCommand(url, token, "player_status")
                runOnUiThread { statusText.text = "Request queued (not executed): $response" }
            } catch (e: Exception) {
                runOnUiThread { statusText.text = "Request failed: ${e.message ?: "unknown error"}" }
            }
        }
    }

    private fun checkOverlayPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(this) else true

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
    }

    private fun startFloatingService() {
        val intent = Intent(this, FloatingMenuService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
    }

    override fun onDestroy() { executor.shutdown(); super.onDestroy() }
}
