-keep class com.titaniumultra.launcher.data.** { *; }
-keep class com.titaniumultra.launcher.system.TitaniumAccessibilityService { *; }
-keep class com.titaniumultra.launcher.shizuku.** { *; }
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }
-keepattributes *Annotation*, InnerClasses, Signature
-dontwarn kotlinx.serialization.**
-dontwarn rikka.shizuku.**
-dontwarn moe.shizuku.**
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
