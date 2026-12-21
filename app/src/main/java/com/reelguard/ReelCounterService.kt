package com.reelguard

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class ReelCounterService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastCountAt = 0L
    private var overlay: View? = null
    private lateinit var wm: WindowManager

    override fun onServiceConnected() {
        super.onServiceConnected()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        removeOverlay()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        if (event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return
        if (overlay != null) return

        val app = Apps.byPackage(event.packageName?.toString() ?: return) ?: return

        // One swipe fires several scroll events, so count at most one reel per second.
        val now = System.currentTimeMillis()
        if (now - lastCountAt < 1000) return

        val root = rootInActiveWindow ?: return
        if (!isOnReelsScreen(root, app)) return

        lastCountAt = now
        if (Stats.addReel(this, app.key)) showQuiz()
    }

    /** Looks through the screen for a view id that belongs to the reels / shorts player. */
    private fun isOnReelsScreen(root: AccessibilityNodeInfo, app: WatchedApp): Boolean {
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var visited = 0
        while (queue.isNotEmpty() && visited < 500) {
            val node = queue.removeFirst()
            visited++
            val id = node.viewIdResourceName
            if (id != null && app.reelIdKeywords.any { id.contains(it) }) return true
            for (i in 0 until node.childCount) node.getChild(i)?.let { queue.add(it) }
        }
        return false
    }

    // ---------- Quiz overlay ----------

    private class KeyBlockingLayout(c: android.content.Context) : FrameLayout(c) {
        override fun dispatchKeyEvent(event: KeyEvent): Boolean {
            // Swallow Back so the quiz can't be dismissed with it.
            return if (event.keyCode == KeyEvent.KEYCODE_BACK) true else super.dispatchKeyEvent(event)
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radiusDp: Int = 14) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }

    private fun showQuiz() {
        if (overlay != null) return

        val root = KeyBlockingLayout(this).apply {
            setBackgroundColor(Color.parseColor("#F2101418"))
            isFocusable = true
            isFocusableInTouchMode = true
        }
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(56), dp(24), dp(32))
        }
        scroll.addView(col)
        root.addView(scroll, FrameLayout.LayoutParams(-1, -1))

        fun tv(text: String, sizeSp: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
            this.text = text
            textSize = sizeSp
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

        col.addView(tv("📚 Why did you touch your phone?", 24f, Color.WHITE, true))
        col.addView(tv(
            "It's study time. No need to scroll.\nYou've watched ${Stats.countToday(this)} reels today.",
            16f, Color.parseColor("#FFB4A8")
        ).apply { setPadding(0, dp(10), 0, dp(24)) })

        val qText = tv("", 19f, Color.WHITE, true).apply { setPadding(0, 0, 0, dp(16)) }
        val feedback = tv("", 15f, Color.WHITE).apply { setPadding(0, dp(12), 0, dp(12)) }
        val optionsBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(tv("Solve this to continue:", 14f, Color.parseColor("#9AA5B1")))
        col.addView(qText)
        col.addView(optionsBox)
        col.addView(feedback)

        val home = Button(this).apply {
            text = "Close the reels and go Home"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = rounded(Color.parseColor("#2E7D5B"))
            setOnClickListener {
                Stats.resetCycle(this@ReelCounterService, solvedOne = false)
                removeOverlay()
                performGlobalAction(GLOBAL_ACTION_HOME)
            }
        }
        col.addView(home, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(20) })

        fun loadQuestion() {
            val q = QuestionBank.next()
            qText.text = q.text
            feedback.text = ""
            optionsBox.removeAllViews()
            q.options.forEachIndexed { i, label ->
                val b = Button(this).apply {
                    text = label
                    isAllCaps = false
                    textSize = 17f
                    setTextColor(Color.WHITE)
                    background = rounded(Color.parseColor("#2B3440"))
                    setOnClickListener {
                        if (i == q.answerIndex) {
                            feedback.text = "✅ Correct! ${q.explanation}"
                            feedback.setTextColor(Color.parseColor("#7CE0A8"))
                            optionsBox.children().forEach { it.isEnabled = false }
                            handler.postDelayed({
                                Stats.resetCycle(this@ReelCounterService, solvedOne = true)
                                removeOverlay()
                            }, 1800)
                        } else {
                            feedback.text = "❌ Not quite. Here's a new one."
                            feedback.setTextColor(Color.parseColor("#FF8A80"))
                            optionsBox.children().forEach { it.isEnabled = false }
                            handler.postDelayed({ loadQuestion() }, 1100)
                        }
                    }
                }
                optionsBox.addView(b, LinearLayout.LayoutParams(-1, dp(56)).apply { bottomMargin = dp(10) })
            }
        }
        loadQuestion()

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }

        wm.addView(root, lp)
        overlay = root
        root.requestFocus()
    }

    private fun LinearLayout.children(): List<View> = (0 until childCount).map { getChildAt(it) }

    private fun removeOverlay() {
        overlay?.let {
            try { wm.removeView(it) } catch (_: Exception) {}
        }
        overlay = null
        lastCountAt = System.currentTimeMillis()
    }
}
