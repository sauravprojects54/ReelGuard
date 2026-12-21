package com.reelguard

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/** All counters live in SharedPreferences. Change MIN_REELS / MAX_REELS to change how often the quiz appears. */
object Stats {
    const val MIN_REELS = 5
    const val MAX_REELS = 7

    private const val FILE = "reelguard"

    private fun p(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun countToday(c: Context, appKey: String? = null): Int {
        val key = if (appKey == null) "day_${today()}" else "${appKey}_${today()}"
        return p(c).getInt(key, 0)
    }

    fun solved(c: Context): Int = p(c).getInt("solved", 0)

    fun sinceQuiz(c: Context): Int = p(c).getInt("since", 0)

    fun target(c: Context): Int {
        val saved = p(c).getInt("target", 0)
        if (saved in MIN_REELS..MAX_REELS) return saved
        return newTarget(c)
    }

    private fun newTarget(c: Context): Int {
        val t = Random.nextInt(MIN_REELS, MAX_REELS + 1)
        p(c).edit().putInt("target", t).apply()
        return t
    }

    /** Adds one reel. Returns true when it is time to show the quiz. */
    fun addReel(c: Context, appKey: String): Boolean {
        val d = today()
        val sp = p(c)
        val since = sp.getInt("since", 0) + 1
        sp.edit()
            .putInt("day_$d", sp.getInt("day_$d", 0) + 1)
            .putInt("${appKey}_$d", sp.getInt("${appKey}_$d", 0) + 1)
            .putInt("since", since)
            .apply()
        return since >= target(c)
    }

    /** Called after the quiz is answered correctly or the user leaves via Home. */
    fun resetCycle(c: Context, solvedOne: Boolean) {
        val sp = p(c)
        sp.edit()
            .putInt("since", 0)
            .putInt("solved", sp.getInt("solved", 0) + if (solvedOne) 1 else 0)
            .apply()
        newTarget(c)
    }

    fun resetToday(c: Context) {
        val d = today()
        p(c).edit()
            .remove("day_$d").remove("ig_$d").remove("yt_$d")
            .putInt("since", 0)
            .apply()
    }
}
