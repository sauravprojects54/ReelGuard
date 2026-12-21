package com.reelguard

/**
 * Which apps we watch and how to recognise their reels / shorts screen.
 *
 * The service looks for any view id on screen that contains one of the keywords.
 * Instagram and YouTube rename these ids now and then. If counting stops working
 * after an app update, find the new id (Android Studio > Tools > Layout Inspector,
 * or `adb shell uiautomator dump`) and add a keyword here.
 */
data class WatchedApp(
    val key: String,
    val label: String,
    val pkg: String,
    val reelIdKeywords: List<String>
)

object Apps {
    val all = listOf(
        WatchedApp(
            key = "ig",
            label = "Instagram Reels",
            pkg = "com.instagram.android",
            reelIdKeywords = listOf("clips_viewer", "clips_video", "clips_swipe")
        ),
        WatchedApp(
            key = "yt",
            label = "YouTube Shorts",
            pkg = "com.google.android.youtube",
            reelIdKeywords = listOf("reel_recycler", "reel_player", "reel_watch", "shorts_")
        )
    )

    fun byPackage(pkg: String): WatchedApp? = all.firstOrNull { it.pkg == pkg }
}
