# ---------------------------------------------------------------------------
# App-level R8 rules.
#
# The engine's own rules live in Bcore/consumer-rules.pro and are applied
# automatically because :app depends on :Bcore. The rules below cover the app
# layer and repeat the annotation keep, because a missing -keepattributes in
# the app module alone is enough to break the engine (that is exactly what
# happened in 5.0.0).
# ---------------------------------------------------------------------------

# Runtime annotations drive BlackReflection. Non-negotiable.
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes SourceFile,LineNumberTable

# Engine surface, repeated here so the app module is self-sufficient.
-keep class top.niunaijun.blackbox.** { *; }
-keep class top.niunaijun.jnihook.** { *; }
-keep class top.niunaijun.blackreflection.** { *; }
-keep class black.** { *; }
-keep interface black.** { *; }
-keep class mirror.** { *; }
-keep class android.** { *; }
-keep class com.android.** { *; }

# App data model: serialised by name in a few places and read by the UI.
-keep class com.lawloader.app.data.** { *; }

# Entry points named from the manifest.
-keep class com.lawloader.app.App { *; }
-keep class com.lawloader.app.MainActivity { *; }

# Compose
-dontwarn androidx.compose.**

# The engine touches hidden framework APIs; do not fail on them.
-dontwarn android.**
-dontwarn com.android.**
-dontwarn black.**
-dontwarn mirror.**
-dontwarn top.niunaijun.**
