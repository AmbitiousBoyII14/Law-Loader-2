# ---------------------------------------------------------------------------
# Consumer rules for the BlackBox engine.
#
# These are applied to ANY app that depends on :Bcore, including the release
# build of :app. They are the reason the engine survives R8.
#
# HISTORY: the v5.0.0 build shipped without -keepattributes, so R8 stripped
# RuntimeVisibleAnnotations from every class. BlackReflection resolves its
# target class with clazz.getAnnotation(BClassName.class); with the annotation
# gone that call returns null and the engine throws
#   "Not found @BlackClass or @BlackStrClass"
# from a static initialiser, which surfaces as ExceptionInInitializerError and
# kills the process before the first frame. Do not remove the keepattributes
# line below.
# ---------------------------------------------------------------------------

# Runtime annotations are read reflectively at runtime. Without this, every
# @BClassName / @BMethod / @BField lookup fails.
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes SourceFile,LineNumberTable

# The engine itself: reached by reflection, JNI and manifest.
-keep class top.niunaijun.blackbox.** { *; }
-keep class top.niunaijun.jnihook.** { *; }
-keep class top.niunaijun.blackreflection.** { *; }

# The mirror layer. These interfaces carry the @BClassName annotations that
# name the real framework class, and the generated BR* classes implement them.
# Renaming either side breaks the lookup, so both are kept verbatim.
-keep class black.** { *; }
-keep interface black.** { *; }
-keep class mirror.** { *; }
-keep class android.** { *; }
-keep class com.android.** { *; }

# Annotation types must keep their own retention or the lookup above fails.
-keep @interface top.niunaijun.blackreflection.annotation.** { *; }
-keep @top.niunaijun.blackreflection.annotation.BClass class * { *; }
-keep @top.niunaijun.blackreflection.annotation.BClassName class * { *; }
-keep @top.niunaijun.blackreflection.annotation.BClassNameNotProcess class * { *; }

# Generated BR* proxies: the processor emits one method per annotated member
# and BlackReflection dispatches on the method name, so names must not change.
-keepclasseswithmembernames class * {
    @top.niunaijun.blackreflection.annotation.BField.* <methods>;
    @top.niunaijun.blackreflection.annotation.BFieldNotProcess.* <methods>;
    @top.niunaijun.blackreflection.annotation.BFieldSetNotProcess.* <methods>;
    @top.niunaijun.blackreflection.annotation.BFieldCheckNotProcess.* <methods>;
    @top.niunaijun.blackreflection.annotation.BMethod.* <methods>;
    @top.niunaijun.blackreflection.annotation.BStaticField.* <methods>;
    @top.niunaijun.blackreflection.annotation.BStaticMethod.* <methods>;
    @top.niunaijun.blackreflection.annotation.BMethodCheckNotProcess.* <methods>;
    @top.niunaijun.blackreflection.annotation.BConstructor.* <methods>;
    @top.niunaijun.blackreflection.annotation.BConstructorNotProcess.* <methods>;
}

# Native entry points are resolved by name from libblackbox.so.
-keepclasseswithmembernames class * {
    native <methods>;
}

# FreeReflection reaches into hidden APIs by name.
-keep class me.weishu.reflection.** { *; }
-dontwarn me.weishu.reflection.**

# The engine references framework internals that do not exist in the public
# SDK; R8 cannot resolve them and must not fail the build over it.
-dontwarn android.**
-dontwarn com.android.**
-dontwarn black.**
-dontwarn mirror.**
-dontwarn top.niunaijun.**
