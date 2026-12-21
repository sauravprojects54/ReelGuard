package com.reelguard

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var total: TextView
    private lateinit var igCount: TextView
    private lateinit var ytCount: TextView
    private lateinit var next: TextView
    private lateinit var solved: TextView

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun tv(text: String, sizeSp: Float, color: Int = Color.parseColor("#1B1F24"), bold: Boolean = false) =
        TextView(this).apply {
            this.text = text
            textSize = sizeSp
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(48), dp(24), dp(24))
        }
        val scroll = ScrollView(this).apply { addView(col) }
        setContentView(scroll)

        col.addView(tv("ReelGuard", 30f, bold = true))
        col.addView(tv("Counts your reels and shorts, then asks you to solve a question.", 15f, Color.GRAY)
            .apply { setPadding(0, dp(4), 0, dp(20)) })

        status = tv("", 16f, bold = true)
        col.addView(status)

        val enable = Button(this).apply {
            text = "Open Accessibility settings"
            isAllCaps = false
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        col.addView(enable, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(8); bottomMargin = dp(8) })

        col.addView(tv(
            "Turn on ReelGuard under Installed apps. On Android 13+, if the switch is greyed out, open App info for " +
                "ReelGuard, tap the ⋮ menu and choose Allow restricted settings.",
            13f, Color.GRAY
        ).apply { setPadding(0, 0, 0, dp(20)) })

        total = tv("", 44f, Color.parseColor("#C2185B"), true)
        col.addView(tv("Reels / Shorts today", 14f, Color.GRAY))
        col.addView(total)
        igCount = tv("", 16f)
        ytCount = tv("", 16f)
        next = tv("", 16f)
        solved = tv("", 16f)
        listOf(igCount, ytCount, next, solved).forEach {
            it.setPadding(0, dp(8), 0, 0)
            col.addView(it)
        }

        val reset = Button(this).apply {
            text = "Reset today's count"
            isAllCaps = false
            setOnClickListener { Stats.resetToday(this@MainActivity); refresh() }
        }
        col.addView(reset, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(28) })
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun serviceEnabled(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?: return false
        val me = ComponentName(this, ReelCounterService::class.java).flattenToString()
        return enabled.split(':').any { it.equals(me, ignoreCase = true) }
    }

    private fun refresh() {
        val on = serviceEnabled()
        status.text = if (on) "● Running" else "● Not enabled yet"
        status.setTextColor(Color.parseColor(if (on) "#2E7D32" else "#C62828"))

        total.text = Stats.countToday(this).toString()
        igCount.text = "Instagram Reels: ${Stats.countToday(this, "ig")}"
        ytCount.text = "YouTube Shorts: ${Stats.countToday(this, "yt")}"
        val left = (Stats.target(this) - Stats.sinceQuiz(this)).coerceAtLeast(0)
        next.text = "Next question in: $left reels (every ${Stats.MIN_REELS}–${Stats.MAX_REELS})"
        solved.text = "Questions solved: ${Stats.solved(this)}"
    }
}
