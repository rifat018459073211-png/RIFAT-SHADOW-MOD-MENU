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
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class FloatingMenuService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var floatingButton: View
    private lateinit var menuView: LinearLayout
    private lateinit var featureList: LinearLayout
    private var menuVisible = false
    private var selectedCategory = "HOME"

    private var layoutParamsButton: WindowManager.LayoutParams? = null
    private var layoutParamsMenu: WindowManager.LayoutParams? = null

    private data class MenuFeature(val name: String, val category: String, val note: String)

    private data class StorageItem(val name: String, val enchantments: String, val note: String)

    private val storageItems = listOf(
        StorageItem("Netherite Armor Set", "Protection IV • Unbreaking III • Mending", "Helmet, Chestplate, Leggings ও Boots — আসল item server/world integration ছাড়া পাওয়া যাবে না।"),
        StorageItem("Custom Royal Armor", "Cosmetic Resource Pack", "Purple/Black royal design — এটি চেহারা বদলাবে, armor stats নয়।"),
        StorageItem("Netherite Sword", "Sharpness V • Looting III • Fire Aspect II • Unbreaking III • Mending", "Enchanted sword kit blueprint; server permission প্রয়োজন।"),
        StorageItem("Elytra", "Unbreaking III • Mending", "স্বাভাবিক Elytra; উড়তে game rules ও স্বাভাবিক mechanics লাগবে।"),
        StorageItem("Totem of Undying", "Vanilla item", "আসল Totem-এর স্বাভাবিক নিয়মে কাজ করবে।"),
        StorageItem("Flint and Steel", "Unbreaking III • Mending (যেখানে supported)", "Minecraft-এর lighter; enchantment compatibility version অনুযায়ী যাচাই করতে হবে।"),
        StorageItem("Auto Heal", "Item enchantment নয়", "এটি player feature; কেবল অনুমোদিত world/server integration দিয়ে কাজ করবে।")
    )

    private val features = listOf(
        MenuFeature("God Mode", "PLAYER", "নিজস্ব সার্ভারের Admin অনুমতি প্রয়োজন"),
        MenuFeature("Totem Mode", "PLAYER", "Vanilla Totem of Undying ব্যবহার; হাতে আসল Totem ও game rules প্রয়োজন—অসীম Totem নয়"),
        MenuFeature("Auto Heal", "PLAYER", "নিজস্ব সার্ভারের অনুমতি প্রয়োজন"),
        MenuFeature("Player Status", "PLAYER", "সার্ভার সংযোগ প্রয়োজন"),
        MenuFeature("Speed Mode", "MOVEMENT", "সার্ভার-সমর্থিত Player Effect"),
        MenuFeature("Flying Mode", "MOVEMENT", "নিজস্ব সার্ভারে অনুমোদিত Flight"),
        MenuFeature("Jump Boost", "MOVEMENT", "সার্ভার-সমর্থিত Player Effect"),
        MenuFeature("Safe Teleport", "TELEPORT", "Admin অনুমতি প্রয়োজন"),
        MenuFeature("Emergency Return", "TELEPORT", "Safe Spawn কনফিগার করতে হবে"),
        MenuFeature("X-Ray / Debug View", "VISUAL", "Resource Pack বা Debug Support প্রয়োজন"),
        MenuFeature("Night Vision", "VISUAL", "সার্ভার-সমর্থিত Effect"),
        MenuFeature("Fullbright", "VISUAL", "ক্লায়েন্ট-সাইড সীমাবদ্ধতা আছে"),
        MenuFeature("Zoom", "VISUAL", "ক্লায়েন্ট-সাইড বাস্তবায়ন প্রয়োজন"),
        MenuFeature("Coordinates", "HOME", "সার্ভার সংযোগের পর তথ্য দেখাবে"),
        MenuFeature("Compass", "HOME", "পরবর্তী ধাপে যুক্ত হবে"),
        MenuFeature("Time & Weather", "HOME", "সার্ভার সংযোগের পর তথ্য দেখাবে"),
        MenuFeature("Effect Manager", "PLAYER", "Admin অনুমতি প্রয়োজন"),
        MenuFeature("Quick Commands", "SERVER", "অনুমোদিত কমান্ড בלבד"),
        MenuFeature("Admin Tools", "SERVER", "Admin অনুমতি প্রয়োজন"),
        MenuFeature("Resource Pack Manager", "PACKS", "Minecraft Settings থেকে compatible pack নির্বাচন করতে হবে"),
        MenuFeature("Classic Texture Pack", "PACKS", "ক্লায়েন্টে pack import ও activate করতে হবে"),
        MenuFeature("HD / Realistic Texture Pack", "PACKS", "ডিভাইস ও Bedrock version অনুযায়ী compatible pack"),
        MenuFeature("Clear Water / Better Sky Pack", "PACKS", "Resource Pack দিয়ে visual পরিবর্তন"),
        MenuFeature("Elytra Wing Texture", "PACKS", "শুধু Elytra-এর চেহারা বদলায়; উড়ার ক্ষমতা দেয় না"),
        MenuFeature("Diamond Armor Set", "GEAR", "Armor item পেতে World inventory বা server permission লাগবে"),
        MenuFeature("Netherite Armor Set", "GEAR", "Armor item পেতে World inventory বা server permission লাগবে"),
        MenuFeature("Armor & Elytra Showcase", "GEAR", "Cosmetic preview; inventory-তে item যোগ করে না"),
        MenuFeature("Elytra Flight", "GEAR", "Elytra item ও স্বাভাবিক gameplay rules প্রয়োজন"),
        MenuFeature("Flying Mode", "GEAR", "Creative/অনুমোদিত server flight ছাড়া চালু হবে না"),
        MenuFeature("Open Shadow Storage", "STORAGE", "Storage screen এখন UI preview; আসল item transfer integration বাকি"),
        MenuFeature("Store Inventory Items", "STORAGE", "World/Server-backed storage সংযোগ ছাড়া item সরানো হবে না"),
        MenuFeature("Withdraw Stored Items", "STORAGE", "অনুমোদিত storage থেকে item ফেরত আনার ব্যবস্থা"),
        MenuFeature("Storage Capacity", "STORAGE", "সার্ভার storage যুক্ত হলে capacity দেখাবে")
    )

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

        val title = TextView(this).apply {
            text = "RIFAT SHADOW MENU"
            setTextColor(Color.parseColor("#D7B5FF"))
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 4, 4, 6)
        }
        root.addView(title)

        val status = TextView(this).apply {
            text = "SERVER: NOT CONNECTED  •  FEATURES NOT ACTIVE"
            setTextColor(Color.parseColor("#FFCC80"))
            textSize = 10f
            setPadding(4, 0, 4, 12)
        }
        root.addView(status)

        val categoryScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }
        val categoryRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val categories = listOf("HOME", "PLAYER", "MOVEMENT", "VISUAL", "PACKS", "GEAR", "STORAGE", "TELEPORT", "SERVER", "SETTINGS")
        categories.forEach { category ->
            val tab = TextView(this).apply {
                text = category
                textSize = 11f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                setPadding(13, 11, 13, 11)
                setBackgroundColor(if (category == selectedCategory) Color.parseColor("#6A0DAD") else Color.parseColor("#30263D"))
                setOnClickListener {
                    selectedCategory = category
                    rebuildFeatureList()
                    createMenuViewRefreshTabs(categoryRow, categories)
                }
            }
            categoryRow.addView(tab)
        }
        categoryScroll.addView(categoryRow)
        root.addView(categoryScroll)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
        }
        featureList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 10, 0, 8)
        }
        scroll.addView(featureList)
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val close = Button(this).apply {
            text = "CLOSE MENU"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#6A0DAD"))
            setOnClickListener { hideMenu() }
        }
        root.addView(close)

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

    private fun createMenuViewRefreshTabs(row: LinearLayout, categories: List<String>) {
        row.removeAllViews()
        categories.forEach { category ->
            val tab = TextView(this).apply {
                text = category
                textSize = 11f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                setPadding(13, 11, 13, 11)
                setBackgroundColor(if (category == selectedCategory) Color.parseColor("#6A0DAD") else Color.parseColor("#30263D"))
                setOnClickListener {
                    selectedCategory = category
                    rebuildFeatureList()
                    createMenuViewRefreshTabs(row, categories)
                }
            }
            row.addView(tab)
        }
    }

    private fun rebuildFeatureList() {
        if (!::featureList.isInitialized) return
        featureList.removeAllViews()
        if (selectedCategory == "STORAGE") {
            featureList.addView(makeInfoRow("SHADOW STORAGE • ITEM BLUEPRINT"))
            featureList.addView(makeInfoRow("নিচের তালিকা এখন প্রস্তুতিমূলক তালিকা। Server/World add-on যুক্ত না হওয়া পর্যন্ত কোনো item স্বয়ংক্রিয়ভাবে জমা বা inventory-তে যাবে না।"))
            storageItems.forEach { item -> featureList.addView(makeStorageItemRow(item)) }
            return
        }

        val visible = if (selectedCategory == "SETTINGS") {
            listOf("Connection settings will be added in the server integration phase.")
        } else {
            features.filter { selectedCategory == "HOME" || it.category == selectedCategory }
                .map { it.name + "||" + it.note }
        }

        visible.forEach { item ->
            if (selectedCategory == "SETTINGS") {
                featureList.addView(makeInfoRow(item))
            } else {
                val parts = item.split("||", limit = 2)
                featureList.addView(makeFeatureRow(parts[0], parts.getOrElse(1) { "" }))
            }
        }
        if (visible.isEmpty()) featureList.addView(makeInfoRow("এই বিভাগে কোনো ফিচার নেই।"))
    }

    private fun makeStorageItemRow(item: StorageItem): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(Color.parseColor("#30263D"))
        }
        card.addView(TextView(this).apply {
            text = item.name
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })
        card.addView(TextView(this).apply {
            text = item.enchantments
            textSize = 11f
            setTextColor(Color.parseColor("#D7B5FF"))
            setPadding(0, 5, 0, 3)
        })
        card.addView(TextView(this).apply {
            text = item.note
            textSize = 10f
            setTextColor(Color.parseColor("#B9AFC5"))
        })
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, 8)
        card.layoutParams = params
        return card
    }

    private fun makeFeatureRow(name: String, note: String): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 8, 12, 8)
            setBackgroundColor(Color.parseColor("#241D30"))
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val label = TextView(this).apply {
            text = name
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        top.addView(label, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val toggle = Switch(this).apply {
            isChecked = false
            setOnCheckedChangeListener { button, checked ->
                if (checked) {
                    button.isChecked = false
                    Toast.makeText(this@FloatingMenuService,
                        "$name: সার্ভার সংযোগ ও বাস্তব ইন্টিগ্রেশন এখনো প্রস্তুত নয়",
                        Toast.LENGTH_LONG).show()
                }
            }
        }
        top.addView(toggle)
        row.addView(top)
        val description = TextView(this).apply {
            text = note
            textSize = 10f
            setTextColor(Color.parseColor("#B9AFC5"))
            setPadding(0, 2, 0, 0)
        }
        row.addView(description)
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, 7)
        row.layoutParams = params
        return row
    }

    private fun makeInfoRow(message: String): View {
        return TextView(this).apply {
            text = message
            textSize = 12f
            setTextColor(Color.WHITE)
            setPadding(12, 18, 12, 18)
        }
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
