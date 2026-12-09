package com.rifat.shadowmodmenu

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class FloatingMenuService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var floatingButton: View
    private lateinit var menuView: LinearLayout
    private lateinit var featureList: LinearLayout
    private var menuVisible = false
    private var selectedCategory = "HOME"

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
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification: Notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            Notification.Builder(this)
        }.setContentTitle("RIFAT SHADOW MOD MENU")
            .setContentText("Floating menu is running")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .build()
        startForeground(1, notification)
    }

    private fun createFloatingButton() {
        val button = TextView(this).apply {
            text = "R"
            setTextColor(Color.WHITE)
            textSize = 21f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#6A0DAD"))
            setPadding(28, 22, 28, 22)
            elevation = 12f
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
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
                    if (button.isAttachedToWindow) windowManager.updateViewLayout(button, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    SettingsManager.saveFloatingPosition(this@FloatingMenuService, params.x, params.y)
                    if (kotlin.math.abs(event.rawX - initialTouchX) < 10 &&
                        kotlin.math.abs(event.rawY - initialTouchY) < 10) toggleMenu()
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
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#17131F"))
            setPadding(18, 18, 18, 18)
        }

        root.addView(TextView(this).apply {
            text = "RIFAT SHADOW MENU"
            setTextColor(Color.parseColor("#D7B5FF"))
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 4, 4, 6)
        })

        root.addView(TextView(this).apply {
            text = "LOCAL APP FEATURES ONLY"
            setTextColor(Color.parseColor("#FFCC80"))
            textSize = 10f
            setPadding(4, 0, 4, 12)
        })

        val categoryScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val categoryRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val categories = listOf("HOME", "SETTINGS")
        categories.forEach { category ->
            categoryRow.addView(makeCategoryTab(category, categoryRow, categories))
        }
        categoryScroll.addView(categoryRow)
        root.addView(categoryScroll)

        val scroll = ScrollView(this).apply { isFillViewport = true }
        featureList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 10, 0, 8)
        }
        scroll.addView(featureList)
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        root.addView(Button(this).apply {
            text = "CLOSE MENU"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#6A0DAD"))
            setOnClickListener { hideMenu() }
        })

        menuView = root
        layoutParamsMenu = WindowManager.LayoutParams(
            (resources.displayMetrics.widthPixels * 0.88f).toInt(),
            (resources.displayMetrics.heightPixels * 0.72f).toInt(),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }

        rebuildFeatureList()
    }

    private fun makeCategoryTab(
        category: String,
        row: LinearLayout,
        categories: List<String>
    ): TextView = TextView(this).apply {
        text = category
        textSize = 11f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        setPadding(13, 11, 13, 11)
        setBackgroundColor(if (category == selectedCategory) Color.parseColor("#6A0DAD") else Color.parseColor("#30263D"))
        setOnClickListener {
            selectedCategory = category
            rebuildFeatureList()
            row.removeAllViews()
            categories.forEach { item -> row.addView(makeCategoryTab(item, row, categories)) }
        }
    }

    private fun rebuildFeatureList() {
        if (!::featureList.isInitialized) return
        featureList.removeAllViews()
        if (selectedCategory == "HOME") {
            featureList.addView(makeInfoRow("FLOATING MENU: ACTIVE", true))
            featureList.addView(makeInfoRow("R BUTTON: DRAG TO MOVE", false))
            featureList.addView(makeInfoRow("POSITION: SAVED AUTOMATICALLY", false))
            featureList.addView(makeInfoRow("TAP R BUTTON: OPEN OR CLOSE MENU", false))
            featureList.addView(makeInfoRow("এই অ্যাপের বর্তমান কার্যকর অংশ হলো Floating Menu, R বাটন সরানো, অবস্থান সংরক্ষণ এবং Menu খোলা/বন্ধ করা।", false))
            featureList.addView(makeInfoRow("Minecraft-এর Health, Inventory, Items, Flight বা Server Data এই মেনু থেকে নিয়ন্ত্রণ করা হচ্ছে না।", false))
        } else {
            featureList.addView(makeInfoRow("Floating button-এর অবস্থান স্বয়ংক্রিয়ভাবে সংরক্ষিত হয়।", false))
            featureList.addView(makeInfoRow("Backend health পরীক্ষা ও test request পাঠানোর অপশন মূল অ্যাপের স্ক্রিনে আছে। Test request Minecraft action চালায় না।", false))
            featureList.addView(makeInfoRow("অন্যের সার্ভারে অনুমতি ছাড়া gameplay পরিবর্তন বা item storage সমর্থিত নয়।", false))
        }
    }

    private fun makeInfoRow(message: String, highlighted: Boolean): View =
        TextView(this).apply {
            text = message
            textSize = if (highlighted) 14f else 12f
            typeface = if (highlighted) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            setTextColor(if (highlighted) Color.parseColor("#D7B5FF") else Color.WHITE)
            setPadding(12, 14, 12, 14)
            setBackgroundColor(if (highlighted) Color.parseColor("#30263D") else Color.TRANSPARENT)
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
        if (::floatingButton.isInitialized && floatingButton.isAttachedToWindow) {
            windowManager.removeView(floatingButton)
        }
        if (::menuView.isInitialized && menuView.isAttachedToWindow) {
            windowManager.removeView(menuView)
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
