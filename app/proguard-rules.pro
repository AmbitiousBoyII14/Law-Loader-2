# The engine is reached through reflection and JNI; keep its surface intact.
-keep class top.niunaijun.blackbox.** { *; }
-keep class com.lawloader.app.data.** { *; }

# Compose
-dontwarn androidx.compose.**

# Keep the application class referenced from the manifest.
-keep class com.lawloader.app.App { *; }
-keep class com.lawloader.app.MainActivity { *; }
