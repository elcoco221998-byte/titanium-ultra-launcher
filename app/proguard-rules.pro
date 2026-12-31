-keep class com.titaniumultra.launcher.data.** { *; }
-keep class com.titaniumultra.launcher.system.TitaniumAccessibilityService { *; }
-keepattributes *Annotation*, InnerClasses, Signature
-dontwarn kotlinx.serialization.**
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
