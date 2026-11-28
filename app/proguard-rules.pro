# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name..
#-renamesourcefileattribute SourceFile


# ---------------------------------------------------------------------------
# Reglas para TwedMediaInfo (JNI + API pública)
# ---------------------------------------------------------------------------
-keep class com.twedmediainfo.android.** { *; }
-keepclassmembers class com.twedmediainfo.android.** { *; }
-keep class com.twedmediainfo.android.internal.** { *; }
-keepclassmembers class com.twedmediainfo.android.internal.** { *; }

# ---------------------------------------------------------------------------
# libmpv JNI bridge (mpv-android)
# Los símbolos JNI en libplayer.so codifican el nombre exacto del paquete
# is.xyz.mpv. Si R8 renombra estas clases, el enlace nativo se rompe.
# ---------------------------------------------------------------------------
-keep class is.xyz.mpv.** { *; }
-keep interface is.xyz.mpv.** { *; }
-keepclassmembers class is.xyz.mpv.** { *; }