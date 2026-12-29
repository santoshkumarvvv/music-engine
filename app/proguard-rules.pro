# Keep Mikasa engine models, app classes, and JS runner.
-keep class com.mikasa.engine.** { *; }
-keep class com.mikasa.music.** { *; }
-dontwarn org.mozilla.javascript.**

# Keep Google Play Core In-App Update classes for release builds
-keep class com.google.android.play.core.appupdate.** { *; }
-keep class com.google.android.play.core.install.** { *; }
-keep class com.google.android.play.core.common.** { *; }
-keep class com.google.android.gms.tasks.** { *; }
-keep class com.mikasa.music.update.** { *; }
-dontwarn com.google.android.play.core.**
