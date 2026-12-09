package com.rifat.shadowmodmenu

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

class FloatingMenuService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var floatingButton: View
    private lateinit var menuView: LinearLayout
    private var menuVisible = false

    private var layoutParamsButton: WindowManager.LayoutParams? = null
    private var layoutParamsMenu: WindowManager.LayoutParams? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundWithNotification()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createFloatingButton()
        createMenuView()
    }

    private fun startForegroundWithNotification() {
        val channelId = "rifat_shadow_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Shadow Menu", NotificationManager.IMPORTANCE_LOW)
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
        val notification: Notification = Notification.Builder(this, channelId)
            .setContentTitle("RIFAT SHADOW MOD MENU")
            .setContentText("Floating menu is running")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .build()
        startForeground(1, notification)
    }

    private fun createFloatingButton() {
        val button = TextView(this).apply {
            text = "R"
            setTextColor(Color.WHITE)
            textSize = 20f
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#6A0DAD"))
            setPadding(30, 30, 30, 30)
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = SettingsManager.getFloatingX(this@FloatingMenuService)
            y = SettingsManager.getFloatingY(this@FloatingMenuService)
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        button.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(button, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    SettingsManager.saveFloatingPosition(this@FloatingMenuService, params.x, params.y)
                    if (Math.abs(event.rawX - initialTouchX) < 10 && Math.abs(event.rawY - initialTouchY) < 10) {
                        toggleMenu()
                    }
                    true
                }
                else -> false
            }
        }

        floatingButton = button
        layoutParamsButton = params
        windowManager.addView(floatingButton, params)
    }

    private fun createMenuView() {
        menuView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1A1A1A"))
            setPadding(40, 40, 40, 40)
        }

        val title = TextView(this).apply {
            text = "RIFAT SHADOW MENU"
            setTextColor(Color.parseColor("#BB86FC"))
            textSize = 18f
            setPadding(0, 0, 0, 20)
        }
        menuView.addView(title)

        val zoomSwitch = Switch(this).apply {
            text = "Zoom"
            setTextColor(Color.WHITE)
            isChecked = FeatureManager.isZoomEnabled(this@FloatingMenuService)
            setOnCheckedChangeListener { _, isChecked ->
                FeatureManager.setZoomEnabled(this@FloatingMenuService, isChecked)
            }
        }
        menuView.addView(zoomSwitch)

        val fullbrightSwitch = Switch(this).apply {
            text = "Fullbright"
            setTextColor(Color.WHITE)
            isChecked = FeatureManager.isFullbrightEnabled(this@FloatingMenuService)
            setOnCheckedChangeListener { _, isChecked ->
                FeatureManager.setFullbrightEnabled(this@FloatingMenuService, isChecked)
            }
        }
        menuView.addView(fullbrightSwitch)

        val closeBtn = Button(this).apply {
            text = "Close Menu"
            setBackgroundColor(Color.parseColor("#6A0DAD"))
            setTextColor(Color.WHITE)
            setOnClickListener { hideMenu() }
        }
        menuView.addView(closeBtn)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        layoutParamsMenu = params
    }

    private fun toggleMenu() {
        if (menuVisible) hideMenu() else showMenu()
    }

    private fun showMenu() {
        if (!menuVisible) {
            windowManager.addView(menuView, layoutParamsMenu)
            menuVisible = true
        }
    }

    private fun hideMenu() {
        if (menuVisible) {
            windowManager.removeView(menuView)
            menuVisible = false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::floatingButton.isInitialized) windowManager.removeView(floatingButton)
        if (::menuView.isInitialized && menuVisible) windowManager.removeView(menuView)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
