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


# Reglas para BASS core (JNI)
-keep class com.un4seen.bass.BASS { *; }
-keepclassmembers class com.un4seen.bass.BASS { *; }

# Reglas para BASSmix (JNI)
-keep class com.un4seen.bass.BASSmix { *; }
-keepclassmembers class com.un4seen.bass.BASSmix { *; }

# Reglas para BASS_AAC (JNI)
-keep class com.un4seen.bass.BASS_AAC { *; }
-keepclassmembers class com.un4seen.bass.BASS_AAC { *; }

# Reglas para BASSOPUS (JNI)
-keep class com.un4seen.bass.BASSOPUS { *; }
-keepclassmembers class com.un4seen.bass.BASSOPUS { *; }

# Reglas para BASSFLAC (JNI)
-keep class com.un4seen.bass.BASSFLAC { *; }
-keepclassmembers class com.un4seen.bass.BASSFLAC { *; }

# Reglas para BASSALAC (JNI)
-keep class com.un4seen.bass.BASSALAC { *; }
-keepclassmembers class com.un4seen.bass.BASSALAC { *; }

# Reglas para BASSAPE (JNI)
-keep class com.un4seen.bass.BASSAPE { *; }
-keepclassmembers class com.un4seen.bass.BASSAPE { *; }

# Reglas para BASSWV (JNI)
-keep class com.un4seen.bass.BASSWV { *; }
-keepclassmembers class com.un4seen.bass.BASSWV { *; }

# Reglas para BASSDSD (JNI)
-keep class com.un4seen.bass.BASSDSD { *; }
-keepclassmembers class com.un4seen.bass.BASSDSD { *; }

# ---------------------------------------------------------------------------
# Reglas para TwedMediaInfo (JNI + API pública)
# ---------------------------------------------------------------------------
-keep class com.twedmediainfo.android.** { *; }
-keepclassmembers class com.twedmediainfo.android.** { *; }
-keep class com.twedmediainfo.android.internal.** { *; }
-keepclassmembers class com.twedmediainfo.android.internal.** { *; }

# ---------------------------------------------------------------------------
# BASS: callbacks nativos (SYNCPROC) y clases anidadas
# ---------------------------------------------------------------------------
-keep class com.un4seen.bass.** { *; }
-keep interface com.un4seen.bass.** { *; }
-keepclassmembers class com.un4seen.bass.** { *; }
-keep class * implements com.un4seen.bass.BASS$SYNCPROC { *; }

# ---------------------------------------------------------------------------
# libmpv JNI bridge (mpv-android)
# Los símbolos JNI en libplayer.so codifican el nombre exacto del paquete
# is.xyz.mpv. Si R8 renombra estas clases, el enlace nativo se rompe.
# ---------------------------------------------------------------------------
-keep class is.xyz.mpv.** { *; }
-keep interface is.xyz.mpv.** { *; }
-keepclassmembers class is.xyz.mpv.** { *; }