# FrameDate ProGuard / R8 Rules (Play Store Release)

# Keep readable line numbers and source file names for Play Console crash deobfuscation
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep AndroidX ExifInterface internals
-keep class androidx.exifinterface.media.ExifInterface { *; }

# Keep enum values used by deterministic string serializers (Settings, Presets, Undo)
-keepclassmembers enum dev.japt.framedate.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Suppress harmless warnings from optional JVM/Coroutines/Coil annotations
-dontwarn kotlinx.coroutines.**
-dontwarn coil.**
