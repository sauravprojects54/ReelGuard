# ReelGuard

Counts Instagram Reels and YouTube Shorts you scroll. After every 5-7 reels it covers the screen with
"Why did you touch your phone? It's study time" and an aptitude question. Answer correctly to continue.

## Build and install
1. Install Android Studio and open this folder (File > Open > ReelGuard). Wait for Gradle sync.
2. Turn on Developer options and USB debugging on your phone, connect it, press Run.
   (Or Build > Build APK(s) and copy the APK to your phone.)
3. Open ReelGuard > Open Accessibility settings > Installed apps > ReelGuard > turn on.
   Android 13+: if greyed out, long-press the app icon > App info > menu (three dots) > Allow restricted settings.

## Tuning
- Quiz frequency: MIN_REELS / MAX_REELS in Stats.kt
- If counting stops after an Instagram/YouTube update, the view ids changed: edit reelIdKeywords in Apps.kt
  (find ids with Layout Inspector or `adb shell uiautomator dump`).
- Question types: QuestionBank.kt

Privacy: the service only checks which view ids are on screen. Nothing is stored except counts, nothing is sent anywhere.
