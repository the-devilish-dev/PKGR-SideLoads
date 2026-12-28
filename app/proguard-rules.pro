# ProGuard configuration for TextGuard.
#
# This file controls how the R8/ProGuard optimizer treats your code for
# release builds.  Because TextGuard uses Kotlin, Room, and reflection,
# certain classes must be kept to ensure correct behaviour.  You can
# customize these rules as you add more features.

# Keep Room database and entity classes.  Room uses annotation
# processing and generates code that relies on these classes.
-keep class androidx.room.** { *; }
-keep class com.example.textguard.data.** { *; }

# Keep AndroidX lifecycle classes to preserve state across configuration
# changes.
-keep class androidx.lifecycle.** { *; }

# Keep the AccessibilityService implementation so that it isn't removed
# during obfuscation.
-keep class com.example.textguard.service.TextMonitoringService { *; }